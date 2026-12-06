package com.example.cuisine.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import java.util.List;
import com.example.cuisine.data.local.entity.OrderWithItems;
import com.example.cuisine.data.repository.*;

public class OrderViewModel extends AndroidViewModel {
    private final OrderRepository repo;

    public OrderViewModel(@NonNull Application app) { super(app); repo = new OrderRepository(app); }

    public LiveData<List<OrderWithItems>> getHistory() { return repo.getHistory(); }
    public void placeFromCart(String mode, String address, RepoCallback cb) { repo.placeFromCart(mode, address, cb); }
    public void syncPending() { repo.syncPending(); }
}
