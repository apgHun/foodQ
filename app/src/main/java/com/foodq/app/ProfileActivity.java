package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * ProfileActivity
 * ----------------
 * - View profile info
 * - Update full name
 * - Update password
 * - Logout
 * - Navigation drawer support
 */
public class ProfileActivity extends AppCompatActivity {

    /* ========================= */
    /* Drawer & Navigation       */
    /* ========================= */
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnMenu;

    /* ========================= */
    /* UI Components             */
    /* ========================= */
    TextView tvName, tvEmail;
    EditText etFullName, etPassword;
    Button btnSave, btnLogout;

    /* ========================= */
    /* Firebase                  */
    /* ========================= */
    FirebaseAuth mAuth;
    FirebaseFirestore db;
    FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        /* ========================= */
        /* Firebase Init             */
        /* ========================= */
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        user = mAuth.getCurrentUser();

        if (user == null) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }

        /* ========================= */
        /* Bind Drawer               */
        /* ========================= */
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START)
        );

        setupDrawerNavigation();

        /* ========================= */
        /* Bind UI                   */
        /* ========================= */
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);

        etFullName = findViewById(R.id.etFullName);
        etPassword = findViewById(R.id.etPassword);

        btnSave = findViewById(R.id.btnSave);
        btnLogout = findViewById(R.id.btnLogout);

        /* ========================= */
        /* Load Profile Data         */
        /* ========================= */
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {

                        String name = doc.getString("fullName");
                        String email = doc.getString("email");

                        tvName.setText(name != null ? name : "User");
                        tvEmail.setText(email != null ? email : "-");

                        etFullName.setText(name);
                    }
                });

        /* ========================= */
        /* Button Actions            */
        /* ========================= */
        btnSave.setOnClickListener(v -> updateProfile());

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent i = new Intent(this, WelcomeActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    /* ========================= */
    /* Drawer Navigation         */
    /* ========================= */
    private void setupDrawerNavigation() {
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));

            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));

            } else if (id == R.id.nav_orders) {
                startActivity(new Intent(this, MyOrdersActivity.class));


            } else if (id == R.id.nav_profile) {
                // Already on Profile

            } else if (id == R.id.nav_logout) {
                mAuth.signOut();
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
    /* Update Profile            */
    /* ========================= */
    private void updateProfile() {

        String newName = etFullName.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();

        /* ---------- Update Name ---------- */
        if (!newName.isEmpty()) {
            db.collection("users")
                    .document(user.getUid())
                    .update("fullName", newName)
                    .addOnSuccessListener(aVoid -> {
                        tvName.setText(newName);
                        Toast.makeText(this, "Name updated", Toast.LENGTH_SHORT).show();
                    });
        }

        /* ---------- Update Password ---------- */
        if (!newPassword.isEmpty()) {
            user.updatePassword(newPassword)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }
}
