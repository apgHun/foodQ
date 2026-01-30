package com.foodq.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class NewCartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvSubtotal, tvTotal;
    private RadioGroup rgPayment;
    private RadioButton rbCash, rbQR;
    private Button btnOrder;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private NewCartAdapter adapter;
    private final List<CartItemModel> cartList = new ArrayList<>();

    // ✅ from Dashboard/Explore
    private String cafeName;
    private String pickupTime;
    private String userName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_cart);







        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ✅ receive extras
        cafeName = getIntent().getStringExtra("cafe_name");
        pickupTime = getIntent().getStringExtra("pickup_time");
        userName = getIntent().getStringExtra("user_name");

        if (cafeName == null) cafeName = "Unknown Cafe";
        if (pickupTime == null) pickupTime = "-";
        if (userName == null) userName = "User";

        rvCart = findViewById(R.id.rvCart);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvTotal = findViewById(R.id.tvTotal);
        rgPayment = findViewById(R.id.rgPayment);
        rbCash = findViewById(R.id.rbCash);
        rbQR = findViewById(R.id.rbQR);
        btnOrder = findViewById(R.id.btnOrder);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NewCartAdapter(new NewCartAdapter.Listener() {
            @Override
            public void onPlus(CartItemModel item) {
                updateQty(item, item.getQty() + 1);
            }

            @Override
            public void onMinus(CartItemModel item) {
                long newQty = item.getQty() - 1;
                if (newQty <= 0) deleteItem(item);
                else updateQty(item, newQty);
            }

            @Override
            public void onRemove(CartItemModel item) {
                deleteItem(item);
            }
        });

        rvCart.setAdapter(adapter);

        // ✅ REAL Place Order
        btnOrder.setOnClickListener(v -> placeOrder());

        listenCart();


       //notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "order_channel",
                    "Order Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for successful orders");

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }





    }

    private void listenCart() {
        String uid = auth.getUid();
        if (uid == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("carts")
                .document(uid)
                .collection("items")
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null) return;

                    cartList.clear();

                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        CartItemModel m = doc.toObject(CartItemModel.class);
                        if (m != null) {
                            m.setDocId(doc.getId()); // IMPORTANT for update/delete
                            cartList.add(m);
                        }
                    }

                    adapter.setItems(cartList);
                    updateTotals();
                });
    }

    private void updateTotals() {
        double subtotal = 0;
        for (CartItemModel item : cartList) {
            subtotal += item.getPrice() * item.getQty();
        }
        tvSubtotal.setText(String.format(Locale.getDefault(), "RM %.2f", subtotal));
        tvTotal.setText(String.format(Locale.getDefault(), "RM %.2f", subtotal));
    }

    private void updateQty(CartItemModel item, long newQty) {
        String uid = auth.getUid();
        if (uid == null) return;

        if (item.getDocId() == null || item.getDocId().trim().isEmpty()) {
            Toast.makeText(this, "Missing docId (cannot update)", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("carts")
                .document(uid)
                .collection("items")
                .document(item.getDocId())
                .update("qty", newQty);
    }

    private void deleteItem(CartItemModel item) {
        String uid = auth.getUid();
        if (uid == null) return;

        if (item.getDocId() == null || item.getDocId().trim().isEmpty()) {
            Toast.makeText(this, "Missing docId (cannot delete)", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("carts")
                .document(uid)
                .collection("items")
                .document(item.getDocId())
                .delete();
    }

    // ==================== PLACE ORDER (SAVE TO FIRESTORE) ====================
    private void placeOrder() {
        String uid = auth.getUid();
        if (uid == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cartList.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String paymentMethod = rbQR.isChecked() ? "QR_PAY" : "CASH";

        double total = 0.0;
        long totalQty = 0;
        for (CartItemModel item : cartList) {
            total += item.getPrice() * item.getQty();
            totalQty += item.getQty();
        }

        // create order
        DocumentReference orderRef = db.collection("orders").document();
        String orderId = orderRef.getId();

        HashMap<String, Object> order = new HashMap<>();
        order.put("uid", uid);
        order.put("status", "PENDING");
        order.put("createdAt", FieldValue.serverTimestamp());
        order.put("pickupTime", pickupTime);
        order.put("cafeName", cafeName);
        order.put("userName", userName);
        order.put("paymentMethod", paymentMethod);
        order.put("totalAmount", total);
        order.put("totalQty", totalQty);

        WriteBatch batch = db.batch();
        batch.set(orderRef, order);

        for (CartItemModel c : cartList) {
            String itemKey = (c.getItemId() != null && !c.getItemId().trim().isEmpty())
                    ? c.getItemId()
                    : (c.getDocId() != null ? c.getDocId() : String.valueOf(System.currentTimeMillis()));

            DocumentReference orderItemRef = orderRef.collection("items").document(itemKey);

            HashMap<String, Object> item = new HashMap<>();
            item.put("itemId", c.getItemId());
            item.put("name", c.getName());
            item.put("price", c.getPrice());
            item.put("qty", c.getQty());
            item.put("category", c.getCategory());
            item.put("cafe", c.getCafe() != null ? c.getCafe() : cafeName);
            item.put("subtotal", c.getPrice() * c.getQty());

            batch.set(orderItemRef, item);

            // delete cart item
            if (c.getDocId() != null && !c.getDocId().trim().isEmpty()) {
                DocumentReference cartItemRef = db.collection("carts")
                        .document(uid)
                        .collection("items")
                        .document(c.getDocId());
                batch.delete(cartItemRef);
            }
        }

        btnOrder.setEnabled(false);

        batch.commit()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Order placed ✅", Toast.LENGTH_SHORT).show();

                    // ================= SEND NOTIFICATION =================
                    NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "order_channel")
                            .setSmallIcon(android.R.drawable.ic_dialog_info) // replace if you have your own icon
                            .setContentTitle("Yeay! Successfully Ordered 🎉")
                            .setContentText("Your order at " + cafeName + " is confirmed.")
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setAutoCancel(true);

                    NotificationManagerCompat manager = NotificationManagerCompat.from(this);
                    manager.notify(1001, builder.build());


                    Intent i = new Intent(this, PickupQrActivity.class);
                    i.putExtra("orderId", orderId);
                    i.putExtra("pickup_time", pickupTime);
                    i.putExtra("cafe_name", cafeName);
                    i.putExtra("user_name", userName);
                    startActivity(i);


                    finish();
                })
                .addOnFailureListener(e -> {
                    btnOrder.setEnabled(true);
                    Toast.makeText(this, "Place order failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
