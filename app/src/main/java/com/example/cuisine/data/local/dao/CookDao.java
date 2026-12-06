package com.example.cuisine.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;
import com.example.cuisine.data.local.entity.Cook;

@Dao
public interface CookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Cook> cooks);

    @Query("SELECT * FROM cooks ORDER BY name")
    LiveData<List<Cook>> getAll();

    @Query("SELECT * FROM cooks")
    List<Cook> getAllSync();

    @Query("SELECT * FROM cooks WHERE id = :id")
    LiveData<Cook> getById(long id);
}
