package com.example.cuisine.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.example.cuisine.data.local.AppDatabase;
import com.example.cuisine.data.local.dao.FavoriteDao;
import com.example.cuisine.data.local.entity.*;

public class FavoriteRepository {
    private final FavoriteDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public FavoriteRepository(Context context) { dao = AppDatabase.get(context).favoriteDao(); }

    public LiveData<List<Dish>> getFavorites() { return dao.getFavoriteDishes(); }
    public LiveData<Boolean> isFavorite(long dishId) { return dao.isFavorite(dishId); }

    public void toggle(long dishId) {
        io.execute(() -> {
            if (dao.countSync(dishId) > 0) {
                dao.remove(dishId);
            } else {
                Favorite f = new Favorite();
                f.dishId = dishId;
                f.addedAt = System.currentTimeMillis();
                dao.add(f);
            }
        });
    }
}
