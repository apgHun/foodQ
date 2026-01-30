package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyOrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private MyOrdersAdapter adapter;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvOrders = findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyOrdersAdapter(new MyOrdersAdapter.Listener() {
            @Override
            public void onScan(OrderModel order) {
                // user shows QR (not scanning). Open QR screen
                Intent i = new Intent(MyOrdersActivity.this, PickupQrActivity.class);
                i.putExtra("orderId", order.getId());
                i.putExtra("cafe_name", order.getCafeName());
                i.putExtra("pickup_date", order.getPickupDate());
                i.putExtra("pickup_time", order.getPickupTime());
                startActivity(i);
            }

            @Override
            public void onReview(OrderModel order) {
                OrderSummaryBottomSheet.newInstance(order.getId())
                        .show(getSupportFragmentManager(), "OrderSummary");
            }
        });

        rvOrders.setAdapter(adapter);

        listenActiveOrders();
    }

    private void listenActiveOrders() {
        String uid = auth.getUid();
        if (uid == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db.collection("orders")
                .whereEqualTo("uid", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null) {
                        Toast.makeText(this, "Failed to load orders", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<OrderModel> list = new ArrayList<>();

                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        OrderModel o = doc.toObject(OrderModel.class);
                        if (o == null) continue;

                        o.setId(doc.getId());

                        String status = normalizeStatus(o.getStatus());
                        // active only
                        if (!(status.equals("PENDING") || status.equals("PREPARING") || status.equals("READY")))
                            continue;

                        list.add(o);
                    }

                    adapter.setItems(list);
                });
    }

    private String normalizeStatus(String s) {
        if (s == null) return "PENDING";
        s = s.trim().toUpperCase(Locale.getDefault());
        // handle old values like "Pending"
        if (s.equals("PENDING") || s.equals("PREPARING") || s.equals("READY") || s.equals("COMPLETED") || s.equals("CANCELLED"))
            return s;
        return s;
    }
}
