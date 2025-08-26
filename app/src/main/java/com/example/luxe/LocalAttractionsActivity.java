package com.example.luxe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LocalAttractionsActivity extends AppCompatActivity {

    private Button callNowButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_local_attractions);

        // Initialize the Call Now button
        callNowButton = findViewById(R.id.callNowButton);

        // Set up a click listener for the button
        callNowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Hotel phone number to call
                String phoneNumber = "+123456789"; // Replace with actual phone number

                // Create an Intent to dial the phone number
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:" + phoneNumber));

                // Check if the device has a dialer app
                if (callIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(callIntent); // Start the dialer activity
                }
            }
        });
    }
}
