package com.foodq.app;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class PickupQrActivity extends AppCompatActivity {

    private ImageView imgQr;
    private TextView tvOrderId, tvPickup, tvCafe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pickup_qr);

        imgQr = findViewById(R.id.imgQr);
        tvOrderId = findViewById(R.id.tvOrderId);
        tvPickup = findViewById(R.id.tvPickup);
        tvCafe = findViewById(R.id.tvCafe);

        String orderId = getIntent().getStringExtra("orderId");
        String pickupTime = getIntent().getStringExtra("pickup_time");
        String cafeName = getIntent().getStringExtra("cafe_name");

        if (orderId == null || orderId.trim().isEmpty()) {
            Toast.makeText(this, "Order ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (pickupTime == null) pickupTime = "-";
        if (cafeName == null) cafeName = "Unknown Cafe";

        tvOrderId.setText("Order ID: " + orderId);
        tvPickup.setText("Pickup Time: " + pickupTime);
        tvCafe.setText("Cafe: " + cafeName);

        try {
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(orderId, BarcodeFormat.QR_CODE, 700, 700);
            imgQr.setImageBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "QR error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
