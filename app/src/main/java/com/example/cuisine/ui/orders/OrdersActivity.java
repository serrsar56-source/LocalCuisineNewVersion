package com.example.cuisine.ui.orders;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.cuisine.databinding.ActivityOrdersBinding;
import com.example.cuisine.viewmodel.OrderViewModel;

public class OrdersActivity extends AppCompatActivity {
    private ActivityOrdersBinding binding;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrdersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        OrderViewModel vm = new ViewModelProvider(this).get(OrderViewModel.class);

        OrderAdapter adapter = new OrderAdapter();
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(adapter);

        vm.getHistory().observe(this, list -> {
            adapter.submitList(list);
            binding.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
        binding.btnBack.setOnClickListener(v -> finish());
    }
}
