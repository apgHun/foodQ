package com.foodq.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * RegisterActivity
 * ----------------
 * - Register new user using Firebase Authentication
 * - Save user profile into Firestore
 */
public class RegisterActivity extends AppCompatActivity {

    /* ========================= */
    /* UI Components             */
    /* ========================= */
    TextInputEditText etFullName, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvLogin;
    ProgressBar progressBar;

    /* ========================= */
    /* Firebase                  */
    /* ========================= */
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        /* ========================= */
        /* Firebase Init             */
        /* ========================= */
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        /* ========================= */
        /* Bind UI                   */
        /* ========================= */
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);

        /* ========================= */
        /* Button Actions            */
        /* ========================= */
        btnRegister.setOnClickListener(v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    /* ========================= */
    /* Register User             */
    /* ========================= */
    private void registerUser() {

        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        /* ---------- Validation ---------- */
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full Name is required");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        /* ---------- Loading State ---------- */
        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        /* ---------- Firebase Auth ---------- */
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        progressBar.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";

                        if (errorMessage.toLowerCase().contains("already")) {
                            etEmail.setError("This email is already registered");
                            etEmail.requestFocus();
                        } else {
                            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                        return;
                    }

                    /* ---------- Save User Profile ---------- */
                    String uid = mAuth.getCurrentUser().getUid();

                    Map<String, Object> userData = new HashMap<>();
                    userData.put("fullName", fullName);
                    userData.put("email", email);
                    userData.put("role", "user");
                    userData.put("createdAt", System.currentTimeMillis());

                    db.collection("users")
                            .document(uid)
                            .set(userData)
                            .addOnSuccessListener(aVoid -> {

                                progressBar.setVisibility(View.GONE);
                                btnRegister.setEnabled(true);

                                Toast.makeText(
                                        this,
                                        "Registration successful. Please login.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                startActivity(new Intent(this, LoginActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {

                                progressBar.setVisibility(View.GONE);
                                btnRegister.setEnabled(true);

                                Toast.makeText(
                                        this,
                                        "Failed to save user data: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                });
    }
}
