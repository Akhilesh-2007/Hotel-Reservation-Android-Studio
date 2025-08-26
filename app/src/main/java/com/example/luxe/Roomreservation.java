package com.example.luxe;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class Roomreservation extends AppCompatActivity {

    private EditText etCheckInDate, etCheckOutDate, etGuestName, etGuestID;
    private TextView tvRoomType, tvRoomDescription, tvRoomPrice;
    private Button btnBookRoom;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roomreservation);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Find elements
        etCheckInDate = findViewById(R.id.etCheckInDate);
        etCheckOutDate = findViewById(R.id.etCheckOutDate);
        etGuestName = findViewById(R.id.etGuestName);
        etGuestID = findViewById(R.id.etGuestID);
        tvRoomType = findViewById(R.id.tvRoomType1);
        tvRoomDescription = findViewById(R.id.tvRoomDescription1);
        tvRoomPrice = findViewById(R.id.tvRoomPrice1);
        btnBookRoom = findViewById(R.id.btnBookRoom);

        // Calendar instance for DatePickerDialog
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");

        // Set DatePicker for Check-In Date
        etCheckInDate.setOnClickListener(v -> showDatePickerDialog(etCheckInDate, calendar, dateFormat));

        // Set DatePicker for Check-Out Date
        etCheckOutDate.setOnClickListener(v -> showDatePickerDialog(etCheckOutDate, calendar, dateFormat));

        // Set button click event
        btnBookRoom.setOnClickListener(v -> bookRoom());
    }

    private void showDatePickerDialog(EditText editText, Calendar calendar, SimpleDateFormat dateFormat) {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            editText.setText(dateFormat.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void bookRoom() {
        String checkIn = etCheckInDate.getText().toString().trim();
        String checkOut = etCheckOutDate.getText().toString().trim();
        String guestName = etGuestName.getText().toString().trim();
        String guestID = etGuestID.getText().toString().trim();
        String roomType = tvRoomType.getText().toString();
        String roomDescription = tvRoomDescription.getText().toString();
        String roomPrice = tvRoomPrice.getText().toString();

        // Validation
        if (checkIn.isEmpty() || checkOut.isEmpty() || guestName.isEmpty() || guestID.isEmpty()) {
            Toast.makeText(this, "Please enter all required details", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current user
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = user.getUid();

        // Create reservation data
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("userId", userId);
        reservation.put("guestName", guestName);
        reservation.put("guestID", guestID);
        reservation.put("checkInDate", checkIn);
        reservation.put("checkOutDate", checkOut);
        reservation.put("roomType", roomType);
        reservation.put("roomDescription", roomDescription);
        reservation.put("roomPrice", roomPrice);

        // Store reservation in Firestore
        db.collection("Reservations").add(reservation)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(Roomreservation.this, "Room Reserved Successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close activity after booking
                })
                .addOnFailureListener(e -> Toast.makeText(Roomreservation.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}