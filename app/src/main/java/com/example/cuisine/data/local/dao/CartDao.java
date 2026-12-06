package com.example.cuisine.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;
import com.example.cuisine.data.local.entity.CartItem;

@Dao
public interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY id DESC")
    LiveData<List<CartItem>> getAll();

    @Query("SELECT * FROM cart_items")
    List<CartItem> getAllSync();

    @Query("SELECT IFNULL(SUM(price * quantity), 0) FROM cart_items")
    LiveData<Double> getTotal();

    @Query("SELECT * FROM cart_items WHERE dishId = :dishId LIMIT 1")
    CartItem findByDish(long dishId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CartItem item);

    @Update
    void update(CartItem item);

    @Delete
    void delete(CartItem item);

    @Query("DELETE FROM cart_items")
    void clear();
}
