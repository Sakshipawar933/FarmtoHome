package com.example.farmtohome;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ReviewAdapter
        extends RecyclerView.Adapter<ReviewAdapter.MyViewHolder> {

    private ArrayList<Review> reviewList;

    public ReviewAdapter(ArrayList<Review> reviewList) {

        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review,
                        parent,
                        false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MyViewHolder holder,
            int position) {

        Review review = reviewList.get(position);

        String name = review.getUserName();

        holder.name.setText(name);

        holder.comment.setText(
                review.getComment());

        holder.rating.setRating(
                review.getRating());

        // PROFILE LETTER

        if(name != null && !name.isEmpty()) {

            holder.profileLetter.setText(
                    String.valueOf(
                            name.toUpperCase().charAt(0)
                    )
            );
        }
    }

    @Override
    public int getItemCount() {

        return reviewList.size();
    }

    public static class MyViewHolder
            extends RecyclerView.ViewHolder {

        TextView name,
                comment,
                profileLetter;

        RatingBar rating;

        public MyViewHolder(
                @NonNull View itemView) {

            super(itemView);

            name =
                    itemView.findViewById(
                            R.id.txtName);

            comment =
                    itemView.findViewById(
                            R.id.txtComment);

            rating =
                    itemView.findViewById(
                            R.id.ratingBarReview);

            profileLetter =
                    itemView.findViewById(
                            R.id.profileLetter);
        }
    }
}