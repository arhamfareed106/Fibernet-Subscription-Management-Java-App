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

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvTotalOrders, tvActiveOrders, tvRejectedOrders, tvTotalCommission;
    private Button btnViewOrders, btnViewUsers, btnLogout;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        if (!AuthUtils.isAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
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
        tvRejectedOrders = findViewById(R.id.tvRejectedOrders);
        tvTotalCommission = findViewById(R.id.tvTotalCommission);
        btnViewOrders = findViewById(R.id.btnViewOrders);
        btnViewUsers = findViewById(R.id.btnViewUsers);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupClickListeners() {
        btnViewOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminDashboardActivity.this, OrderListActivity.class));
            }
        });

        btnViewUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminDashboardActivity.this, UserListActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AuthUtils.logout();
                startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void loadDashboardData() {
        // Set welcome message
        String welcomeMessage = "Welcome, Admin " + AuthUtils.getCurrentUser().getFullName() + "!";
        tvWelcome.setText(welcomeMessage);

        // Load order statistics
        int totalOrders = databaseHelper.getOrdersCount();
        int activeOrders = databaseHelper.getOrdersCountByStatus("active");
        int rejectedOrders = databaseHelper.getOrdersCountByStatus("rejected");
        int approvedOrders = databaseHelper.getOrdersCountByStatus("approved");
        
        tvTotalOrders.setText(String.valueOf(totalOrders));
        tvActiveOrders.setText(String.valueOf(activeOrders));
        tvRejectedOrders.setText(String.valueOf(rejectedOrders));

        // Calculate total commission for admin (only from approved orders)
        double totalCommission = calculateTotalCommissionFromApprovedOrders();
        tvTotalCommission.setText(String.format("%.2f OMR", totalCommission));
    }

    private double calculateTotalCommissionFromApprovedOrders() {
        // Get total commission from the commissions table for this admin
        int currentAdminId = AuthUtils.getCurrentUser().getId();
        return databaseHelper.getTotalCommissionByAdmin(currentAdminId);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh dashboard data when returning to this activity
        if (AuthUtils.isAdmin()) {
            loadDashboardData();
        } else {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
            finish();
        }
    }
}