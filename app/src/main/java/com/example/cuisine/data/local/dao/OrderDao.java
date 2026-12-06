package com.example.cuisine.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;
import com.example.cuisine.data.local.entity.*;

@Dao
public abstract class OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    public abstract LiveData<List<OrderWithItems>> getHistory();

    @Transaction
    @Query("SELECT * FROM orders WHERE syncStatus = 'PENDING'")
    public abstract List<OrderWithItems> getPending();

    @Insert public abstract long insertOrder(Order order);
    @Insert public abstract void insertItems(List<OrderItem> items);
    @Update public abstract void update(Order order);

    @Query("DELETE FROM orders WHERE id = :id")
    public abstract void delete(long id);

    /** Crée la commande et ses lignes dans une seule transaction. */
    @Transaction
    public long placeOrder(Order order, List<OrderItem> items) {
        long id = insertOrder(order);
        for (OrderItem i : items) i.orderId = id;
        insertItems(items);
        return id;
    }
}
