package com.example.farmtohome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity {

    EditText name, phone, email, password, confirmPassword, address;
    RadioGroup roleGroup;
    Button registerBtn;

    FirebaseAuth auth;
    DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Firebase
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference("Users");

        // EditTexts
        name = findViewById(R.id.name);
        phone = findViewById(R.id.phone);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirmPassword);
        address = findViewById(R.id.address);

        // Radio Group
        roleGroup = findViewById(R.id.roleGroup);

        // Button
        registerBtn = findViewById(R.id.registerBtn);

        registerBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String userName = name.getText().toString().trim();
        String userPhone = phone.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPass = password.getText().toString().trim();
        String confirmPass = confirmPassword.getText().toString().trim();
        String userAddress = address.getText().toString().trim();

        int selectedId = roleGroup.getCheckedRadioButtonId();

        // Validations
        if (userName.isEmpty() ||
                userPhone.isEmpty() ||
                userEmail.isEmpty() ||
                userPass.isEmpty() ||
                confirmPass.isEmpty() ||
                userAddress.isEmpty()) {

            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userPass.length() < 6) {
            Toast.makeText(this, "Password must be 6+ characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!userPass.equals(confirmPass)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedId == -1) {
            Toast.makeText(this, "Select Role", Toast.LENGTH_SHORT).show();
            return;
        }

        String role;

        if (selectedId == R.id.farmerRadio) {
            role = "farmer";
        } else {
            role = "customer";
        }

        // Create User
        auth.createUserWithEmailAndPassword(userEmail, userPass)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String userId = auth.getCurrentUser().getUid();

                        HashMap<String, Object> userMap = new HashMap<>();

                        userMap.put("name", userName);
                        userMap.put("phone", userPhone);
                        userMap.put("email", userEmail);
                        userMap.put("address", userAddress);
                        userMap.put("role", role);

                        // Save in Realtime Database
                        database.child(userId).setValue(userMap)
                                .addOnCompleteListener(task1 -> {

                                    if (task1.isSuccessful()) {

                                        Toast.makeText(
                                                RegisterActivity.this,
                                                "Registered Successfully",
                                                Toast.LENGTH_SHORT
                                        ).show();

                                        startActivity(new Intent(
                                                RegisterActivity.this,
                                                LoginActivity.class
                                        ));

                                        finish();

                                    } else {

                                        Toast.makeText(
                                                RegisterActivity.this,
                                                "Database Error",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                });

                    } else {

                        Toast.makeText(
                                RegisterActivity.this,
                                "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}