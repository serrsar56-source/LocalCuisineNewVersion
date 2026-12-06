package com.example.cuisine.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.cuisine.R;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.databinding.ActivityMainBinding;
import com.example.cuisine.network.*;
import com.example.cuisine.ui.auth.LoginActivity;
import com.example.cuisine.ui.cart.CartActivity;
import com.example.cuisine.ui.cook.EditDishActivity;
import com.example.cuisine.ui.favorites.FavoritesActivity;
import com.example.cuisine.ui.nearby.NearbyActivity;
import com.example.cuisine.ui.detail.DishDetailActivity;
import com.example.cuisine.ui.orders.OrdersActivity;
import com.example.cuisine.util.SessionManager;
import com.example.cuisine.viewmodel.*;

public class MainActivity extends AppCompatActivity implements DishAdapter.Listener {
    private ActivityMainBinding binding;
    private DishViewModel dishVm;
    private FavoriteViewModel favoriteVm;
    private OrderViewModel orderVm;
    private AuthViewModel authVm;
    private NetworkReceiver receiver;       // BroadcastReceiver (F10)
    private NetworkMonitor monitor;         // NetworkCallback (complément moderne)

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dishVm = new ViewModelProvider(this).get(DishViewModel.class);
        favoriteVm = new ViewModelProvider(this).get(FavoriteViewModel.class);
        orderVm = new ViewModelProvider(this).get(OrderViewModel.class);
        authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        DishAdapter adapter = new DishAdapter(this);
        binding.rvDishes.setLayoutManager(new LinearLayoutManager(this));
        binding.rvDishes.setAdapter(adapter);

        dishVm.getCatalog().observe(this, list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.btnRetry.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
        binding.btnRetry.setOnClickListener(v -> dishVm.refresh());
        dishVm.isLoading().observe(this, l -> binding.pbLoading.setVisibility(l ? View.VISIBLE : View.GONE));
        dishVm.getError().observe(this, e -> { if (e != null) Toast.makeText(this, e, Toast.LENGTH_SHORT).show(); });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_nearby) startActivity(new Intent(this, NearbyActivity.class));
            else if (id == R.id.nav_favorites) startActivity(new Intent(this, FavoritesActivity.class));
            else if (id == R.id.nav_cart) startActivity(new Intent(this, CartActivity.class));
            return id == R.id.nav_home;
        });
        binding.btnProfile.setOnClickListener(this::showProfileMenu);

        monitor = new NetworkMonitor(this);
        monitor.isOnline().observe(this, this::onNetworkChanged);

        dishVm.refresh();     // chargement asynchrone du catalogue
    }

    @Override protected void onStart() {
        super.onStart();
        receiver = new NetworkReceiver(this::onNetworkChanged);
        ContextCompat.registerReceiver(this, receiver, NetworkReceiver.filter(), ContextCompat.RECEIVER_NOT_EXPORTED);
        monitor.start();
        onNetworkChanged(NetworkReceiver.isOnline(this));
    }

    @Override protected void onStop() {
        super.onStop();
        unregisterReceiver(receiver);
        monitor.stop();
    }

    private void onNetworkChanged(boolean online) {
        binding.offlineBanner.getRoot().setVisibility(online ? View.GONE : View.VISIBLE);
        if (online) {
            dishVm.refresh();
            orderVm.syncPending();     // renvoie les commandes PENDING
        }
    }

    private void showProfileMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenuInflater().inflate(R.menu.menu_profile, menu.getMenu());
        menu.getMenu().findItem(R.id.action_new_dish).setVisible(new SessionManager(this).isCook());
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_orders) startActivity(new Intent(this, OrdersActivity.class));
            else if (id == R.id.action_new_dish) startActivity(new Intent(this, EditDishActivity.class));
            else if (id == R.id.action_logout) {
                authVm.logout();
                Intent i = new Intent(this, LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
            return true;
        });
        menu.show();
    }

    @Override public void onDishClick(Dish dish) {
        Intent i = new Intent(this, DishDetailActivity.class);
        i.putExtra(Constants.EXTRA_DISH_ID, dish.id);
        startActivity(i);
    }

    @Override public void onFavoriteClick(Dish dish) { favoriteVm.toggle(dish.id); }
}
