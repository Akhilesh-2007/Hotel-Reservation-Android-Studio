package com.example.luxe;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class ServiceReservation extends AppCompatActivity {

    private EditText etGuestName, etGuestId;
    private TextView tvGuestDetails, tvSelectedDate;
    private Button btnConfirm, btnSelectDate, btnSpa, btnDining, btnPoolside, btnBeachTour;
    private String guestName, guestId, selectedDate;
    private boolean detailsConfirmed = false; // Tracks confirmation

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_reservation);

        // Initialize UI components
        etGuestName = findViewById(R.id.etGuestName);
        etGuestId = findViewById(R.id.etGuestId);
        tvGuestDetails = findViewById(R.id.tvGuestDetails);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSpa = findViewById(R.id.btnSpa);
        btnDining = findViewById(R.id.btnDining);
        btnPoolside = findViewById(R.id.btnPoolside);
        btnBeachTour = findViewById(R.id.btnBeachTour);

        // Disable service buttons initially
        enableServiceButtons(false);

        // Confirm guest details before booking
        btnConfirm.setOnClickListener(v -> {
            guestName = etGuestName.getText().toString().trim();
            guestId = etGuestId.getText().toString().trim();

            if (TextUtils.isEmpty(guestName) || TextUtils.isEmpty(guestId)) {
                Toast.makeText(ServiceReservation.this, "Please enter both Guest Name and Guest ID", Toast.LENGTH_SHORT).show();
            } else {
                tvGuestDetails.setText("Guest: " + guestName + "\nGuest ID: " + guestId);
                detailsConfirmed = true;
                enableServiceButtons(true);
                Toast.makeText(ServiceReservation.this, "Details Confirmed! Now you can select a date and book a service.", Toast.LENGTH_SHORT).show();
            }
        });

        // Date Picker to select reservation date
        btnSelectDate.setOnClickListener(v -> showDatePicker());

        // Set onClickListeners for each service button
        btnSpa.setOnClickListener(v -> bookService("Spa"));
        btnDining.setOnClickListener(v -> bookService("Dining"));
        btnPoolside.setOnClickListener(v -> bookService("Poolside Cabanas"));
        btnBeachTour.setOnClickListener(v -> bookService("Beach Tour"));
    }

    // Enable or disable service booking buttons
    private void enableServiceButtons(boolean enable) {
        btnSpa.setEnabled(enable);
        btnDining.setEnabled(enable);
        btnPoolside.setEnabled(enable);
        btnBeachTour.setEnabled(enable);
        btnSelectDate.setEnabled(enable);
    }

    // Show Date Picker Dialog
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
            tvSelectedDate.setText("Selected Date: " + selectedDate);
        }, year, month, day);

        datePickerDialog.show();
    }

    // Method to handle service booking with availability check
    private void bookService(String service) {
        if (!detailsConfirmed || selectedDate == null) {
            Toast.makeText(this, "Please confirm details and select a date!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isServiceBooked(service, selectedDate)) {
            Toast.makeText(this, "This service is already booked on " + selectedDate + "!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save booking
        saveBooking(service, selectedDate);

        Toast.makeText(ServiceReservation.this, "Booking: " + service + " on " + selectedDate, Toast.LENGTH_SHORT).show();

        // Pass data to BookingConfirmationActivity
        Intent intent = new Intent(ServiceReservation.this, BookingConfirmationActivity.class);
        intent.putExtra("service", service);
        intent.putExtra("guestId", guestId);
        intent.putExtra("guestName", guestName);
        intent.putExtra("selectedDate", selectedDate);
        startActivity(intent);
    }

    // Check if the service is already booked on the selected date
    private boolean isServiceBooked(String service, String date) {
        SharedPreferences sharedPreferences = getSharedPreferences("ServiceBookings", Context.MODE_PRIVATE);
        return sharedPreferences.contains(service + "_" + date);
    }

    // Save the booking to SharedPreferences
    private void saveBooking(String service, String date) {
        SharedPreferences sharedPreferences = getSharedPreferences("ServiceBookings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(service + "_" + date, "Booked");
        editor.apply();
    }
}
