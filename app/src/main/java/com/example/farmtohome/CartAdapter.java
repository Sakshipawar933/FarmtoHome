package com.example.farmtohome;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    Context context;
    ArrayList<CartModel> cartList;

    public CartAdapter(Context context, ArrayList<CartModel> cartList) {
        this.context = context;
        this.cartList = cartList;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.cart_item, parent, false);

        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {

        CartModel cart = cartList.get(position);

        // NAME
        holder.productName.setText(cart.getName());

        // PRICE
        holder.productPrice.setText(cart.getPrice());

        // QUANTITY
        holder.quantityText.setText(String.valueOf(cart.getCartQuantity()));
        holder.cartUnit.setText(cart.getUnit());

        // IMAGE
        if (cart.getImageUrl() != null && !cart.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(cart.getImageUrl())
                    .placeholder(R.mipmap.ic_launcher)
                    .into(holder.productImage);
        }

        // ➕ PLUS
        holder.plusBtn.setOnClickListener(v -> {

            int quantity = cart.getCartQuantity() + 1;
            cart.setCartQuantity(quantity);
            holder.quantityText.setText(String.valueOf(quantity));

            FirebaseDatabase.getInstance()
                    .getReference("Cart")
                    .child(cart.getProductId())
                    .child("cartQuantity")
                    .setValue(quantity);
        });

        // ➖ MINUS
        holder.minusBtn.setOnClickListener(v -> {

            int quantity = cart.getCartQuantity();

            if (quantity > 1) {
                quantity--;
                cart.setCartQuantity(quantity);
                holder.quantityText.setText(String.valueOf(quantity));

                FirebaseDatabase.getInstance()
                        .getReference("Cart")
                        .child(cart.getProductId())
                        .child("cartQuantity")
                        .setValue(quantity);
            }
        });

        // ❌ DELETE
        holder.deleteIcon.setOnClickListener(v -> {

            FirebaseDatabase.getInstance()
                    .getReference("Cart")
                    .child(cart.getProductId())
                    .removeValue();

            cartList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartList.size());
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {

        TextView productName, productPrice, plusBtn, minusBtn, cartUnit;
        EditText quantityText;
        ImageView deleteIcon, productImage;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            productName = itemView.findViewById(R.id.cartProductName);
            productPrice = itemView.findViewById(R.id.cartProductPrice);
            quantityText = itemView.findViewById(R.id.cartQuantityText);
            plusBtn = itemView.findViewById(R.id.plusBtn);
            minusBtn = itemView.findViewById(R.id.minusBtn);
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
            productImage = itemView.findViewById(R.id.cartProductImage);
            cartUnit = itemView.findViewById(R.id.cartUnit);
        }
    }
}