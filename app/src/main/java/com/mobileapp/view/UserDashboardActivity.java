package com.mobileapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.mobileapp.R;
import com.mobileapp.database.DatabaseHelper;
import com.mobileapp.utils.AuthUtils;

public class UserDashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvTotalOrders, tvActiveOrders, tvApprovedOrders, tvRejectedOrders;
    private Button btnRaiseOrder, btnViewOrders, btnLogout;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        if (!AuthUtils.isNormalUser()) {
            Toast.makeText(this, "Access denied. Normal user privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupDatabase();
        setupClickListeners();
        loadDashboardData();
    }

    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvActiveOrders = findViewById(R.id.tvActiveOrders);
        tvApprovedOrders = findViewById(R.id.tvApprovedOrders);
        tvRejectedOrders = findViewById(R.id.tvRejectedOrders);
        btnRaiseOrder = findViewById(R.id.btnRaiseOrder);
        btnViewOrders = findViewById(R.id.btnViewOrders);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupClickListeners() {
        btnRaiseOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UserDashboardActivity.this, OrderFormActivity.class));
            }
        });

        btnViewOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UserDashboardActivity.this, OrderListActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AuthUtils.logout();
                startActivity(new Intent(UserDashboardActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void loadDashboardData() {
        // Set welcome message
        String welcomeMessage = "Welcome, " + AuthUtils.getCurrentUser().getFullName() + "!";
        tvWelcome.setText(welcomeMessage);

        // Load order statistics for current user
        int userId = AuthUtils.getCurrentUser().getId();
        java.util.List<com.mobileapp.model.Order> userOrders = databaseHelper.getOrdersByUserId(userId);
        
        int totalOrders = userOrders.size();
        int activeOrders = 0;
        int approvedOrders = 0;
        int rejectedOrders = 0;
        
        for (com.mobileapp.model.Order order : userOrders) {
            switch (order.getStatus()) {
                case "active":
                    activeOrders++;
                    break;
                case "approved":
                    approvedOrders++;
                    break;
                case "rejected":
                    rejectedOrders++;
                    break;
            }
        }
        
        tvTotalOrders.setText(String.valueOf(totalOrders));
        tvActiveOrders.setText(String.valueOf(activeOrders));
        tvApprovedOrders.setText(String.valueOf(approvedOrders));
        tvRejectedOrders.setText(String.valueOf(rejectedOrders));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh dashboard data when returning to this activity
        if (AuthUtils.isNormalUser()) {
            loadDashboardData();
        } else {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(UserDashboardActivity.this, LoginActivity.class));
            finish();
        }
    }
}