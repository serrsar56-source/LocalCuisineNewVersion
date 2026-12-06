package com.example.cuisine.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Response;
import com.example.cuisine.data.local.AppDatabase;
import com.example.cuisine.data.local.dao.CookDao;
import com.example.cuisine.data.local.dao.DishDao;
import com.example.cuisine.data.local.SeedData;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.data.remote.*;
import com.example.cuisine.data.remote.dto.*;
import com.example.cuisine.util.*;

public class DishRepository {

    private final DishDao dao;
    private final CookDao cookDao;
    private final String pkg;                                   // pour les photos d'exemple (drawable)
    private final ApiService api = RetrofitClient.getApi();
    private final SessionManager session;
    private final ExecutorService io = Executors.newFixedThreadPool(4);
    private final Handler main = new Handler(Looper.getMainLooper());

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<Dish>> nearby = new MutableLiveData<>();

    public DishRepository(Context context) {
        dao = AppDatabase.get(context).dishDao();
        cookDao = AppDatabase.get(context).cookDao();
        pkg = context.getApplicationContext().getPackageName();
        session = new SessionManager(context);
    }

    public LiveData<List<Dish>> getCatalog() { return dao.getAll(); }          // base SQLite locale
    public LiveData<Dish> getDish(long id) { return dao.getById(id); }
    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Dish>> getNearby() { return nearby; }

    /** Chargement asynchrone du catalogue (thread secondaire). */
    public void refresh() {
        loading.postValue(true);
        io.execute(() -> {
            try {
                if (!Constants.USE_REMOTE_API) {      // mode local : plats d'exemple dans SQLite
                    seedIfEmpty();
                    error.postValue(null);
                    return;
                }
                Response<PageResponse<DishDto>> r = api.getDishes(0, Constants.PAGE_SIZE, null).execute();
                if (r.isSuccessful() && r.body() != null) {
                    dao.insertAll(Mapper.toEntities(r.body().items));
                    error.postValue(null);
                } else {
                    error.postValue("Erreur serveur : " + r.code());
                    seedIfEmpty();
                }
            } catch (IOException e) {
                error.postValue("Connexion indisponible");
                seedIfEmpty();
            } finally {
                loading.postValue(false);
            }
        });
    }

    /** Recherche à proximité : API en mode distant, sinon calcul local (Haversine) sur la base SQLite. */
    public void loadNearby(double lat, double lng, int radiusKm) {
        loading.postValue(true);
        io.execute(() -> {
            try {
                if (Constants.USE_REMOTE_API) {
                    Response<PageResponse<DishDto>> r = api.getNearby(lat, lng, radiusKm).execute();
                    if (r.isSuccessful() && r.body() != null) {
                        List<Dish> list = Mapper.toEntities(r.body().items);
                        dao.insertAll(list);
                        nearby.postValue(list);
                        return;
                    }
                    error.postValue("Erreur serveur : " + r.code());
                }
                nearbyLocal(lat, lng, radiusKm);
            } catch (IOException e) {
                nearbyLocal(lat, lng, radiusKm);
            } finally {
                loading.postValue(false);
            }
        });
    }

    private void nearbyLocal(double lat, double lng, int radiusKm) {
        seedIfEmpty();                       // cuisiniers et plats d'exemple (Casablanca) si la base est vide
        List<Dish> result = new ArrayList<>();
        for (Dish d : dao.getAllSync()) {
            d.distanceKm = DistanceUtils.distanceKm(lat, lng, d.latitude, d.longitude);
            if (d.distanceKm <= radiusKm) result.add(d);
        }
        Collections.sort(result, (a, b) -> Double.compare(a.distanceKm, b.distanceKm));
        nearby.postValue(result);
    }

    /** Création d'un plat : enregistré dans SQLite (mode local) ou envoyé à l'API, avec la photo. */
    public void createDish(DishDto dto, File photo, RepoCallback callback) {
        io.execute(() -> {
            if (!Constants.USE_REMOTE_API) {
                try {
                    Dish d = new Dish();
                    d.id = Math.max(100, dao.maxId() + 1);          // les ids 1 à 37 sont les plats d'exemple
                    d.cookId = session.getUserId();
                    d.cookName = session.getName() == null ? "Moi" : session.getName();
                    d.name = dto.name;
                    d.description = dto.description;
                    d.price = dto.price;
                    d.category = dto.category;
                    d.latitude = dto.latitude;
                    d.longitude = dto.longitude;
                    d.rating = 0;
                    d.updatedAt = System.currentTimeMillis();
                    if (photo != null) {
                        File small = CameraHelper.compress(photo);
                        d.photoLocalPath = small.getAbsolutePath();
                        d.photoUrl = small.getAbsolutePath();       // Glide sait afficher un chemin de fichier
                    }
                    dao.insertAll(Collections.singletonList(d));
                    main.post(() -> callback.onResult(true, null));
                } catch (IOException e) {
                    main.post(() -> callback.onResult(false, "Photo illisible"));
                }
                return;
            }
            try {
                Response<DishDto> r = api.createDish(dto).execute();
                if (!r.isSuccessful() || r.body() == null) {
                    main.post(() -> callback.onResult(false, "Erreur serveur : " + r.code()));
                    return;
                }
                if (photo != null) {
                    File small = CameraHelper.compress(photo);
                    RequestBody body = RequestBody.create(small, MediaType.parse("image/jpeg"));
                    MultipartBody.Part part = MultipartBody.Part.createFormData("photo", small.getName(), body);
                    api.uploadPhoto(r.body().id, part).execute();
                }
                main.post(() -> callback.onResult(true, null));
            } catch (IOException e) {
                main.post(() -> callback.onResult(false, "Connexion indisponible"));
            }
        });
    }

    // ---------------- plats d'exemple ----------------
    /** Premier lancement : insère les cuisiniers (avec leur localisation) et leurs plats d'exemple. */
    private void seedIfEmpty() {
        if (!dao.getAllSync().isEmpty()) return;
        cookDao.insertAll(SeedData.cooks());
        dao.insertAll(SeedData.dishes(pkg));
    }
}
