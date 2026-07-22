package com.example.farmtohome;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class CustomerOrdersAdapter extends RecyclerView.Adapter<CustomerOrdersAdapter.ViewHolder> {

    ArrayList<OrderModel> list;

    public CustomerOrdersAdapter(ArrayList<OrderModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.customer_order_item,
                        parent,
                        false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderModel model = list.get(position);

        // Product Details
        holder.product.setText(model.getProductName());
        holder.quantity.setText("Items: " + model.getQuantity());

        String rawPrice = model.getPrice();
        if (rawPrice != null) {
            rawPrice = rawPrice.replaceAll("[^0-9]", "");
        } else {
            rawPrice = "0";
        }
        holder.price.setText("Total: ₹" + rawPrice);
        holder.orderId.setText("Order #" + model.getOrderId());

        // Farmer Details (sirf order confirm hone ke baad)
        String status = model.getStatus();
        boolean showFarmerDetails = status.equals("Accepted") || status.equals("Shipped")
                || status.equals("Out For Delivery") || status.equals("Delivered");

        if (showFarmerDetails && model.getFarmerId() != null) {
            holder.farmerCard.setVisibility(View.VISIBLE);
            FirebaseDatabase.getInstance()
                    .getReference("Users")
                    .child(model.getFarmerId())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                String farmerName = snapshot.child("name").getValue(String.class);
                                String farmerPhone = snapshot.child("phone").getValue(String.class);
                                String farmerEmail = snapshot.child("email").getValue(String.class);
                                if (farmerName != null) holder.farmerName.setText(farmerName);
                                if (farmerPhone != null) holder.farmerPhone.setText(farmerPhone);
                                if (farmerEmail != null) holder.farmerEmail.setText(farmerEmail);
                            }
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
        } else {
            holder.farmerCard.setVisibility(View.GONE);
        }

        // Tracking UI
        holder.dot1.setBackgroundResource(R.drawable.gray_dot);
        holder.dot2.setBackgroundResource(R.drawable.gray_dot);
        holder.dot3.setBackgroundResource(R.drawable.gray_dot);
        holder.dot4.setBackgroundResource(R.drawable.gray_dot);
        holder.dot5.setBackgroundResource(R.drawable.gray_dot);
        holder.line2.setBackgroundColor(Color.parseColor("#BDBDBD"));
        holder.line3.setBackgroundColor(Color.parseColor("#BDBDBD"));
        holder.line4.setBackgroundColor(Color.parseColor("#BDBDBD"));
        holder.date1.setText("Pending");
        holder.date2.setText("Pending");
        holder.date3.setText("Pending");
        holder.date4.setText("Pending");
        holder.date5.setText("Pending");

        holder.dot1.setBackgroundResource(R.drawable.blue_dot);
        holder.date1.setText("Done");

        if (status.equals("Pending")) {
            holder.cancelBtn.setEnabled(true);
            holder.cancelBtn.setAlpha(1f);
        } else if (status.equals("Accepted")) {
            holder.dot2.setBackgroundResource(R.drawable.blue_dot);
            holder.line2.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.date2.setText("Completed");
            holder.cancelBtn.setEnabled(false);
            holder.cancelBtn.setAlpha(0.5f);
        } else if (status.equals("Shipped")) {
            holder.dot2.setBackgroundResource(R.drawable.blue_dot);
            holder.dot3.setBackgroundResource(R.drawable.blue_dot);
            holder.line2.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.line3.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.date2.setText("Completed");
            holder.date3.setText("Completed");
            holder.cancelBtn.setEnabled(false);
            holder.cancelBtn.setAlpha(0.5f);
        } else if (status.equals("Out For Delivery")) {
            holder.dot2.setBackgroundResource(R.drawable.blue_dot);
            holder.dot3.setBackgroundResource(R.drawable.blue_dot);
            holder.dot4.setBackgroundResource(R.drawable.blue_dot);
            holder.line2.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.line3.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.line4.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.date2.setText("Completed");
            holder.date3.setText("Completed");
            holder.date4.setText("Completed");
            holder.cancelBtn.setEnabled(false);
            holder.cancelBtn.setAlpha(0.5f);
        } else if (status.equals("Delivered")) {
            holder.dot2.setBackgroundResource(R.drawable.blue_dot);
            holder.dot3.setBackgroundResource(R.drawable.blue_dot);
            holder.dot4.setBackgroundResource(R.drawable.blue_dot);
            holder.dot5.setBackgroundResource(R.drawable.blue_dot);
            holder.line2.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.line3.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.line4.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.date2.setText("Completed");
            holder.date3.setText("Completed");
            holder.date4.setText("Completed");
            holder.date5.setText("Completed");
            holder.cancelBtn.setEnabled(false);
            holder.cancelBtn.setAlpha(0.5f);
        }

        holder.cancelBtn.setOnClickListener(v -> {
            if (status.equals("Pending")) {
                FirebaseDatabase.getInstance()
                        .getReference("Orders")
                        .child(model.getOrderId())
                        .removeValue();
                Toast.makeText(v.getContext(), "Order Cancelled", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView product, quantity, price, orderId;
        TextView date1, date2, date3, date4, date5;
        View dot1, dot2, dot3, dot4, dot5;
        View line2, line3, line4;
        Button cancelBtn;
        View farmerCard;
        TextView farmerName, farmerPhone, farmerEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            product = itemView.findViewById(R.id.custProduct);
            quantity = itemView.findViewById(R.id.custQty);
            price = itemView.findViewById(R.id.custPrice);
            orderId = itemView.findViewById(R.id.orderIdText);
            cancelBtn = itemView.findViewById(R.id.cancelBtn);
            dot1 = itemView.findViewById(R.id.dot1);
            dot2 = itemView.findViewById(R.id.dot2);
            dot3 = itemView.findViewById(R.id.dot3);
            dot4 = itemView.findViewById(R.id.dot4);
            dot5 = itemView.findViewById(R.id.dot5);
            line2 = itemView.findViewById(R.id.line2);
            line3 = itemView.findViewById(R.id.line3);
            line4 = itemView.findViewById(R.id.line4);
            date1 = itemView.findViewById(R.id.date1);
            date2 = itemView.findViewById(R.id.date2);
            date3 = itemView.findViewById(R.id.date3);
            date4 = itemView.findViewById(R.id.date4);
            date5 = itemView.findViewById(R.id.date5);
            farmerCard = itemView.findViewById(R.id.farmerCard);
            farmerName = itemView.findViewById(R.id.farmerName);
            farmerPhone = itemView.findViewById(R.id.farmerPhone);
            farmerEmail = itemView.findViewById(R.id.farmerEmail);
        }
    }
}