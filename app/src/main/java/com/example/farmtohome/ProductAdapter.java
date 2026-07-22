package com.example.farmtohome;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    Context context;
    List<Product> list;
    String role;

    public ProductAdapter(Context context, List<Product> list, String role) {
        this.context = context;
        this.list = list;
        this.role = role;
    }


    public void updateList(List<Product> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.product_item, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Product model = list.get(position);

        holder.productName.setText(model.getName());

        String price = model.getPrice();
        if (price == null) {
            price = "0";
        }
        price = price.replaceAll("[^0-9]", "");
        holder.productPrice.setText("₹" + price + "/" + model.getUnit());

        holder.productQuantity.setText(model.getQuantity() + " " + model.getUnit());

        // Rating
        holder.productRating.setText("⭐ Loading...");
        String productId = model.getProductId();
        if (productId != null && !productId.isEmpty()) {
            FirebaseDatabase.getInstance()
                    .getReference("Reviews")
                    .child(productId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            int totalReviews = 0;
                            float totalRating = 0;
                            for (DataSnapshot reviewSnapshot : snapshot.getChildren()) {
                                Review review = reviewSnapshot.getValue(Review.class);
                                if (review != null) {
                                    totalReviews++;
                                    totalRating += review.getRating();
                                }
                            }
                            float avgRating = 0;
                            if (totalReviews > 0) {
                                avgRating = totalRating / totalReviews;
                            }
                            holder.productRating.setText("⭐ " + String.format("%.1f", avgRating) + " (" + totalReviews + " Reviews)");
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            holder.productRating.setText("⭐ 0.0 (0 Reviews)");
                        }
                    });
        } else {
            holder.productRating.setText("⭐ 0.0 (0 Reviews)");
        }

        if (model.getImageUrl() != null && !model.getImageUrl().isEmpty()) {
            Picasso.get().load(model.getImageUrl()).into(holder.productImage);
        }

        if (role != null && role.equals("customer")) {
            holder.addCartIcon.setVisibility(View.VISIBLE);
        } else {
            holder.addCartIcon.setVisibility(View.GONE);
        }

        holder.addCartIcon.setOnClickListener(v -> {
            Toast.makeText(context, "Added to Cart", Toast.LENGTH_SHORT).show();
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Cart");
            CartModel cart = new CartModel(
                    model.getProductId(), model.getName(), model.getPrice(),
                    model.getQuantity(), model.getUnit(), model.getImageUrl(),
                    model.getFarmerId(), 1
            );
            ref.child(model.getProductId()).setValue(cart);
        });

        if (holder.buyNowBtn != null) {
            holder.buyNowBtn.setOnClickListener(v -> {
                Intent intent = new Intent(context, PlaceOrderActivity.class);
                intent.putExtra("product_id", model.getProductId());
                intent.putExtra("product_name", model.getName());
                intent.putExtra("product_price", model.getPrice());
                intent.putExtra("product_quantity", model.getQuantity());
                intent.putExtra("product_unit", model.getUnit());
                intent.putExtra("product_image", model.getImageUrl());
                intent.putExtra("farmer_id", model.getFarmerId());
                intent.putExtra("fromCart", false);
                context.startActivity(intent);
            });
        }

        if (holder.viewReviewsBtn != null) {
            holder.viewReviewsBtn.setOnClickListener(v -> {
                Intent intent = new Intent(context, ViewReviewsActivity.class);
                intent.putExtra("product_id", model.getProductId());
                intent.putExtra("product_name", model.getName());
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice, productQuantity, productRating;
        ImageView productImage, addCartIcon;
        TextView buyNowBtn, viewReviewsBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
            productQuantity = itemView.findViewById(R.id.productQuantity);
            productRating = itemView.findViewById(R.id.txtRatingSummary);
            productImage = itemView.findViewById(R.id.productImage);
            addCartIcon = itemView.findViewById(R.id.addCartIcon);
            buyNowBtn = itemView.findViewById(R.id.buyNowBtn);
            viewReviewsBtn = itemView.findViewById(R.id.viewReviewsBtn);
        }
    }
}