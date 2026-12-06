package com.example.cuisine.ui.main;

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
import com.example.cuisine.databinding.ItemDishBinding;

public class DishAdapter extends ListAdapter<Dish, DishAdapter.VH> {
    public interface Listener {
        void onDishClick(Dish dish);
        void onFavoriteClick(Dish dish);
    }

    private final Listener listener;

    public DishAdapter(Listener listener) {
        super(new DiffUtil.ItemCallback<Dish>() {
            @Override public boolean areItemsTheSame(@NonNull Dish a, @NonNull Dish b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull Dish a, @NonNull Dish b) {
                return a.name.equals(b.name) && a.price == b.price && a.distanceKm == b.distanceKm;
            }
        });
        this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemDishBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Dish d = getItem(position);
        h.b.tvDishName.setText(d.name);
        h.b.tvDishCook.setText(d.cookName == null ? "" : "par " + d.cookName
                + (d.cookArea == null ? "" : " · " + d.cookArea));
        h.b.tvDishDistance.setText(Format.distance(d.distanceKm));
        h.b.tvDishPrice.setText(Format.price(d.price));
        Glide.with(h.b.ivDishPhoto).load(d.photoUrl).placeholder(R.drawable.img_dish_placeholder).into(h.b.ivDishPhoto);
        h.b.getRoot().setOnClickListener(v -> listener.onDishClick(d));
        h.b.btnFavorite.setOnClickListener(v -> listener.onFavoriteClick(d));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemDishBinding b;
        VH(ItemDishBinding b) { super(b.getRoot()); this.b = b; }
    }
}
