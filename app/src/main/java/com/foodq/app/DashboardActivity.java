package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    // Drawer
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton btnMenu;

    // UI
    private TextView tvWelcome;
    private Spinner spinnerCafe, spinnerTime;
    private Button btnExplore;

    // Firebase
    private FirebaseAuth mAuth;

    // Data
    private String userName = "User";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();

        String uid = mAuth.getUid();

        //to get username
        if (uid != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            userName = doc.getString("fullName");
                            if (userName != null && !userName.trim().isEmpty()) {
                                tvWelcome.setText("Welcome, " + userName);
                            }
                        }
                    });
        }






        // ================== Drawer Setup ==================
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                // Already here
            }
            else if (id == R.id.nav_cart) {
                Intent i = new Intent(this, NewCartActivity.class);
                i.putExtra("user_name", userName);
                i.putExtra("pickup_date", getTodayDate());
                startActivity(i);
            }
            else if (id == R.id.nav_orders) {
                startActivity(new Intent(this, MyOrdersActivity.class));
            }

            else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            else if (id == R.id.nav_logout) {
                mAuth.signOut();
                Intent i = new Intent(this, WelcomeActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // ================== Main UI ==================
        tvWelcome = findViewById(R.id.tvWelcome);
        spinnerCafe = findViewById(R.id.spinnerCafe);
        spinnerTime = findViewById(R.id.spinnerTime);
        btnExplore = findViewById(R.id.btnExplore);

        // If name passed from login
        String fromIntentName = getIntent().getStringExtra("user_name");
        if (fromIntentName != null && !fromIntentName.trim().isEmpty())
            userName = fromIntentName;

        tvWelcome.setText("Welcome, " + userName);

        setupCafeSpinner();
        setupTimeSpinner();

        // Explore button
        btnExplore.setOnClickListener(v -> {
            String cafe = safeSpinner(spinnerCafe);
            String time = safeSpinner(spinnerTime);

            if (cafe.isEmpty()) {
                Toast.makeText(this, "Please choose a cafe", Toast.LENGTH_SHORT).show();
                return;
            }

            if (time.isEmpty()) {
                Toast.makeText(this, "Please choose a pickup time", Toast.LENGTH_SHORT).show();
                return;
            }

            // Auto set today's date
            String pickupDate = getTodayDate();

            Intent i = new Intent(DashboardActivity.this, ExploreMenuActivity.class);
            i.putExtra("user_name", userName);
            i.putExtra("cafe_name", cafe);
            i.putExtra("pickup_time", time);
            i.putExtra("pickup_date", pickupDate);

            startActivity(i);
        });
    }

    // ================== Helper Methods ==================

    private void setupCafeSpinner() {
        // You can edit cafe list here
        String[] cafes = {
                "FSKTM Cafe",
                "Engineering Faculty Cafe",
                "Library Cafe",
                "Business School Cafe"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                cafes
        );
        spinnerCafe.setAdapter(adapter);
    }

    private void setupTimeSpinner() {
        String[] times = {
                "10:00 AM", "10:30 AM",
                "11:00 AM", "11:30 AM",
                "12:00 PM", "12:30 PM"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                times
        );
        spinnerTime.setAdapter(adapter);
    }

    private String safeSpinner(Spinner sp) {
        if (sp == null || sp.getSelectedItem() == null) return "";
        return sp.getSelectedItem().toString();
    }

    // Auto today's date
    private String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}
