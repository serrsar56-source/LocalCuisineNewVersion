package com.example.cuisine.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.databinding.ActivityFavoritesBinding;
import com.example.cuisine.ui.detail.DishDetailActivity;
import com.example.cuisine.viewmodel.FavoriteViewModel;

public class FavoritesActivity extends AppCompatActivity implements FavoriteAdapter.Listener {
    private ActivityFavoritesBinding binding;
    private FavoriteViewModel vm;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(FavoriteViewModel.class);

        FavoriteAdapter adapter = new FavoriteAdapter(this);
        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFavorites.setAdapter(adapter);

        vm.getFavorites().observe(this, list -> {
            adapter.submitList(list);
            binding.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
        binding.btnBack.setOnClickListener(v -> finish());
    }

    @Override public void onDishClick(Dish dish) {
        Intent i = new Intent(this, DishDetailActivity.class);
        i.putExtra(Constants.EXTRA_DISH_ID, dish.id);
        startActivity(i);
    }

    @Override public void onRemoveClick(Dish dish) { vm.toggle(dish.id); }
}
