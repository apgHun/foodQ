package com.foodq.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface Listener {
        void onPlus(CartItemModel item);
        void onMinus(CartItemModel item);
        void onRemove(CartItemModel item);
    }

    private final Listener listener;
    private final List<CartItemModel> items = new ArrayList<>();

    public CartAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItemModel> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public List<CartItemModel> getItems() {
        return items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_cart_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItemModel item = items.get(position);

        // ✅ USE GETTERS (sebab fields private)
        h.tvName.setText(item.getName());
        h.tvPrice.setText(String.format("RM %.2f", item.getPrice()));
        h.tvQty.setText(String.valueOf(item.getQty()));

        h.btnPlus.setOnClickListener(v -> {
            if (listener != null) listener.onPlus(item);
        });

        h.btnMinus.setOnClickListener(v -> {
            if (listener != null) listener.onMinus(item);
        });

        h.btnRemove.setOnClickListener(v -> {
            if (listener != null) listener.onRemove(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView tvName, tvPrice, tvQty;
        MaterialButton btnPlus, btnMinus, btnRemove;

        VH(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQty = itemView.findViewById(R.id.tvQty);

            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
