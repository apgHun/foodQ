package com.foodq.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyOrdersAdapter extends RecyclerView.Adapter<MyOrdersAdapter.VH> {

    public interface Listener {
        void onScan(OrderModel order);
        void onReview(OrderModel order);
    }

    private final Listener listener;
    private final List<OrderModel> items = new ArrayList<>();

    public MyOrdersAdapter(Listener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void setItems(List<OrderModel> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        String id = items.get(position).getId();
        return id == null ? super.getItemId(position) : id.hashCode();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_my_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        OrderModel o = items.get(position);

        String cafe = o.getCafeName() == null ? "Unknown Cafe" : o.getCafeName();
        String date = o.getPickupDate() == null ? "-" : o.getPickupDate();
        String time = o.getPickupTime() == null ? "-" : o.getPickupTime();
        String status = normalizeStatus(o.getStatus());

        h.tvCafe.setText(cafe);
        h.tvPickup.setText("Pickup: " + date + " " + time);
        h.tvOrderId.setText("Order ID: " + (o.getId() == null ? "-" : o.getId()));
        h.tvTotal.setText(String.format(Locale.getDefault(), "RM %.2f", o.getTotalAmount()));

        // friendly label
        if (status.equals("READY")) h.tvStatus.setText("READY");
        else if (status.equals("PREPARING")) h.tvStatus.setText("PREPARING");
        else h.tvStatus.setText("PENDING");

        h.btnScan.setOnClickListener(v -> {
            if (listener != null) listener.onScan(o);
        });

        h.btnReview.setOnClickListener(v -> {
            if (listener != null) listener.onReview(o);
        });
    }

    private String normalizeStatus(String s) {
        if (s == null) return "PENDING";
        s = s.trim().toUpperCase(Locale.getDefault());
        if (s.equals("PENDING") || s.equals("PREPARING") || s.equals("READY") || s.equals("COMPLETED") || s.equals("CANCELLED"))
            return s;
        // if you used "Pending" earlier
        if (s.equals("PENDING")) return "PENDING";
        return s;
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvCafe, tvStatus, tvPickup, tvOrderId, tvTotal;
        Button btnScan, btnReview;

        VH(@NonNull View v) {
            super(v);
            tvCafe = v.findViewById(R.id.tvCafe);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvPickup = v.findViewById(R.id.tvPickup);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvTotal = v.findViewById(R.id.tvTotal);
            btnScan = v.findViewById(R.id.btnScan);
            btnReview = v.findViewById(R.id.btnReview);
        }
    }
}
