package com.example.farmtohome;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    RecyclerView productRecycler;
    ArrayList<Product> list;
    ProductAdapter adapter;

    EditText searchEt;
    ImageView aboutBtn;
    CardView cartBtn;

    CardView fruitsCategory, vegetableCategory, grainsCategory, dairyCategory;
    CardView allCategory, spicesCategory, nutsSeedsCategory;

    DatabaseReference reference;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        productRecycler = view.findViewById(R.id.productRecycler);
        searchEt = view.findViewById(R.id.searchEt);
        aboutBtn = view.findViewById(R.id.aboutBtn);

        cartBtn = view.findViewById(R.id.cartBtn);

        fruitsCategory = view.findViewById(R.id.fruitsCategory);
        vegetableCategory = view.findViewById(R.id.vegetableCategory);
        grainsCategory = view.findViewById(R.id.grainsCategory);
        dairyCategory = view.findViewById(R.id.dairyCategory);

        allCategory = view.findViewById(R.id.allCategory);
        spicesCategory = view.findViewById(R.id.spicesCategory);
        nutsSeedsCategory = view.findViewById(R.id.nutsSeedsCategory);

        aboutBtn.setOnClickListener(v ->
                startActivity(new Intent(getContext(), AboutUsActivity.class))
        );

        if (cartBtn != null) {
            cartBtn.setOnClickListener(v -> {
                if (getContext() != null) {
                    startActivity(new Intent(getContext(), CartActivity.class));
                }
            });
        }

        productRecycler.setLayoutManager(new LinearLayoutManager(getContext()));

        list = new ArrayList<>();

        adapter = new ProductAdapter(getContext(), list, "customer");
        productRecycler.setAdapter(adapter);

        reference = FirebaseDatabase.getInstance().getReference("Products");

        loadAllProducts();

        // Search on text change
        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        // Search on keyboard button
        searchEt.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                        actionId == EditorInfo.IME_ACTION_DONE) {
                    filterProducts(searchEt.getText().toString());
                    return true;
                }
                return false;
            }
        });

        // Category clicks
        fruitsCategory.setOnClickListener(v -> filterByCategory("Fruits"));
        vegetableCategory.setOnClickListener(v -> filterByCategory("Vegetables"));
        grainsCategory.setOnClickListener(v -> filterByCategory("Grains"));
        dairyCategory.setOnClickListener(v -> filterByCategory("Dairy"));
        allCategory.setOnClickListener(v -> loadAllProducts());
        spicesCategory.setOnClickListener(v -> filterByCategory("Spices"));
        nutsSeedsCategory.setOnClickListener(v -> filterByCategory("Nuts & Seeds"));

        return view;
    }

    private void loadAllProducts() {
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                list.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Product product = ds.getValue(Product.class);
                    if (product != null) {
                        list.add(product);
                    }
                }

                adapter.updateList(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void filterByCategory(String category) {

        ArrayList<Product> filtered = new ArrayList<>();

        for (Product p : list) {
            if (p.getCategory() != null &&
                    p.getCategory().equalsIgnoreCase(category)) {
                filtered.add(p);
            }
        }

        adapter.updateList(filtered);


        if (filtered.isEmpty()) {
            Toast.makeText(getContext(), "No products found in " + category, Toast.LENGTH_SHORT).show();
        }
    }

    private void filterProducts(String text) {

        if (text == null || text.isEmpty()) {
            loadAllProducts();
            return;
        }

        ArrayList<Product> filteredList = new ArrayList<>();

        for (Product product : list) {
            if (product.getName() != null &&
                    product.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(product);
            }
        }

        adapter.updateList(filteredList);


        if (filteredList.isEmpty()) {
            Toast.makeText(getContext(), "🔍 No products found for \"" + text + "\"", Toast.LENGTH_SHORT).show();
        }
    }
}