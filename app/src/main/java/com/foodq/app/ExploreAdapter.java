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

public class ExploreAdapter extends RecyclerView.Adapter<ExploreAdapter.VH> {

    public interface Listener {
        void onAddToCart(ExploreItemModel item);
        void onOpenItem(ExploreItemModel item);
    }

    private final Listener listener;
    private final List<ExploreItemModel> allItems = new ArrayList<>();
    private final List<ExploreItemModel> shownItems = new ArrayList<>();

    public ExploreAdapter(List<ExploreItemModel> items, Listener listener) {
        this.listener = listener;
        setHasStableIds(true);

        if (items != null) {
            allItems.addAll(items);
            shownItems.addAll(items);
        }
    }

    @Override
    public long getItemId(int position) {
        // stable id based on item id
        String id = shownItems.get(position).getId();
        return id == null ? super.getItemId(position) : id.hashCode();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_explore_item, parent, false);
        return new VH(v);


    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ExploreItemModel m = shownItems.get(position);

        h.tvName.setText(m.getName() == null ? "-" : m.getName());
        h.tvPrice.setText(String.format(Locale.getDefault(), "RM%.2f", m.getPrice()));

        // ✅ drawable image
        h.imgFood.setImageResource(m.getImageResId());

        // Add to cart
        h.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAddToCart(m);
        });

        // Open item details (Option B)
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOpenItem(m);
        });
    }

    @Override
    public int getItemCount() {
        return shownItems.size();
    }

    /**
     * Filter by category: "ALL", "FOOD", "BEVERAGE"
     */
    public void filter(String category) {
        shownItems.clear();

        if (category == null || category.equalsIgnoreCase("ALL")) {
            shownItems.addAll(allItems);
        } else {
            for (ExploreItemModel item : allItems) {
                if (item.getCategory() != null && item.getCategory().equalsIgnoreCase(category)) {
                    shownItems.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgFood;
        TextView tvName, tvPrice;
        MaterialButton btnAdd;

        VH(@NonNull View v) {
            super(v);
            imgFood = v.findViewById(R.id.imgFood);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            btnAdd = v.findViewById(R.id.btnAdd);
        }
    }




}
