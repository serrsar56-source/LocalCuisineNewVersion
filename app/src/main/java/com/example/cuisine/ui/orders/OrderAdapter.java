package com.example.cuisine.ui.orders;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cuisine.R;
import com.example.cuisine.data.local.entity.*;
import com.example.cuisine.util.Constants;
import com.example.cuisine.util.Format;
import android.text.format.DateFormat;
import com.example.cuisine.databinding.ItemOrderBinding;

public class OrderAdapter extends ListAdapter<OrderWithItems, OrderAdapter.VH> {
    public OrderAdapter() {
        super(new DiffUtil.ItemCallback<OrderWithItems>() {
            @Override public boolean areItemsTheSame(@NonNull OrderWithItems a, @NonNull OrderWithItems b) {
                return a.order.id == b.order.id;
            }
            @Override public boolean areContentsTheSame(@NonNull OrderWithItems a, @NonNull OrderWithItems b) {
                return a.order.status.equals(b.order.status) && a.order.syncStatus.equals(b.order.syncStatus);
            }
        });
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = getItem(position).order;
        h.b.tvOrderId.setText("Commande n°" + o.id);
        h.b.tvOrderTotal.setText(Format.price(o.total));
        h.b.tvOrderStatus.setText(o.status);
        h.b.tvOrderDate.setText(DateFormat.format("dd/MM/yyyy HH:mm", o.createdAt));
        h.b.tvOrderSync.setText(Order.SYNC_PENDING.equals(o.syncStatus) ? "En attente d'envoi" : (Constants.USE_REMOTE_API ? "Envoyée" : "Enregistrée sur le téléphone"));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemOrderBinding b;
        VH(ItemOrderBinding b) { super(b.getRoot()); this.b = b; }
    }
}
