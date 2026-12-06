package com.example.cuisine.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.cuisine.data.local.entity.CartItem;
import com.example.cuisine.databinding.ActivityCartBinding;
import com.example.cuisine.ui.checkout.CheckoutActivity;
import com.example.cuisine.util.Format;
import com.example.cuisine.viewmodel.CartViewModel;

public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {
    private ActivityCartBinding binding;
    private CartViewModel vm;
    private double total = 0;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(CartViewModel.class);

        CartAdapter adapter = new CartAdapter(this);
        binding.rvCartLines.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCartLines.setAdapter(adapter);

        vm.getItems().observe(this, items -> {
            adapter.submitList(items);
            boolean empty = items == null || items.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.btnCheckout.setEnabled(!empty);
        });
        vm.getTotal().observe(this, t -> {
            total = t == null ? 0 : t;
            binding.tvTotal.setText(Format.price(total));
        });

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCheckout.setOnClickListener(v -> {
            Intent i = new Intent(this, CheckoutActivity.class);
            i.putExtra(Constants.EXTRA_TOTAL, total);
            startActivity(i);
        });
    }

    @Override public void onQuantityChange(CartItem item, int delta) { vm.changeQuantity(item, delta); }
    @Override public void onRemove(CartItem item) { vm.remove(item); }
}
