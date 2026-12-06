package com.example.cuisine.ui.nearby;

import android.content.Intent;
import android.os.Bundle;
import android.Manifest;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.cuisine.R;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.databinding.ActivityNearbyBinding;
import com.example.cuisine.ui.detail.DishDetailActivity;
import com.example.cuisine.util.LocationHelper;
import com.example.cuisine.viewmodel.DishViewModel;

public class NearbyActivity extends AppCompatActivity implements NearbyDishAdapter.Listener {
    private ActivityNearbyBinding binding;
    private DishViewModel vm;
    private LocationHelper locationHelper;
    private double lat, lng;
    private boolean hasLocation = false;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) locate(); else binding.tvMessage.setText(R.string.nearby_permission_denied);
            });

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNearbyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(DishViewModel.class);
        locationHelper = new LocationHelper(this);

        NearbyDishAdapter adapter = new NearbyDishAdapter(this);
        binding.rvNearby.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNearby.setAdapter(adapter);

        vm.getNearby().observe(this, list -> {
            adapter.submitList(list);
            binding.tvMessage.setText(list == null || list.isEmpty() ? R.string.nearby_empty : R.string.nearby_results);
        });
        vm.isLoading().observe(this, l -> binding.pbLoading.setVisibility(l ? View.VISIBLE : View.GONE));

        binding.sbRadius.setMax(19);                                  // 1 à 20 km
        binding.sbRadius.setProgress(Constants.DEFAULT_RADIUS_KM - 1);
        updateRadiusLabel();
        binding.sbRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) { updateRadiusLabel(); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { search(); }
        });
        binding.btnBack.setOnClickListener(v -> finish());

        if (LocationHelper.hasPermission(this)) locate();
        else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
    }

    private int radiusKm() { return binding.sbRadius.getProgress() + 1; }
    private void updateRadiusLabel() { binding.tvRadius.setText(radiusKm() + " km"); }

    private void locate() {
        locationHelper.getCurrent(new LocationHelper.Callback() {
            @Override public void onLocation(double latitude, double longitude) {
                lat = latitude; lng = longitude; hasLocation = true; search();
            }
            @Override public void onError(String message) { binding.tvMessage.setText(R.string.nearby_no_position); }
        });
    }

    private void search() { if (hasLocation) vm.loadNearby(lat, lng, radiusKm()); }

    @Override public void onDishClick(Dish dish) {
        Intent i = new Intent(this, DishDetailActivity.class);
        i.putExtra(Constants.EXTRA_DISH_ID, dish.id);
        startActivity(i);
    }
}
