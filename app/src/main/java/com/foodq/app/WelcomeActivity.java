package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * WelcomeActivity
 * ---------------
 * - Entry screen of the app
 * - Redirects logged-in users directly to Dashboard
 * - New users proceed to Login screen
 */
public class WelcomeActivity extends AppCompatActivity {

    /* ========================= */
    /* UI Components             */
    /* ========================= */
    Button btnGetStarted;

    /* ========================= */
    /* Firebase                  */
    /* ========================= */
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        /* ========================= */
        /* Firebase Init             */
        /* ========================= */
        mAuth = FirebaseAuth.getInstance();

        /* ========================= */
        /* Bind UI                   */
        /* ========================= */
        btnGetStarted = findViewById(R.id.btnGetStarted);

        /* ========================= */
        /* Button Action             */
        /* ========================= */
        btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish(); // prevent back navigation
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        /* ========================= */
        /* Auto Login Check          */
        /* ========================= */
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish(); // user should not return to welcome screen
        }
    }
}
