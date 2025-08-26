package com.example.luxe;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class User_Proffile extends AppCompatActivity {

    private TextView tvFullName, tvEmail, tvUserId;
    private Button btnEdit;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        // Initialize UI components
        initializeViews();

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Fetch user data
        fetchUserData();

        // Edit button click listener
        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    private void initializeViews() {
        tvFullName = findViewById(R.id.tvFullName);
        tvEmail = findViewById(R.id.tvEmail);
        tvUserId = findViewById(R.id.tvUserId);
        btnEdit = findViewById(R.id.btnEdit);
    }

    private void fetchUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            tvUserId.setText("User ID: " + userId);

            DocumentReference userRef = db.collection("Users").document(userId);
            userRef.get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String fullName = documentSnapshot.getString("fullName");
                            String email = documentSnapshot.getString("email");

                            tvFullName.setText("Full Name: " + fullName);
                            tvEmail.setText("Email: " + email);
                        } else {
                            showToast("User data not found!");
                        }
                    })
                    .addOnFailureListener(e -> showToast("Error fetching data: " + e.getMessage()));
        } else {
            showToast("User not logged in!");
        }
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Full Name");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        builder.setView(view);

        EditText etNewFullName = view.findViewById(R.id.etNewFullName);

        // Pre-fill current values
        String currentFullName = tvFullName.getText().toString().replace("Full Name: ", "");
        etNewFullName.setText(currentFullName);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newFullName = etNewFullName.getText().toString().trim();
            if (!newFullName.isEmpty()) {
                updateFirestoreFullName(newFullName);
            } else {
                showToast("Full name cannot be empty");
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void updateFirestoreFullName(String newFullName) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DocumentReference userRef = db.collection("Users").document(userId);

            Map<String, Object> updates = new HashMap<>();
            updates.put("fullName", newFullName);

            userRef.update(updates)
                    .addOnSuccessListener(aVoid -> {
                        showToast("Full Name Updated Successfully!");
                        tvFullName.setText("Full Name: " + newFullName);
                    })
                    .addOnFailureListener(e -> showToast("Failed to update full name: " + e.getMessage()));
        }
    }

    private void showToast(String message) {
        Toast.makeText(User_Proffile.this, message, Toast.LENGTH_SHORT).show();
    }
}
