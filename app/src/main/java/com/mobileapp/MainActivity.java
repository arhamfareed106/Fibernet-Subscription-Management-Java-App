package com.mobileapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import com.mobileapp.view.LoginActivity; // Add import for LoginActivity

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Redirect to login activity after a short delay to show the welcome message
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                // Don't finish MainActivity here - let the user navigate back if needed
                // finish(); // Commented out to prevent the app from closing
            }
        }, 2000); // 2 seconds delay
    }
}