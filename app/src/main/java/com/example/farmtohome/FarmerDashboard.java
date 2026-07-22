package com.example.farmtohome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class FarmerDashboard extends AppCompatActivity {

    CardView addProductCard,
            myProductsCard,
            ordersCard,
            logoutCard;

    TextView totalProducts,
            totalOrders,
            totalEarnings,
            profileLetter;

    ImageView aboutBtn;

    String farmerId;
    DatabaseReference productsRef, ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_dashboard);

        // CARD IDS
        addProductCard = findViewById(R.id.addProductCard);
        myProductsCard = findViewById(R.id.myProductsCard);
        ordersCard = findViewById(R.id.ordersCard);
        logoutCard = findViewById(R.id.logoutCard);

        // ABOUT BUTTON
        aboutBtn = findViewById(R.id.aboutBtn);
        aboutBtn.setOnClickListener(v -> {
            Intent intent = new Intent(FarmerDashboard.this, AboutUsActivity.class);
            startActivity(intent);
        });

        // TEXT IDS
        totalProducts = findViewById(R.id.totalProducts);
        totalOrders = findViewById(R.id.totalOrders);
        totalEarnings = findViewById(R.id.totalEarnings);

        // PROFILE LETTER
        profileLetter = findViewById(R.id.farmerInitial);
        profileLetter.setOnClickListener(v -> {
            Intent intent = new Intent(FarmerDashboard.this, FarmerProfileActivity.class);
            startActivity(intent);
        });

        // Firebase References
        farmerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        productsRef = FirebaseDatabase.getInstance().getReference("Products");
        ordersRef = FirebaseDatabase.getInstance().getReference("Orders");

        // Load Real-time Product Count
        loadProductCount();

        // Load Real-time Order Count
        loadOrderCount();

        // ADD PRODUCT
        addProductCard.setOnClickListener(v -> {
            startActivity(new Intent(FarmerDashboard.this, AddProductActivity.class));
        });

        // MY PRODUCTS
        myProductsCard.setOnClickListener(v -> {
            startActivity(new Intent(FarmerDashboard.this, MyProductsActivity.class));
        });

        // CUSTOMER ORDERS
        ordersCard.setOnClickListener(v -> {
            startActivity(new Intent(FarmerDashboard.this, CustomerOrdersActivity.class));
        });

        // LOGOUT
        logoutCard.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(FarmerDashboard.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadProductCount() {
        productsRef.orderByChild("farmerId").equalTo(farmerId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long count = snapshot.getChildrenCount();
                        totalProducts.setText(String.valueOf(count));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        totalProducts.setText("0");
                    }
                });
    }

    private void loadOrderCount() {
        ordersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int pendingCount = 0;
                for (DataSnapshot data : snapshot.getChildren()) {
                    OrderModel order = data.getValue(OrderModel.class);
                    if (order != null && order.getFarmerId() != null
                            && order.getFarmerId().equals(farmerId)) {
                        String status = order.getStatus();
                        // Sirf pending orders count karo (Delivered/Rejected nahi)
                        if (!status.equals("Delivered") && !status.equals("Rejected")) {
                            pendingCount++;
                        }
                    }
                }
                totalOrders.setText(String.valueOf(pendingCount));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                totalOrders.setText("0");
            }
        });
    }
}