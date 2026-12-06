package com.example.cuisine.ui.nearby;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cuisine.R;
import com.example.cuisine.data.local.entity.*;
import com.example.cuisine.util.Format;
import com.example.cuisine.databinding.ItemDishNearbyBinding;

public class NearbyDishAdapter extends ListAdapter<Dish, NearbyDishAdapter.VH> {
    public interface Listener { void onDishClick(Dish dish); }
    private final Listener listener;

    public NearbyDishAdapter(Listener listener) {
        super(new DiffUtil.ItemCallback<Dish>() {
            @Override public boolean areItemsTheSame(@NonNull Dish a, @NonNull Dish b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull Dish a, @NonNull Dish b) {
                return a.price == b.price && a.distanceKm == b.distanceKm;
            }
        });
        this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemDishNearbyBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Dish d = getItem(position);
        h.b.tvNearbyName.setText(d.name);
        h.b.tvNearbyCook.setText(d.cookName == null ? "" : d.cookName);
        h.b.tvNearbyDistance.setText(Format.distance(d.distanceKm));
        h.b.tvNearbyPrice.setText(Format.price(d.price));
        h.b.getRoot().setOnClickListener(v -> listener.onDishClick(d));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemDishNearbyBinding b;
        VH(ItemDishNearbyBinding b) { super(b.getRoot()); this.b = b; }
    }
}
