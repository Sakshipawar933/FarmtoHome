package com.example.farmtohome;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class OrdersAdapter
        extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {

    ArrayList<OrderModel> list;

    public OrdersAdapter(ArrayList<OrderModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.order_item,
                        parent,
                        false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        OrderModel model = list.get(position);

        holder.productName.setText(
                model.getProductName());

        holder.price.setText(
                "₹" + model.getPrice());

        holder.quantity.setText(
                model.getQuantity());

        holder.customerName.setText(
                "Customer: " + model.getCustomerName());

        holder.phone.setText(
                "Phone: " + model.getCustomerPhone());

        holder.address.setText(
                "Address: " + model.getCustomerAddress());

        holder.status.setText(
                model.getStatus());

        String status = model.getStatus();

        // DATE TIME

        String currentTime =
                new SimpleDateFormat(
                        "dd MMM, hh:mm a",
                        Locale.getDefault())
                        .format(new Date());

        // RESET VISIBILITY

        holder.completedCard.setVisibility(View.GONE);

        holder.trackingLayout.setVisibility(View.VISIBLE);

        // STEP TIMES

        holder.date1.setText(
                model.getOrderPlacedTime() != null
                        ? model.getOrderPlacedTime()
                        : currentTime);

        holder.date2.setText(
                model.getConfirmedTime() != null
                        ? model.getConfirmedTime()
                        : "--");

        holder.date3.setText(
                model.getShippedTime() != null
                        ? model.getShippedTime()
                        : "--");

        holder.date4.setText(
                model.getOutForDeliveryTime() != null
                        ? model.getOutForDeliveryTime()
                        : "--");

        holder.date5.setText(
                model.getDeliveredTime() != null
                        ? model.getDeliveredTime()
                        : "--");

        // STATUS COLORS

        if(status.equals("Pending")) {

            holder.status.setTextColor(
                    Color.parseColor("#FB8C00"));

            holder.nextBtn.setText(
                    "Accept Order");
        }

        else if(status.equals("Accepted")) {

            holder.status.setTextColor(
                    Color.parseColor("#1976D2"));

            holder.nextBtn.setText(
                    "Ship Order");
        }

        else if(status.equals("Shipped")) {

            holder.status.setTextColor(
                    Color.parseColor("#7B1FA2"));

            holder.nextBtn.setText(
                    "Out For Delivery");
        }

        else if(status.equals("Out For Delivery")) {

            holder.status.setTextColor(
                    Color.parseColor("#0097A7"));

            holder.nextBtn.setText(
                    "Deliver Order");
        }

        // DELIVERED UI

        else if(status.equals("Delivered")) {

            holder.status.setTextColor(
                    Color.parseColor("#2E7D32"));

            holder.nextBtn.setEnabled(false);

            holder.nextBtn.setAlpha(0.5f);

            holder.rejectBtn.setEnabled(false);

            holder.rejectBtn.setAlpha(0.5f);



            holder.trackingLayout.setVisibility(
                    View.GONE);



            holder.completedCard.setVisibility(
                    View.VISIBLE);
        }



        else if(status.equals("Rejected")) {

            holder.status.setTextColor(
                    Color.parseColor("#D32F2F"));

            holder.nextBtn.setEnabled(false);

            holder.nextBtn.setAlpha(0.5f);

            holder.rejectBtn.setEnabled(false);

            holder.rejectBtn.setAlpha(0.5f);
        }

        // NEXT BUTTON

        holder.nextBtn.setOnClickListener(v -> {

            String nextStatus = "";

            String time =
                    new SimpleDateFormat(
                            "dd MMM, hh:mm a",
                            Locale.getDefault())
                            .format(new Date());

            if(status.equals("Pending")) {

                nextStatus = "Accepted";

                FirebaseDatabase.getInstance()
                        .getReference("Orders")
                        .child(model.getOrderId())
                        .child("confirmedTime")
                        .setValue(time);
            }

            else if(status.equals("Accepted")) {

                nextStatus = "Shipped";

                FirebaseDatabase.getInstance()
                        .getReference("Orders")
                        .child(model.getOrderId())
                        .child("shippedTime")
                        .setValue(time);
            }

            else if(status.equals("Shipped")) {

                nextStatus = "Out For Delivery";

                FirebaseDatabase.getInstance()
                        .getReference("Orders")
                        .child(model.getOrderId())
                        .child("outForDeliveryTime")
                        .setValue(time);
            }

            else if(status.equals("Out For Delivery")) {

                nextStatus = "Delivered";

                FirebaseDatabase.getInstance()
                        .getReference("Orders")
                        .child(model.getOrderId())
                        .child("deliveredTime")
                        .setValue(time);
            }

            FirebaseDatabase.getInstance()
                    .getReference("Orders")
                    .child(model.getOrderId())
                    .child("status")
                    .setValue(nextStatus);

            Toast.makeText(
                    v.getContext(),
                    "Order " + nextStatus,
                    Toast.LENGTH_SHORT
            ).show();
        });



        holder.rejectBtn.setOnClickListener(v -> {

            FirebaseDatabase.getInstance()
                    .getReference("Orders")
                    .child(model.getOrderId())
                    .child("status")
                    .setValue("Rejected");

            Toast.makeText(
                    v.getContext(),
                    "Order Rejected",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }


    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView productName,
                price,
                quantity,
                customerName,
                phone,
                address,
                status,

        date1,
                date2,
                date3,
                date4,
                date5;

        Button nextBtn,
                rejectBtn;

        LinearLayout trackingLayout;

        CardView completedCard;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            productName =
                    itemView.findViewById(
                            R.id.orderProduct);

            price =
                    itemView.findViewById(
                            R.id.orderPrice);

            quantity =
                    itemView.findViewById(
                            R.id.orderQuantity);

            customerName =
                    itemView.findViewById(
                            R.id.customerName);

            phone =
                    itemView.findViewById(
                            R.id.customerPhone);

            address =
                    itemView.findViewById(
                            R.id.customerAddress);

            status =
                    itemView.findViewById(
                            R.id.orderStatus);

            nextBtn =
                    itemView.findViewById(
                            R.id.nextBtn);

            rejectBtn =
                    itemView.findViewById(
                            R.id.rejectBtn);

            date1 =
                    itemView.findViewById(
                            R.id.date1);

            date2 =
                    itemView.findViewById(
                            R.id.date2);

            date3 =
                    itemView.findViewById(
                            R.id.date3);

            date4 =
                    itemView.findViewById(
                            R.id.date4);

            date5 =
                    itemView.findViewById(
                            R.id.date5);

            trackingLayout =
                    itemView.findViewById(
                            R.id.trackingLayout);

            completedCard =
                    itemView.findViewById(
                            R.id.completedCard);
        }
    }
}