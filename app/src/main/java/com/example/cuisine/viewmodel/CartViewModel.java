package com.example.cuisine.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import java.util.List;
import com.example.cuisine.data.local.entity.*;
import com.example.cuisine.data.repository.CartRepository;

public class CartViewModel extends AndroidViewModel {
    private final CartRepository repo;

    public CartViewModel(@NonNull Application app) { super(app); repo = new CartRepository(app); }

    public LiveData<List<CartItem>> getItems() { return repo.getItems(); }
    public LiveData<Double> getTotal() { return repo.getTotal(); }
    public void add(Dish dish, int quantity) { repo.add(dish, quantity); }
    public void changeQuantity(CartItem item, int delta) { repo.changeQuantity(item, delta); }
    public void remove(CartItem item) { repo.remove(item); }
    public void clear() { repo.clear(); }
}
