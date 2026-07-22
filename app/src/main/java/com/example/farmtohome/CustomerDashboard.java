package com.example.farmtohome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class CustomerDashboard extends AppCompatActivity {

    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        bottomNav = findViewById(R.id.bottomNav);

        loadFragment(new HomeFragment());

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.home) {
                loadFragment(new HomeFragment());

            } else if (id == R.id.orders) {
                loadFragment(new MyOrdersFragment());

            } else if (id == R.id.profile) {
                loadFragment(new ProfileFragment());

            } else if (id == R.id.logout) {

                FirebaseAuth.getInstance().signOut();

                Toast.makeText(this,
                        "Logged out",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        CustomerDashboard.this,
                        LoginActivity.class
                );

                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        if (fragment == null) return;

        try {
            if (findViewById(R.id.frameLayout) == null) return;

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frameLayout, fragment)
                    .commit();

        } catch (Exception ignored) {
        }
    }
}