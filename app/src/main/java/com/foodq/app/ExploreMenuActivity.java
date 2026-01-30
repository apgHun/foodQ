package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ExploreMenuActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton btnMenu;

    private RecyclerView rvExplore;
    private Chip chipAll, chipFood, chipBeverage;

    private TextView tvUser, tvCafe, tvPickup;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private ExploreAdapter adapter;

    // === Data from Dashboard ===
    private String cafeName;
    private String pickupTime;
    private String pickupDate;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore_menu);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ======================= Get Intent extras =======================
        cafeName = getIntent().getStringExtra("cafe_name");
        pickupTime = getIntent().getStringExtra("pickup_time");
        pickupDate = getIntent().getStringExtra("pickup_date");
        userName = getIntent().getStringExtra("user_name");

        if (cafeName == null) cafeName = "Unknown Cafe";
        if (pickupTime == null) pickupTime = "-";
        if (userName == null) userName = "User";

        // If pickup_date missing → auto today
        if (pickupDate == null || pickupDate.trim().isEmpty()) {
            pickupDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }

        // ======================= Drawer Setup =======================
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));

            } else if (id == R.id.nav_cart) {

                // === pass all booking info ===
                Intent i = new Intent(this, NewCartActivity.class);
                i.putExtra("user_name", userName);
                i.putExtra("cafe_name", cafeName);
                i.putExtra("pickup_time", pickupTime);
                i.putExtra("pickup_date", pickupDate);
                startActivity(i);

            } else if (id == R.id.nav_orders) {
                startActivity(new Intent(this, MyOrdersActivity.class));

            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));

            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(this, WelcomeActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // ======================= UI Setup =======================
        rvExplore = findViewById(R.id.rvExplore);
        chipAll = findViewById(R.id.chipAll);
        chipFood = findViewById(R.id.chipFood);
        chipBeverage = findViewById(R.id.chipBeverage);

        tvUser = findViewById(R.id.tvUser);
        tvCafe = findViewById(R.id.tvCafe);
        tvPickup = findViewById(R.id.tvPickup);

        tvUser.setText(userName);
        tvCafe.setText(cafeName);
        tvPickup.setText("Pickup: " + pickupDate + " " + pickupTime);

        rvExplore.setLayoutManager(new GridLayoutManager(this, 2));

        List<ExploreItemModel> items = loadLocalMenu();

        // ======================= Adapter Setup =======================
        adapter = new ExploreAdapter(items, new ExploreAdapter.Listener() {
            @Override
            public void onAddToCart(ExploreItemModel item) {
                addToCart(item);
            }

            @Override
            public void onOpenItem(ExploreItemModel item) {
                Toast.makeText(ExploreMenuActivity.this, item.getName(), Toast.LENGTH_SHORT).show();
            }
        });

        rvExplore.setAdapter(adapter);
        adapter.filter("ALL");

        chipAll.setOnClickListener(v -> adapter.filter("ALL"));
        chipFood.setOnClickListener(v -> adapter.filter("FOOD"));
        chipBeverage.setOnClickListener(v -> adapter.filter("BEVERAGE"));
    }

    // ======================= ADD TO CART =======================
    private void addToCart(ExploreItemModel item) {
        String uid = auth.getUid();
        if (uid == null) {
            Toast.makeText(this, "You must login first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (item == null || item.getId() == null || item.getId().trim().isEmpty()) {
            Toast.makeText(this, "Item ID empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        var docRef = db.collection("carts")
                .document(uid)
                .collection("items")
                .document(item.getId());

        db.runTransaction(tx -> {
            var snap = tx.get(docRef);

            if (snap.exists()) {
                tx.update(docRef, "qty", FieldValue.increment(1));
            } else {
                HashMap<String, Object> data = new HashMap<>();
                data.put("itemId", item.getId());
                data.put("name", item.getName());
                data.put("price", item.getPrice());
                data.put("category", item.getCategory());
                data.put("qty", 1);

                // Save chosen cafe + pickup info
                data.put("cafeName", cafeName);
                data.put("pickupDate", pickupDate);
                data.put("pickupTime", pickupTime);

                tx.set(docRef, data);
            }
            return null;
        }).addOnSuccessListener(a ->
                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show()
        ).addOnFailureListener(e ->
                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    // ======================= LOCAL MENU (Your original items) =======================
    private List<ExploreItemModel> loadLocalMenu() {
        List<ExploreItemModel> list = new ArrayList<>();
        list.add(new ExploreItemModel("F1", "Nasi Lemak", 8.0, "FOOD", R.drawable.nasi_lemak, true, false, 4.8, 520));
        list.add(new ExploreItemModel("F2", "Ayam Gepuk", 12.0, "FOOD", R.drawable.ayam_gepuk, true, false, 4.8, 520));
        list.add(new ExploreItemModel("F5", "Nasi Ayam", 6.0, "FOOD", R.drawable.nasi_ayam, true, false, 4.8, 520));
        list.add(new ExploreItemModel("B1", "Teh Tarik", 3.0, "BEVERAGE", R.drawable.teh_tarik, true, false, 4.8, 120));
        list.add(new ExploreItemModel("B2", "Milo Ais", 4.0, "BEVERAGE", R.drawable.milo_ais, true, false, 4.8, 150));
        return list;
    }
}
