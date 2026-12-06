package com.example.cuisine.ui.checkout;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import com.example.cuisine.R;
import com.example.cuisine.databinding.ActivityCheckoutBinding;
import com.example.cuisine.ui.orders.OrdersActivity;
import com.example.cuisine.util.Format;
import com.example.cuisine.viewmodel.OrderViewModel;

public class CheckoutActivity extends AppCompatActivity {
    private ActivityCheckoutBinding binding;
    private OrderViewModel vm;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(OrderViewModel.class);

        double total = getIntent().getDoubleExtra(Constants.EXTRA_TOTAL, 0);
        binding.tvTotal.setText(Format.price(total));

        binding.rgMode.setOnCheckedChangeListener((g, id) ->
                binding.etAddress.setVisibility(id == R.id.rb_delivery ? View.VISIBLE : View.GONE));
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnConfirm.setOnClickListener(v -> {
            boolean delivery = binding.rgMode.getCheckedRadioButtonId() == R.id.rb_delivery;
            String address = binding.etAddress.getText().toString().trim();
            if (delivery && address.isEmpty()) {
                binding.etAddress.setError(getString(R.string.checkout_address_required));
                return;
            }
            binding.pbLoading.setVisibility(View.VISIBLE);
            vm.placeFromCart(delivery ? "DELIVERY" : "PICKUP", address, (ok, msg) -> {
                binding.pbLoading.setVisibility(View.GONE);
                if (ok) {
                    Intent i = new Intent(this, OrdersActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
