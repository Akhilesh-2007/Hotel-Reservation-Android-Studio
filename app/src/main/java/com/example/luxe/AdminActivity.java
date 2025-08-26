package com.example.luxe;
import com.example.luxe.R;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.example.luxe.ApproveRoomActivity;
import com.example.luxe.ApproveServiceActivity;
import com.example.luxe.ManageHotelActivity;
import com.example.luxe.ManageRoomActivity;
import com.example.luxe.ManageServiceActivity;
import com.example.luxe.WelcomeActivity;

public class AdminActivity extends AppCompatActivity {

    Button btnApproveRoom, btnApproveService, btnManageRoom, btnManageService, btnManageHotel, btnLogout;
    private View btnManageNotifications;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize buttons
        btnApproveRoom = findViewById(R.id.btn_approve_room);
        btnApproveService = findViewById(R.id.btn_approve_service);
        btnManageRoom = findViewById(R.id.btn_manage_room);
        btnManageService = findViewById(R.id.btn_manage_service);
        btnManageHotel = findViewById(R.id.btn_manage_hotel);
        btnLogout = findViewById(R.id.btn_logout);
        btnManageNotifications= findViewById(R.id.btn_manage_notifications);

        // Button Click Listeners
        btnApproveRoom.setOnClickListener(v -> openActivity(ApproveRoomActivity.class));
        btnApproveService.setOnClickListener(v -> openActivity(ApproveServiceActivity.class));
        btnManageRoom.setOnClickListener(v -> openActivity(ManageRoomActivity.class));
        btnManageService.setOnClickListener(v -> openActivity(ManageServiceActivity.class));
        btnManageHotel.setOnClickListener(v -> openActivity(ManageHotelActivity.class));
        btnManageNotifications.setOnClickListener(v -> openActivity(ManageNotifiActivity.class));
        btnLogout.setOnClickListener(v -> logoutAdmin());
    }

    // Function to open different activities
    private void openActivity(Class<?> activityClass) {
        Intent intent = new Intent(AdminActivity.this, activityClass);
        startActivity(intent);
    }

    // Function to log out admin
    private void logoutAdmin() {
        Intent intent = new Intent(AdminActivity.this, WelcomeActivity.class);
        startActivity(intent);
        finish(); // Close Admin Panel
    }


}