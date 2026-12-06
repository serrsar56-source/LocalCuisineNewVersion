package com.example.cuisine.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import java.util.List;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.data.repository.FavoriteRepository;

public class FavoriteViewModel extends AndroidViewModel {
    private final FavoriteRepository repo;

    public FavoriteViewModel(@NonNull Application app) { super(app); repo = new FavoriteRepository(app); }

    public LiveData<List<Dish>> getFavorites() { return repo.getFavorites(); }
    public LiveData<Boolean> isFavorite(long dishId) { return repo.isFavorite(dishId); }
    public void toggle(long dishId) { repo.toggle(dishId); }
}
