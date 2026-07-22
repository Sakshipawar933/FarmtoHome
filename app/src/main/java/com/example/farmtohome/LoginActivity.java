package com.example.farmtohome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    Button farmerBtn, customerBtn;
    TextView registerText, forgotPassword;
    EditText email, password;

    FirebaseAuth auth;
    DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference("Users");

        farmerBtn = findViewById(R.id.farmerBtn);
        customerBtn = findViewById(R.id.customerBtn);
        registerText = findViewById(R.id.registerText);
        forgotPassword = findViewById(R.id.forgotPassword);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);

        farmerBtn.setOnClickListener(v -> loginUser("farmer"));
        customerBtn.setOnClickListener(v -> loginUser("customer"));

        registerText.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        forgotPassword.setOnClickListener(v -> {
            String userEmail = email.getText().toString().trim();

            if (userEmail.isEmpty()) {
                email.setError("Enter email first");
                return;
            }

            auth.sendPasswordResetEmail(userEmail)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this,
                                    "Reset link sent",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this,
                                    task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void loginUser(String roleType) {

        String userEmail = email.getText().toString().trim();
        String userPass = password.getText().toString().trim();

        if (userEmail.isEmpty() || userPass.isEmpty()) {
            Toast.makeText(this,
                    "Enter email & password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(userEmail, userPass)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        // ✅ SAFE CHECK ADDED
                        if (auth.getCurrentUser() == null) {
                            Toast.makeText(this,
                                    "Login failed. Try again.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String userId = auth.getCurrentUser().getUid();

                        database.child(userId)
                                .addListenerForSingleValueEvent(new ValueEventListener() {

                                    @Override
                                    public void onDataChange(DataSnapshot snapshot) {

                                        if (!snapshot.exists()) {
                                            Toast.makeText(LoginActivity.this,
                                                    "User data not found",
                                                    Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        String role = snapshot.child("role")
                                                .getValue(String.class);

                                        if (role == null) {
                                            Toast.makeText(LoginActivity.this,
                                                    "Role missing in database",
                                                    Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        if (role.equals(roleType)) {

                                            Toast.makeText(LoginActivity.this,
                                                    "Login Success",
                                                    Toast.LENGTH_SHORT).show();

                                            if (role.equals("farmer")) {
                                                startActivity(new Intent(
                                                        LoginActivity.this,
                                                        FarmerDashboard.class));
                                            } else {
                                                startActivity(new Intent(
                                                        LoginActivity.this,
                                                        CustomerDashboard.class));
                                            }

                                            finish();

                                        } else {
                                            Toast.makeText(LoginActivity.this,
                                                    "Wrong role selected",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(DatabaseError error) {
                                        Toast.makeText(LoginActivity.this,
                                                error.getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });

                    } else {
                        Toast.makeText(LoginActivity.this,
                                task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}