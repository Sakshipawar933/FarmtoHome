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

public class FarmerProfileActivity extends AppCompatActivity {

    TextView profileLetter,
            farmerName,
            farmerEmail,
            farmerPhone,
            farmerAddress,
            farmerRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_profile);

        profileLetter = findViewById(R.id.profileLetter);
        farmerName = findViewById(R.id.farmerName);
        farmerEmail = findViewById(R.id.farmerEmail);
        farmerPhone = findViewById(R.id.farmerPhone);
        farmerAddress = findViewById(R.id.farmerAddress);
        farmerRole = findViewById(R.id.farmerRole);

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        DatabaseReference reference =
                FirebaseDatabase.getInstance()
                        .getReference("Users");

        reference.child(uid)
                .addListenerForSingleValueEvent(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    @NonNull DataSnapshot snapshot) {

                                if (snapshot.exists()) {

                                    String name =
                                            snapshot.child("name").getValue(String.class);

                                    String email =
                                            snapshot.child("email").getValue(String.class);

                                    String phone =
                                            snapshot.child("phone").getValue(String.class);

                                    String address =
                                            snapshot.child("address").getValue(String.class);

                                    String role =
                                            snapshot.child("role").getValue(String.class);

                                    if (name != null) {
                                        farmerName.setText(name);
                                        profileLetter.setText(
                                                name.substring(0, 1).toUpperCase()
                                        );
                                    }

                                    if (email != null) {
                                        farmerEmail.setText(email);
                                    }

                                    if (phone != null) {
                                        farmerPhone.setText(phone);
                                    }

                                    if (address != null) {
                                        farmerAddress.setText(address);
                                    }

                                    if (role != null) {
                                        farmerRole.setText(role);
                                    }
                                }
                            }

                            @Override
                            public void onCancelled(
                                    @NonNull DatabaseError error) {
                            }
                        });
    }
}