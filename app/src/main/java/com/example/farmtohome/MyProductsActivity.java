package com.example.farmtohome;

import android.os.Bundle;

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

public class MyProductsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Product> list;
    MyProductsAdapter adapter;
    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_products);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new MyProductsAdapter(this, list);
        recyclerView.setAdapter(adapter);

        reference = FirebaseDatabase.getInstance().getReference("Products");

        // SAFETY CHECK
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }

        String currentFarmerId = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        // LOAD PRODUCTS
        reference.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                list.clear();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {

                    Product model = dataSnapshot.getValue(Product.class);

                    if (model != null
                            && model.getFarmerId() != null
                            && model.getFarmerId().equals(currentFarmerId)) {

                        list.add(model);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // FIX: error handling added
            }
        });
    }
}