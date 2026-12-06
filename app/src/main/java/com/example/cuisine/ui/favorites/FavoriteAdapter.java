package com.example.cuisine.ui.favorites;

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
import com.example.cuisine.databinding.ItemFavoriteBinding;

public class FavoriteAdapter extends ListAdapter<Dish, FavoriteAdapter.VH> {
    public interface Listener {
        void onDishClick(Dish dish);
        void onRemoveClick(Dish dish);
    }
    private final Listener listener;

    public FavoriteAdapter(Listener listener) {
        super(new DiffUtil.ItemCallback<Dish>() {
            @Override public boolean areItemsTheSame(@NonNull Dish a, @NonNull Dish b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull Dish a, @NonNull Dish b) {
                return a.name.equals(b.name) && a.price == b.price;
            }
        });
        this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemFavoriteBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Dish d = getItem(position);
        h.b.tvFavoriteName.setText(d.name);
        h.b.tvFavoritePrice.setText(Format.price(d.price));
        Glide.with(h.b.ivFavoritePhoto).load(d.photoUrl).placeholder(R.drawable.img_dish_placeholder).into(h.b.ivFavoritePhoto);
        h.b.getRoot().setOnClickListener(v -> listener.onDishClick(d));
        h.b.btnRemoveFavorite.setOnClickListener(v -> listener.onRemoveClick(d));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemFavoriteBinding b;
        VH(ItemFavoriteBinding b) { super(b.getRoot()); this.b = b; }
    }
}
