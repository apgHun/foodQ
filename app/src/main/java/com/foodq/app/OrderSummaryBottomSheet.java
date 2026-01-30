package com.foodq.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderSummaryBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ORDER_ID = "orderId";

    public static OrderSummaryBottomSheet newInstance(String orderId) {
        OrderSummaryBottomSheet s = new OrderSummaryBottomSheet();
        Bundle b = new Bundle();
        b.putString(ARG_ORDER_ID, orderId);
        s.setArguments(b);
        return s;
    }

    private FirebaseFirestore db;

    private TextView tvCafe, tvPickup, tvPayment, tvTotal;
    private OrderSummaryItemsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.bottomsheet_order_summary, container, false);

        db = FirebaseFirestore.getInstance();

        tvCafe = v.findViewById(R.id.tvCafe);
        tvPickup = v.findViewById(R.id.tvPickup);
        tvPayment = v.findViewById(R.id.tvPayment);
        tvTotal = v.findViewById(R.id.tvTotal);
        Button btnClose = v.findViewById(R.id.btnClose);

        RecyclerView rv = v.findViewById(R.id.rvItems);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderSummaryItemsAdapter();
        rv.setAdapter(adapter);

        btnClose.setOnClickListener(x -> dismiss());

        String orderId = getArguments() != null ? getArguments().getString(ARG_ORDER_ID) : null;
        if (orderId != null) {
            loadOrder(orderId);
            loadItems(orderId);
        }

        return v;
    }

    private void loadOrder(String orderId) {
        db.collection("orders").document(orderId).get()
                .addOnSuccessListener(doc -> {
                    if (doc == null || !doc.exists()) return;

                    String cafe = doc.getString("cafeName");
                    String date = doc.getString("pickupDate");
                    String time = doc.getString("pickupTime");
                    String pay = doc.getString("paymentMethod");
                    Double total = doc.getDouble("totalAmount");

                    tvCafe.setText("Cafe: " + (cafe == null ? "-" : cafe));
                    tvPickup.setText("Pickup: " + (date == null ? "-" : date) + " " + (time == null ? "-" : time));
                    tvPayment.setText("Payment: " + (pay == null ? "-" : pay));
                    tvTotal.setText(String.format(Locale.getDefault(), "Total: RM %.2f", total == null ? 0.0 : total));
                });
    }

    private void loadItems(String orderId) {
        db.collection("orders").document(orderId).collection("items")
                .get()
                .addOnSuccessListener(qs -> {
                    List<OrderItemModel> list = new ArrayList<>();
                    for (DocumentSnapshot d : qs.getDocuments()) {
                        OrderItemModel m = d.toObject(OrderItemModel.class);
                        if (m != null) list.add(m);
                    }
                    adapter.setItems(list);
                });
    }
}
