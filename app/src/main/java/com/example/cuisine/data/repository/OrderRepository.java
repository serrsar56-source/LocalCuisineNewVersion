package com.example.cuisine.data.repository;

import android.os.Handler;
import android.os.Looper;
import android.content.Context;
import androidx.lifecycle.LiveData;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Response;
import com.example.cuisine.data.local.AppDatabase;
import com.example.cuisine.data.local.entity.*;
import com.example.cuisine.data.remote.*;
import com.example.cuisine.data.remote.dto.*;
import com.example.cuisine.util.Constants;

public class OrderRepository {
    private final AppDatabase db;
    private final ApiService api = RetrofitClient.getApi();
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    public OrderRepository(Context context) { db = AppDatabase.get(context); }

    public LiveData<List<OrderWithItems>> getHistory() { return db.orderDao().getHistory(); }

    /** Transforme le panier en commande locale (PENDING), vide le panier puis tente l'envoi. */
    public void placeFromCart(String mode, String address, RepoCallback callback) {
        io.execute(() -> {
            List<CartItem> cart = db.cartDao().getAllSync();
            if (cart.isEmpty()) {
                main.post(() -> callback.onResult(false, "Le panier est vide"));
                return;
            }
            Order order = new Order();
            order.clientUuid = UUID.randomUUID().toString();
            order.mode = mode;
            order.address = address;
            order.status = "PENDING";
            // mode local : la commande reste dans SQLite ; mode API : elle sera envoyée puis marquée SYNCED
            order.syncStatus = Constants.USE_REMOTE_API ? Order.SYNC_PENDING : Order.SYNC_SYNCED;
            order.createdAt = System.currentTimeMillis();
            List<OrderItem> items = new ArrayList<>();
            double total = 0;
            for (CartItem c : cart) {
                OrderItem i = new OrderItem();
                i.dishId = c.dishId;
                i.name = c.name;
                i.unitPrice = c.price;
                i.quantity = c.quantity;
                items.add(i);
                total += c.price * c.quantity;
            }
            order.total = total;
            db.orderDao().placeOrder(order, items);   // transaction
            db.cartDao().clear();
            main.post(() -> callback.onResult(true, null));
            syncPendingNow();
        });
    }

    /** À appeler au retour du réseau (NetworkReceiver). */
    public void syncPending() { io.execute(this::syncPendingNow); }

    private void syncPendingNow() {
        if (!Constants.USE_REMOTE_API) return;
        for (OrderWithItems p : db.orderDao().getPending()) {
            OrderRequest req = new OrderRequest();
            req.clientUuid = p.order.clientUuid;   // le serveur ignore les doublons
            req.total = p.order.total;
            req.mode = p.order.mode;
            req.address = p.order.address;
            for (OrderItem i : p.items) {
                OrderRequest.Line l = new OrderRequest.Line();
                l.dishId = i.dishId; l.quantity = i.quantity; l.unitPrice = i.unitPrice;
                req.items.add(l);
            }
            try {
                Response<OrderDto> r = api.createOrder(req).execute();
                if (r.isSuccessful() && r.body() != null) {
                    p.order.remoteId = r.body().id;
                    p.order.status = r.body().status;
                    p.order.syncStatus = Order.SYNC_SYNCED;
                    db.orderDao().update(p.order);
                }
            } catch (IOException e) {
                break;   // réseau indisponible : la commande reste PENDING
            }
        }
    }
}
