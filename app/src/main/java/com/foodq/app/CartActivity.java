package com.foodq.app;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private static final String TAG = "CART_DEBUG";

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private ListenerRegistration cartListener;

    private CartAdapter adapter;

    private RecyclerView rvCart;
    private TextView tvTotal;
    private MaterialButton btnCheckout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvCart = findViewById(R.id.rvCart);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CartAdapter(new CartAdapter.Listener() {
            @Override
            public void onPlus(CartItemModel item) {
                updateQty(item, item.getQty() + 1);
            }

            @Override
            public void onMinus(CartItemModel item) {
                long newQty = item.getQty() - 1;
                if (newQty <= 0) removeItem(item);
                else updateQty(item, newQty);
            }

            @Override
            public void onRemove(CartItemModel item) {
                removeItem(item);
            }
        });

        rvCart.setAdapter(adapter);

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "OPEN CartActivity uid=" + auth.getCurrentUser().getUid());

        listenCart();

        btnCheckout.setOnClickListener(v -> checkout());
    }

    private void listenCart() {
        String uid = auth.getCurrentUser().getUid();

        cartListener = db.collection("carts")
                .document(uid)
                .collection("items")
                .addSnapshotListener((snap, e) -> {

                    if (e != null) {
                        Log.e(TAG, "listenCart ERROR: " + e.getMessage(), e);
                        Toast.makeText(this, "Failed to load cart: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snap == null) {
                        Log.e(TAG, "listenCart snap == null");
                        return;
                    }

                    Log.d(TAG, "listenCart SUCCESS docs=" + snap.size());

                    List<CartItemModel> list = new ArrayList<>();
                    double total = 0;

                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        String docId = doc.getId();
                        String itemId = doc.getString("itemId");
                        String name = doc.getString("name");
                        Double priceObj = doc.getDouble("price");
                        Long qtyObj = doc.getLong("qty");
                        String category = doc.getString("category");
                        String cafe = doc.getString("cafe");

                        double price = (priceObj == null) ? 0 : priceObj;
                        long qty = (qtyObj == null) ? 1 : qtyObj;

                        CartItemModel m = new CartItemModel();
                        m.setDocId(docId);
                        m.setItemId(itemId == null ? "" : itemId);
                        m.setName(name == null ? "-" : name);
                        m.setPrice(price);
                        m.setQty(qty);
                        m.setCategory(category == null ? "" : category);
                        m.setCafe(cafe == null ? "" : cafe);

                        list.add(m);
                        total += price * qty;

                        Log.d(TAG, "ITEM docId=" + docId + " name=" + m.getName() + " qty=" + m.getQty());
                    }

                    adapter.setItems(list);
                    tvTotal.setText(String.format("Total: RM%.2f", total));
                });
    }

    private void updateQty(CartItemModel item, long qty) {
        String uid = auth.getCurrentUser().getUid();

        db.collection("carts")
                .document(uid)
                .collection("items")
                .document(item.getDocId())
                .update("qty", qty)
                .addOnFailureListener(e -> Log.e(TAG, "updateQty FAILED: " + e.getMessage(), e));
    }

    private void removeItem(CartItemModel item) {
        String uid = auth.getCurrentUser().getUid();

        db.collection("carts")
                .document(uid)
                .collection("items")
                .document(item.getDocId())
                .delete()
                .addOnFailureListener(e -> Log.e(TAG, "removeItem FAILED: " + e.getMessage(), e));
    }

    private void checkout() {
        List<CartItemModel> cartItems = adapter.getItems();
        if (cartItems == null || cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        double total = 0;
        String cafeName = null;
        List<CartItemModel> orderItems = new ArrayList<>();

        for (CartItemModel c : cartItems) {
            orderItems.add(c);
            total += c.getPrice() * c.getQty();
            if (cafeName == null || cafeName.isEmpty()) cafeName = c.getCafe();
        }

        Map<String, Object> order = new HashMap<>();
        order.put("userId", uid);
        order.put("cafe", cafeName);
        order.put("total", total);
        order.put("items", orderItems);
        order.put("status", "PENDING");
        order.put("createdAt", FieldValue.serverTimestamp());

        db.collection("orders")
                .document(uid)
                .collection("orders")
                .add(order)
                .addOnSuccessListener(doc -> clearCart(uid))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Checkout failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void clearCart(String uid) {
        db.collection("carts")
                .document(uid)
                .collection("items")
                .get()
                .addOnSuccessListener(snap -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot d : snap.getDocuments()) batch.delete(d.getReference());

                    batch.commit()
                            .addOnSuccessListener(v -> {
                                Toast.makeText(this, "Order placed! ✅", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed to clear cart: " + e.getMessage(), Toast.LENGTH_LONG).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to clear cart: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cartListener != null) cartListener.remove();
    }
}
