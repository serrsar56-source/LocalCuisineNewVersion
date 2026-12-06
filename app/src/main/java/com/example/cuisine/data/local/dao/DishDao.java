package com.example.cuisine.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;
import com.example.cuisine.data.local.entity.Dish;

@Dao
public interface DishDao {
    @Query("SELECT * FROM dishes ORDER BY distanceKm ASC, name ASC")
    LiveData<List<Dish>> getAll();

    @Query("SELECT * FROM dishes")
    List<Dish> getAllSync();

    @Query("SELECT * FROM dishes WHERE id = :id")
    LiveData<Dish> getById(long id);

    @Query("SELECT * FROM dishes WHERE name LIKE '%' || :q || '%' ORDER BY name")
    LiveData<List<Dish>> search(String q);

    @Query("SELECT * FROM dishes WHERE category = :category")
    LiveData<List<Dish>> getByCategory(String category);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Dish> dishes);

    @Query("DELETE FROM dishes")
    void deleteAll();

    @Query("SELECT IFNULL(MAX(id), 0) FROM dishes")
    long maxId();
}
