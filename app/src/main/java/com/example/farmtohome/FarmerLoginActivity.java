package com.example.farmtohome;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;



public class FarmerLoginActivity extends AppCompatActivity {

    EditText phone;
    Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_login);

        phone = findViewById(R.id.phone);
        loginBtn = findViewById(R.id.loginBtn);

        loginBtn.setOnClickListener(v -> {
            String p = phone.getText().toString();

            if(p.isEmpty()){
                phone.setError("Enter phone number");
            } else {
                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

                startActivity(new Intent(FarmerLoginActivity.this, FarmerDashboard.class));
            }
        });
    }
}