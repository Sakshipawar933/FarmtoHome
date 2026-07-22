package com.example.farmtohome;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;

public class MyProductsAdapter extends RecyclerView.Adapter<MyProductsAdapter.ViewHolder> {

    Context context;
    ArrayList<Product> list;

    public MyProductsAdapter(Context context, ArrayList<Product> list) {
        this.context = context;
        this.list = list;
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

        // NAME
        holder.productName.setText(model.getName());

        // PRICE
        String price = model.getPrice();
        if (price == null) price = "0";
        price = price.replaceAll("[^0-9]", "");
        holder.productPrice.setText("₹" + price + "/" + model.getUnit());

        // STOCK
        holder.productQuantity.setText(model.getQuantity() + " " + model.getUnit());

        // RATING
        holder.productRating.setText("⭐ " + String.valueOf(model.getAverageRating()) + " (" + model.getTotalRatings() + " Reviews)");

        // IMAGE
        if (model.getImageUrl() != null && !model.getImageUrl().isEmpty()) {
            Picasso.get().load(model.getImageUrl()).into(holder.productImage);
        }

        holder.buyNowBtn.setVisibility(View.GONE);
        holder.addCartIcon.setVisibility(View.GONE);


        holder.deleteIcon.setVisibility(View.VISIBLE);


        holder.deleteIcon.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Product")
                    .setMessage("Are you sure you want to delete " + model.getName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        FirebaseDatabase.getInstance()
                                .getReference("Products")
                                .child(model.getProductId())
                                .removeValue()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(context, "Product Deleted", Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // View Reviews
        holder.viewReviewsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewReviewsActivity.class);
            intent.putExtra("product_id", model.getProductId());
            intent.putExtra("isFarmer", true);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice, productQuantity, productRating;
        ImageView productImage, addCartIcon, deleteIcon;
        android.widget.Button buyNowBtn, viewReviewsBtn;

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
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
        }
    }
}