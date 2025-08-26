package com.example.luxe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class ApproveRoomActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private LinearLayout reservationListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_approve_room);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize views
        reservationListContainer = findViewById(R.id.reservationListContainer);

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Fetch reservation details
        fetchReservationDetails();
    }

    private void fetchReservationDetails() {
        db.collection("Reservations")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null && !querySnapshot.isEmpty()) {
                            for (QueryDocumentSnapshot document : querySnapshot) {
                                // Get data from Firestore
                                String guestName = document.getString("guestName");
                                String guestID = document.getString("guestID");
                                String checkInDate = document.getString("checkInDate");
                                String checkOutDate = document.getString("checkOutDate");
                                String roomType = document.getString("roomType");
                                String roomDescription = document.getString("roomDescription");
                                String roomPrice = document.getString("roomPrice");
                                String reservationId = document.getId();  // Get document ID to use for approve/remove

                                // Create a view for each reservation and add it to the container
                                addReservationToUI(guestName, guestID, checkInDate, checkOutDate, roomType, roomDescription, roomPrice, reservationId);
                            }
                        } else {
                            Toast.makeText(ApproveRoomActivity.this, "No reservations found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(ApproveRoomActivity.this, "Error fetching reservations: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addReservationToUI(String guestName, String guestID, String checkInDate, String checkOutDate, String roomType, String roomDescription, String roomPrice, String reservationId) {
        // Inflate reservation item layout
        View reservationView = LayoutInflater.from(this).inflate(R.layout.item_reservation, null);

        // Set reservation details to views
        TextView tvGuestName = reservationView.findViewById(R.id.tvGuestName);
        TextView tvGuestID = reservationView.findViewById(R.id.tvGuestID);
        TextView tvCheckInDate = reservationView.findViewById(R.id.tvCheckInDate);
        TextView tvCheckOutDate = reservationView.findViewById(R.id.tvCheckOutDate);
        TextView tvRoomType = reservationView.findViewById(R.id.tvRoomType);
        TextView tvRoomDescription = reservationView.findViewById(R.id.tvRoomDescription);
        TextView tvRoomPrice = reservationView.findViewById(R.id.tvRoomPrice);

        tvGuestName.setText("Guest Name: " + guestName);
        tvGuestID.setText("Guest ID: " + guestID);
        tvCheckInDate.setText("Check-In: " + checkInDate);
        tvCheckOutDate.setText("Check-Out: " + checkOutDate);
        tvRoomType.setText("Room Type: " + roomType);
        tvRoomDescription.setText("Room Description: " + roomDescription);
        tvRoomPrice.setText("Room Price: " + roomPrice);

        // Find buttons
        Button btnApprove = reservationView.findViewById(R.id.btnApprove);
        Button btnRemove = reservationView.findViewById(R.id.btnRemove);

        // Set onClick listeners for the buttons
        btnApprove.setOnClickListener(v -> approveReservation(reservationId));
        btnRemove.setOnClickListener(v -> removeReservation(reservationId));

        // Add the reservation view to the container
        reservationListContainer.addView(reservationView);
    }

    private void approveReservation(String reservationId) {
        db.collection("Reservations")
                .document(reservationId)
                .update("status", "approved")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ApproveRoomActivity.this, "Reservation Approved", Toast.LENGTH_SHORT).show();
                    sendNotificationToUser(reservationId, "Your reservation has been approved!");
                })
                .addOnFailureListener(e -> Toast.makeText(ApproveRoomActivity.this, "Error approving reservation: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void removeReservation(String reservationId) {
        db.collection("Reservations")
                .document(reservationId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ApproveRoomActivity.this, "Reservation Removed", Toast.LENGTH_SHORT).show();
                    sendNotificationToUser(reservationId, "Your reservation has been removed.");
                    // You can also remove the reservation from the list UI if needed
                })
                .addOnFailureListener(e -> Toast.makeText(ApproveRoomActivity.this, "Error removing reservation: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
    private void sendNotificationToUser(String reservationId, String message) {
        // First get the userId from the reservation
        db.collection("Reservations")
                .document(reservationId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userId = documentSnapshot.getString("userId"); // Get userId from reservation

                        // Create and save notification with userId
                        NotificationModel notification = new NotificationModel(
                                reservationId,
                                message,
                                false,  // unread
                                userId  // associate with specific user
                        );

                        db.collection("Notifications")
                                .add(notification)
                                .addOnSuccessListener(documentReference ->
                                        Toast.makeText(ApproveRoomActivity.this, "User notified", Toast.LENGTH_SHORT).show()
                                )
                                .addOnFailureListener(e ->
                                        Toast.makeText(ApproveRoomActivity.this, "Failed to send notification: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                );
                    }
                });
    }

    public class NotificationModel {
        private String reservationId;
        private String message;
        private boolean isRead;
        private long timestamp;  // Add timestamp
        private String userId;   // Add userId to associate notification with specific user

        public NotificationModel() {}

        public NotificationModel(String reservationId, String message, boolean isRead, String userId) {
            this.reservationId = reservationId;
            this.message = message;
            this.isRead = isRead;
            this.timestamp = System.currentTimeMillis();  // Set current timestamp
            this.userId = userId;  // Store user ID
        }



        public String getReservationId() { return reservationId; }
        public String getMessage() { return message; }
        public boolean isRead() { return isRead; }
        public long getTimestamp() { return timestamp; }
        public String getUserId() { return userId; }
    }
}



