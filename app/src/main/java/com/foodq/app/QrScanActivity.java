package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class QrScanActivity extends AppCompatActivity {

    /* ========================= */
    /* Drawer & Navigation       */
    /* ========================= */
    DrawerLayout drawerLayout;
    ImageButton btnMenu;
    NavigationView navigationView;

    /* ========================= */
    /* Firebase                  */
    /* ========================= */
    FirebaseAuth auth;
    FirebaseFirestore db;
    String uid;
    String orderId;

    /* ========================= */
    /* Handler (QR Simulation)   */
    /* ========================= */
    Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scan);

        /* ========================= */
        /* Bind Drawer               */
        /* ========================= */
        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        navigationView = findViewById(R.id.navigationView);

        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START)
        );

        setupDrawer();

        /* ========================= */
        /* Firebase Init             */
        /* ========================= */
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = auth.getUid();

        if (uid == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        /* ========================= */
        /* Get Active Order ID       */
        /* ========================= */
        orderId = getIntent().getStringExtra("orderId");

        if (orderId == null) {
            Toast.makeText(this, "No active order", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        /* ========================= */
        /* Simulate QR Scan          */
        /* ========================= */
        handler.postDelayed(this::onScanSuccess, 3000);
    }

    /* ========================= */
    /* Drawer Navigation         */
    /* ========================= */
    private void setupDrawer() {
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));

            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));

            } else if (id == R.id.nav_orders) {
                startActivity(new Intent(this, MyOrdersActivity.class));


            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));

            } else if (id == R.id.nav_logout) {
                auth.signOut();
                Intent i = new Intent(this, WelcomeActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    /* ========================= */
    /* QR Scan Success Logic     */
    /* ========================= */
    private void onScanSuccess() {

        db.collection("orders")
                .document(uid)
                .collection("active")
                .document(orderId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.exists()) {
                        Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    /* ---------- Update Status ---------- */
                    snapshot.getReference().update("status", "completed");

                    /* ---------- Move to History ---------- */
                    db.collection("orders")
                            .document(uid)
                            .collection("history")
                            .document(orderId)
                            .set(snapshot.getData())
                            .addOnSuccessListener(aVoid -> {

                                /* ---------- Remove Active Order ---------- */
                                snapshot.getReference().delete();

                                Toast.makeText(
                                        this,
                                        "Pickup successful!",
                                        Toast.LENGTH_LONG
                                ).show();

                                Intent i = new Intent(this, DashboardActivity.class);
                                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(i);
                                finish();
                            });
                });
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
