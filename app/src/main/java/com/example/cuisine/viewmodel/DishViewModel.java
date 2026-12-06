package com.example.cuisine.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import java.io.File;
import java.util.List;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.data.remote.dto.DishDto;
import com.example.cuisine.data.repository.*;

public class DishViewModel extends AndroidViewModel {
    private final DishRepository repo;

    public DishViewModel(@NonNull Application app) { super(app); repo = new DishRepository(app); }

    public LiveData<List<Dish>> getCatalog() { return repo.getCatalog(); }
    public LiveData<Dish> getDish(long id) { return repo.getDish(id); }
    public LiveData<List<Dish>> getNearby() { return repo.getNearby(); }
    public LiveData<Boolean> isLoading() { return repo.isLoading(); }
    public LiveData<String> getError() { return repo.getError(); }

    public void refresh() { repo.refresh(); }
    public void loadNearby(double lat, double lng, int radiusKm) { repo.loadNearby(lat, lng, radiusKm); }
    public void createDish(DishDto dto, File photo, RepoCallback cb) { repo.createDish(dto, photo, cb); }
}
