package com.example.cuisine.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;
import com.example.cuisine.data.local.entity.*;

@Dao
public interface FavoriteDao {
    @Query("SELECT d.* FROM dishes d INNER JOIN favorites f ON d.id = f.dishId ORDER BY f.addedAt DESC")
    LiveData<List<Dish>> getFavoriteDishes();

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE dishId = :id)")
    LiveData<Boolean> isFavorite(long id);

    @Query("SELECT COUNT(*) FROM favorites WHERE dishId = :id")
    int countSync(long id);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void add(Favorite favorite);

    @Query("DELETE FROM favorites WHERE dishId = :id")
    void remove(long id);
}
