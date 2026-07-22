package com.example.farmtohome;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class PlaceOrderActivity extends AppCompatActivity {

    EditText customerName, customerPhone, customerAddress, orderQuantity;
    Button placeOrderBtn;

    String productId, productName, productPrice, farmerId, productImage;
    boolean fromCart = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_order);

        customerName = findViewById(R.id.customerName);
        customerPhone = findViewById(R.id.customerPhone);
        customerAddress = findViewById(R.id.customerAddress);
        orderQuantity = findViewById(R.id.orderQuantity);
        placeOrderBtn = findViewById(R.id.placeOrderBtn);

        fromCart = getIntent().getBooleanExtra("fromCart", false);
        productId = getIntent().getStringExtra("product_id");
        productName = getIntent().getStringExtra("product_name");
        productPrice = getIntent().getStringExtra("product_price");
        farmerId = getIntent().getStringExtra("farmer_id");
        productImage = getIntent().getStringExtra("product_image");

        if (fromCart) {
            orderQuantity.setVisibility(View.GONE);
        }

        placeOrderBtn.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        String name = customerName.getText().toString().trim();
        String phone = customerPhone.getText().toString().trim();
        String address = customerAddress.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            customerName.setError("Enter name");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            customerPhone.setError("Enter phone");
            return;
        }
        if (TextUtils.isEmpty(address)) {
            customerAddress.setError("Enter address");
            return;
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Please Login Again", Toast.LENGTH_SHORT).show();
            return;
        }

        String customerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        String buyQuantity = "1";
        if (!fromCart) {
            buyQuantity = orderQuantity.getText().toString().trim();
            if (TextUtils.isEmpty(buyQuantity)) {
                orderQuantity.setError("Enter quantity");
                return;
            }
        }

        String orderId = FirebaseDatabase.getInstance()
                .getReference("Orders")
                .push()
                .getKey();

        String currentTime = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(new Date());

        HashMap<String, Object> map = new HashMap<>();
        map.put("orderId", orderId);
        map.put("productId", productId);
        map.put("productName", productName);
        map.put("price", productPrice);
        map.put("quantity", buyQuantity);


        map.put("customerName", name);
        map.put("customerPhone", phone);
        map.put("customerAddress", address);

        map.put("customerId", customerId);
        map.put("farmerId", farmerId);
        map.put("productImage", productImage);
        map.put("status", "Pending");
        map.put("unit", "kg");
        map.put("orderPlacedTime", currentTime);

        FirebaseDatabase.getInstance()
                .getReference("Orders")
                .child(orderId)
                .setValue(map)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(PlaceOrderActivity.this, "Order Placed Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(PlaceOrderActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}