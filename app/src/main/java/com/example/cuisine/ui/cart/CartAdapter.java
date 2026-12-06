package com.example.cuisine.ui.cart;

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
import com.example.cuisine.databinding.ItemCartLineBinding;

public class CartAdapter extends ListAdapter<CartItem, CartAdapter.VH> {
    public interface Listener {
        void onQuantityChange(CartItem item, int delta);
        void onRemove(CartItem item);
    }
    private final Listener listener;

    public CartAdapter(Listener listener) {
        super(new DiffUtil.ItemCallback<CartItem>() {
            @Override public boolean areItemsTheSame(@NonNull CartItem a, @NonNull CartItem b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull CartItem a, @NonNull CartItem b) {
                return a.quantity == b.quantity && a.price == b.price;
            }
        });
        this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCartLineBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem c = getItem(position);
        h.b.tvLineName.setText(c.name);
        h.b.tvLinePrice.setText(Format.price(c.price * c.quantity));
        h.b.tvLineQuantity.setText(String.valueOf(c.quantity));
        h.b.btnDecrease.setOnClickListener(v -> listener.onQuantityChange(c, -1));
        h.b.btnIncrease.setOnClickListener(v -> listener.onQuantityChange(c, +1));
        h.b.btnRemove.setOnClickListener(v -> listener.onRemove(c));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemCartLineBinding b;
        VH(ItemCartLineBinding b) { super(b.getRoot()); this.b = b; }
    }
}
