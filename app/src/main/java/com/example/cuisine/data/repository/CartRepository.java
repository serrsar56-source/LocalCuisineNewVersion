package com.example.cuisine.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.example.cuisine.data.local.AppDatabase;
import com.example.cuisine.data.local.dao.CartDao;
import com.example.cuisine.data.local.entity.*;

public class CartRepository {
    private final CartDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public CartRepository(Context context) { dao = AppDatabase.get(context).cartDao(); }

    public LiveData<List<CartItem>> getItems() { return dao.getAll(); }
    public LiveData<Double> getTotal() { return dao.getTotal(); }

    public void add(Dish dish, int quantity) {
        io.execute(() -> {
            CartItem existing = dao.findByDish(dish.id);
            if (existing != null) {
                existing.quantity += quantity;
                dao.update(existing);
            } else {
                CartItem c = new CartItem();
                c.dishId = dish.id;
                c.name = dish.name;
                c.price = dish.price;
                c.photoUrl = dish.photoUrl;
                c.quantity = quantity;
                c.addedAt = System.currentTimeMillis();
                dao.insert(c);
            }
        });
    }

    public void changeQuantity(CartItem item, int delta) {
        io.execute(() -> {
            int q = item.quantity + delta;
            if (q <= 0) { dao.delete(item); }
            else { item.quantity = q; dao.update(item); }
        });
    }

    public void remove(CartItem item) { io.execute(() -> dao.delete(item)); }
    public void clear() { io.execute(dao::clear); }
}
