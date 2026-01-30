package com.foodq.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NewCartAdapter extends RecyclerView.Adapter<NewCartAdapter.VH> {

    public interface Listener {
        void onPlus(CartItemModel item);
        void onMinus(CartItemModel item);
        void onRemove(CartItemModel item);
    }

    private final Listener listener;
    private final List<CartItemModel> items = new ArrayList<>();

    public NewCartAdapter(Listener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        String id = items.get(position).getDocId();
        return (id == null) ? super.getItemId(position) : id.hashCode();
    }

    public void setItems(List<CartItemModel> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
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
        CartItemModel m = items.get(position);

        // ✅ drawable image from itemId mapping
        h.imgFood.setImageResource(getDrawableFromItemId(m.getItemId()));

        h.tvName.setText(m.getName() == null ? "-" : m.getName());
        h.tvPrice.setText(String.format(Locale.getDefault(), "RM %.2f", m.getPrice()));
        h.tvQty.setText(String.valueOf(m.getQty()));

        h.btnPlus.setOnClickListener(v -> {
            if (listener != null) listener.onPlus(m);
        });

        h.btnMinus.setOnClickListener(v -> {
            if (listener != null) listener.onMinus(m);
        });

        h.btnRemove.setOnClickListener(v -> {
            if (listener != null) listener.onRemove(m);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private int getDrawableFromItemId(String itemId) {
        if (itemId == null) return R.drawable.ic_launcher_background;

        switch (itemId) {
            case "F1": return R.drawable.nasi_lemak;
            case "F2": return R.drawable.ayam_gepuk;
            case "F5": return R.drawable.nasi_ayam;
            case "B1": return R.drawable.teh_tarik;
            case "B2": return R.drawable.milo_ais;
        }
        return R.drawable.ic_launcher_background;
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgFood;
        TextView tvName, tvPrice, tvQty, btnRemove;
        MaterialButton btnPlus, btnMinus;

        VH(@NonNull View v) {
            super(v);
            imgFood = v.findViewById(R.id.imgCartFood);
            tvName = v.findViewById(R.id.tvCartName);
            tvPrice = v.findViewById(R.id.tvCartPrice);
            tvQty = v.findViewById(R.id.tvQuantity);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
