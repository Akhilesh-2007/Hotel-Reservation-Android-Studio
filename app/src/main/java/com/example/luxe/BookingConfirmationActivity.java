package com.example.luxe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BookingConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_booking_confirmation);  // Ensure this matches your XML layout

        // Make system bar insets apply to the content
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvBookingDetails), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Retrieve guest information from intent
        String service = getIntent().getStringExtra("service");
        String guestId = getIntent().getStringExtra("guestId");

        // Find the TextView for booking details
        TextView tvBookingDetails = findViewById(R.id.tvBookingDetails);

        // Display the service and guest details
        if (service != null && guestId != null) {
            String bookingDetails = "Service: " + service + "\nGuest ID: " + guestId;
            tvBookingDetails.setText(bookingDetails);
        }

        // Optionally, the Confirm Booking button is automatically linked via `android:onClick`
    }

    // This method handles the booking confirmation process when the button is clicked
    public void confirmBooking(View view) {
        String service = getIntent().getStringExtra("service");
        String guestId = getIntent().getStringExtra("guestId");

        if (service != null && guestId != null) {
            // Simulate processing the reservation (e.g., saving to a database or making an API call)
            // For simplicity, we'll show a Toast message
            Toast.makeText(this, "Booking Confirmed for " + service + " (Guest ID: " + guestId + ")", Toast.LENGTH_SHORT).show();

            // Optionally, navigate to the home page or any other activity after confirming the booking
            Intent intent = new Intent(BookingConfirmationActivity.this, Home.class);
            startActivity(intent);
            finish();  // Close the current activity
        } else {
            // If service or guestId is missing, show an error message
            Toast.makeText(this, "Error: Unable to confirm booking. Missing details.", Toast.LENGTH_LONG).show();
        }
    }
}
