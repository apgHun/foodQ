package com.foodq.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderSummaryItemsAdapter extends RecyclerView.Adapter<OrderSummaryItemsAdapter.VH> {

    private final List<OrderItemModel> items = new ArrayList<>();

    public void setItems(List<OrderItemModel> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_summary_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        OrderItemModel m = items.get(position);
        String name = m.getName() == null ? "" : m.getName();
        h.tvNameQty.setText(m.getQty() + " x " + name);
        h.tvSubtotal.setText(String.format(Locale.getDefault(), "RM %.2f", m.getSubtotal()));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNameQty, tvSubtotal;
        VH(@NonNull View v) {
            super(v);
            tvNameQty = v.findViewById(R.id.tvNameQty);
            tvSubtotal = v.findViewById(R.id.tvSubtotal);
        }
    }
}
