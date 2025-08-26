package com.example.luxe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class AdminLogin extends AppCompatActivity {

    private EditText editTextUsername;
    private EditText editTextPassword;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize the views
        editTextUsername = findViewById(R.id.editText_username);
        editTextPassword = findViewById(R.id.editText_password);

        // Handle login button click
        findViewById(R.id.button_login).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get username and password from the EditText fields
                String username = editTextUsername.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();

                // Check if the credentials are correct
                checkCredentials(username, password);
            }
        });

//        // Register button click
//        Button button_register = findViewById(R.id.button_register);
//        button_register.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Get username and password from the EditText fields
//                String username = editTextUsername.getText().toString().trim();
//                String password = editTextPassword.getText().toString().trim();
//
//                // Save the new admin credentials to Firestore
//                saveCredentials(username, password);
//            }
//        });
    }

    private void saveCredentials(String username, String password) {
        // Save the new admin credentials in Firestore
        if (!username.isEmpty() && !password.isEmpty()) {
            Admin admin = new Admin(username, password); // Create Admin object with username and password

            // Save the admin object in the Firestore "admins" collection with the username as the document ID
            db.collection("admins")
                    .document(username)
                    .set(admin)
                    .addOnSuccessListener(aVoid -> Toast.makeText(AdminLogin.this, "Admin registered successfully", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(AdminLogin.this, "Error saving admin", Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(AdminLogin.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkCredentials(String username, String password) {
        // Retrieve stored credentials and check if they match
        db.collection("admins").document(username).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            Admin admin = document.toObject(Admin.class);
                            if (admin != null && admin.getPassword().equals(password)) {
                                // If credentials match, proceed to Admin Activity
                                Intent intent = new Intent(AdminLogin.this, AdminActivity.class);
                                startActivity(intent);
                                finish();  // Close the login screen
                            } else {
                                Toast.makeText(AdminLogin.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(AdminLogin.this, "Admin not found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(AdminLogin.this, "Error checking credentials", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Admin class to represent the structure of the data
    public static class Admin {
        private String username;
        private String password;

        public Admin() { }

        public Admin(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }
    }
}
