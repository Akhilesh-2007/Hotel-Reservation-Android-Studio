package com.example.luxe;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class NotificationActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private LinearLayout notificationListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notification);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize views
        notificationListContainer = findViewById(R.id.notificationListContainer);

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Fetch user notifications
        fetchUserNotifications();
    }

    private void fetchUserNotifications() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        notificationListContainer.removeAllViews();

        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserId = user.getUid();

        db.collection("Notifications")
                .whereEqualTo("userId", currentUserId)
                .whereEqualTo("isRead", false)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    Log.d("Firestore", "Query completed");
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        Log.d("Firestore", "Query successful, snapshot: " + (querySnapshot != null ? querySnapshot.size() : "null"));
                        // ... rest of your code ...
                    } else {
                        Exception e = task.getException();
                        Log.e("Firestore", "Complete error details: " + e.getMessage(), e);
                        e.printStackTrace(); // This will print the full stack trace
                        // ... rest of your error handling ...
                    }
                });
    }
    private void addNotificationToUI(String message) {
        View notificationView = LayoutInflater.from(this).inflate(R.layout.item_notification, null);
        TextView tvNotificationMessage = notificationView.findViewById(R.id.tvNotificationMessage);
        tvNotificationMessage.setText(message);
        notificationListContainer.addView(notificationView);
    }
}
