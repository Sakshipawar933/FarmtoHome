package com.example.farmtohome;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EarningsActivity extends AppCompatActivity {

    TextView totalEarningsText;

    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_earnings);

        totalEarningsText = findViewById(R.id.totalEarningsText);

        String farmerId = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        reference = FirebaseDatabase.getInstance()
                .getReference("Earnings")
                .child(farmerId)
                .child("totalEarnings");

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {
                    String earnings = snapshot.getValue().toString();
                    totalEarningsText.setText("₹ " + earnings);
                } else {
                    totalEarningsText.setText("₹ 0");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}