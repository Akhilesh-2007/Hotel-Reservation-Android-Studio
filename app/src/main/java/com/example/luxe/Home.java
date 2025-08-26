package com.example.luxe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class Home extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Find the "Reserve Now" button by its ID
        Button btnReserve = findViewById(R.id.roomReservationButton);

        // Set an onClickListener to open Roomreservation activity
        btnReserve.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, Roomreservation.class);
            startActivity(intent);
        });

        // Find the "Service Reservation" button by its correct ID
        Button btnServiceReserve = findViewById(R.id.btnServiceReserve);

        // Set an onClickListener to open ServiceReservation activity
        btnServiceReserve.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, ServiceReservation.class);
            startActivity(intent);
        });

        Button hotelInfoButton = findViewById(R.id.hotelInfoButton);

        // Set an OnClickListener for the button
        hotelInfoButton.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, LocalAttractionsActivity.class);
            startActivity(intent);  // Start the LocalAttractionsActivity
        });

        // Button to go to Profile Page
        Button homeButton = findViewById(R.id.profileButton);
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, User_Proffile.class);
            startActivity(intent);
        });

        ImageView notificationIcon = findViewById(R.id.notificationIcon);

        // Set an OnClickListener for the notification icon
        notificationIcon.setOnClickListener(v -> {
            // Navigate to the notification page (where details of the notification are displayed)
            Intent intent = new Intent(Home.this, NotificationActivity.class);
            startActivity(intent);
        });

        // Handle notifications
        checkReservationStatus();
    }

    private void checkReservationStatus() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Notifications")
                .whereEqualTo("isRead", false)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        showNotificationIcon(true);
                    } else {
                        showNotificationIcon(false);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(Home.this, "Failed to check notifications", Toast.LENGTH_SHORT).show()
                );
    }


    private void showNotificationIcon(boolean showRedDot) {
        ImageView notificationIcon = findViewById(R.id.notificationIcon);
        if (showRedDot) {
            notificationIcon.setColorFilter(getResources().getColor(android.R.color.holo_red_dark));
        } else {
            notificationIcon.clearColorFilter();
        }
    }

}
