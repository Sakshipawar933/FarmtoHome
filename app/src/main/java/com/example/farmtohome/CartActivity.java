package com.example.farmtohome;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class CartActivity extends AppCompatActivity {

    RecyclerView cartRecycler;
    TextView totalPriceText;
    Button buyAllBtn;

    LinearLayout emptyCartLayout, bottomLayout;

    ArrayList<CartModel> cartList;
    CartAdapter adapter;

    DatabaseReference cartRef;
    String userId;

    int totalPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartRecycler = findViewById(R.id.cartRecycler);
        totalPriceText = findViewById(R.id.totalPriceText);
        buyAllBtn = findViewById(R.id.buyAllBtn);

        emptyCartLayout = findViewById(R.id.emptyCartLayout);
        bottomLayout = findViewById(R.id.bottomLayout);

        cartRecycler.setLayoutManager(new LinearLayoutManager(this));

        cartList = new ArrayList<>();
        adapter = new CartAdapter(this, cartList);
        cartRecycler.setAdapter(adapter);

        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        cartRef = FirebaseDatabase.getInstance()
                .getReference("Cart");

        loadCartProducts();

        // ✅ FIXED: Buy All button with complete product details
        buyAllBtn.setOnClickListener(v -> {
            if (cartList == null || cartList.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get first product from cart
            CartModel firstProduct = cartList.get(0);

            Intent intent = new Intent(CartActivity.this, PlaceOrderActivity.class);
            intent.putExtra("product_id", firstProduct.getProductId());
            intent.putExtra("product_name", firstProduct.getName());
            intent.putExtra("product_price", firstProduct.getPrice());
            intent.putExtra("farmer_id", firstProduct.getFarmerId());
            intent.putExtra("product_image", firstProduct.getImageUrl());
            intent.putExtra("fromCart", true);
            startActivity(intent);
        });
    }

    private void loadCartProducts() {

        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                cartList.clear();
                totalPrice = 0;

                if (!snapshot.exists()) {

                    emptyCartLayout.setVisibility(View.VISIBLE);
                    cartRecycler.setVisibility(View.GONE);
                    bottomLayout.setVisibility(View.GONE);
                    totalPriceText.setText("Total: ₹0");
                    return;
                }

                emptyCartLayout.setVisibility(View.GONE);
                cartRecycler.setVisibility(View.VISIBLE);
                bottomLayout.setVisibility(View.VISIBLE);

                for (DataSnapshot ds : snapshot.getChildren()) {

                    CartModel cart = ds.getValue(CartModel.class);

                    if (cart == null) continue;

                    cartList.add(cart);

                    // SAFE PRICE PARSING
                    String priceStr = cart.getPrice();
                    int price = 0;

                    if (priceStr != null) {
                        priceStr = priceStr.replaceAll("[^0-9]", "");
                        if (!priceStr.isEmpty()) {
                            price = Integer.parseInt(priceStr);
                        }
                    }

                    totalPrice += price * cart.getCartQuantity();
                }

                totalPriceText.setText("Total: ₹" + totalPrice);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CartActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}