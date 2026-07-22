package com.example.farmtohome;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ViewReviewsActivity
        extends AppCompatActivity {

    RecyclerView recyclerView;

    ArrayList<Review> reviewList;

    ReviewAdapter adapter;

    EditText etComment;

    RatingBar ratingBar;

    Button btnSubmitReview;

    String productId;

    boolean isFarmer = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_view_reviews);

        recyclerView = findViewById(R.id.recyclerReviews);
        etComment = findViewById(R.id.etComment);
        ratingBar = findViewById(R.id.ratingBar);
        btnSubmitReview = findViewById(R.id.btnSubmitReview);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        reviewList = new ArrayList<>();
        adapter = new ReviewAdapter(reviewList);
        recyclerView.setAdapter(adapter);


        productId = getIntent().getStringExtra("product_id");

        isFarmer = getIntent().getBooleanExtra("isFarmer", false);

        // SAFETY CHECK
        if(productId == null) {
            Toast.makeText(this, "Product ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // LOAD REVIEWS
        loadReviews();

        // FARMER CAN ONLY VIEW
        if(isFarmer) {
            ratingBar.setVisibility(View.GONE);
            etComment.setVisibility(View.GONE);
            btnSubmitReview.setVisibility(View.GONE);
        }

        // SUBMIT REVIEW
        btnSubmitReview.setOnClickListener(v -> {

            String comment = etComment.getText().toString().trim();

            if(TextUtils.isEmpty(comment)) {
                etComment.setError("Enter comment");
                return;
            }

            float rating = ratingBar.getRating();

            if(rating == 0) {
                Toast.makeText(this, "Select rating", Toast.LENGTH_SHORT).show();
                return;
            }

            // USERNAME FROM EMAIL
            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            String customerName = email.substring(0, email.indexOf("@"));

            String reviewId = FirebaseDatabase.getInstance()
                    .getReference("Reviews")
                    .push()
                    .getKey();

            Review review = new Review(customerName, comment, rating);

            FirebaseDatabase.getInstance()
                    .getReference("Reviews")
                    .child(productId)
                    .child(reviewId)
                    .setValue(review)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Review Added", Toast.LENGTH_SHORT).show();
                        etComment.setText("");
                        ratingBar.setRating(0);
                    });
        });
    }

    private void loadReviews() {

        FirebaseDatabase.getInstance()
                .getReference("Reviews")
                .child(productId)
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        reviewList.clear();
                        for(DataSnapshot ds : snapshot.getChildren()) {
                            Review review = ds.getValue(Review.class);
                            if(review != null) {
                                reviewList.add(review);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }
}