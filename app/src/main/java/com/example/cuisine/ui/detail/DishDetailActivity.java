package com.example.cuisine.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.example.cuisine.R;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.databinding.ActivityDishDetailBinding;
import com.example.cuisine.ui.cart.CartActivity;
import com.example.cuisine.util.Format;
import com.example.cuisine.viewmodel.*;

public class DishDetailActivity extends AppCompatActivity {
    private ActivityDishDetailBinding binding;
    private DishViewModel dishVm;
    private CartViewModel cartVm;
    private FavoriteViewModel favoriteVm;
    private Dish current;
    private int quantity = 1;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDishDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        long dishId = getIntent().getLongExtra(Constants.EXTRA_DISH_ID, -1);
        if (dishId < 0) { finish(); return; }

        dishVm = new ViewModelProvider(this).get(DishViewModel.class);
        cartVm = new ViewModelProvider(this).get(CartViewModel.class);
        favoriteVm = new ViewModelProvider(this).get(FavoriteViewModel.class);

        dishVm.getDish(dishId).observe(this, dish -> { if (dish != null) { current = dish; show(dish); } });
        favoriteVm.isFavorite(dishId).observe(this, fav -> binding.btnFavorite.setColorFilter(
                ContextCompat.getColor(this, Boolean.TRUE.equals(fav) ? R.color.color_primary : R.color.color_text_muted)));

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnFavorite.setOnClickListener(v -> favoriteVm.toggle(dishId));
        binding.btnDecreaseQuantity.setOnClickListener(v -> setQuantity(quantity - 1));
        binding.btnIncreaseQuantity.setOnClickListener(v -> setQuantity(quantity + 1));
        binding.btnAddToCart.setOnClickListener(v -> {
            if (current == null) return;
            cartVm.add(current, quantity);
            Toast.makeText(this, R.string.detail_added, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CartActivity.class));
        });
    }

    private void setQuantity(int q) {
        quantity = Math.max(1, q);
        binding.tvQuantity.setText(String.valueOf(quantity));
    }

    private void show(Dish d) {
        binding.tvDishName.setText(d.name);
        binding.tvDishPrice.setText(Format.price(d.price));
        binding.tvDishCook.setText(d.cookName == null ? "" : "par " + d.cookName
                + (d.cookArea == null ? "" : " · " + d.cookArea) + " · " + Format.distance(d.distanceKm));
        binding.tvDishDescription.setText(d.description);
        Glide.with(this).load(d.photoUrl).placeholder(R.drawable.img_dish_placeholder).into(binding.ivDishPhoto);
    }
}
