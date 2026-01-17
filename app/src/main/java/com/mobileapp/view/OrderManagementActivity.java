package com.mobileapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.mobileapp.R;
import com.mobileapp.database.DatabaseHelper;
import com.mobileapp.model.Order;
import com.mobileapp.model.SubscriptionPlan;
import com.mobileapp.utils.AuthUtils;

public class OrderManagementActivity extends AppCompatActivity {
    private TextView tvCustomerName, tvCustomerMobile, tvCustomerAddress, tvSubscriptionPlan, tvAdditionalNotes, tvOrderDate, tvOrderStatus;
    private EditText etAdminNotes;
    private Button btnApprove, btnReject, btnBack;
    private DatabaseHelper databaseHelper;
    private Order order;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_management);

        if (!AuthUtils.isAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get order ID from intent (we'll pass this when implementing the order list click)
        orderId = getIntent().getIntExtra("ORDER_ID", -1);
        if (orderId == -1) {
            Toast.makeText(this, "Invalid order ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupDatabase();
        loadOrderDetails();
        setupClickListeners();
    }

    private void initializeViews() {
        tvCustomerName = findViewById(R.id.tvCustomerName);
        tvCustomerMobile = findViewById(R.id.tvCustomerMobile);
        tvCustomerAddress = findViewById(R.id.tvCustomerAddress);
        tvSubscriptionPlan = findViewById(R.id.tvSubscriptionPlan);
        tvAdditionalNotes = findViewById(R.id.tvAdditionalNotes);
        tvOrderDate = findViewById(R.id.tvOrderDate);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        etAdminNotes = findViewById(R.id.etAdminNotes);
        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadOrderDetails() {
        order = databaseHelper.getOrderById(orderId);
        if (order == null) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Populate UI with order details
        tvCustomerName.setText(order.getCustomerName());
        tvCustomerMobile.setText(order.getCustomerMobile());
        tvCustomerAddress.setText(order.getCustomerAddress());
        tvSubscriptionPlan.setText(order.getSubscriptionPlan());
        tvAdditionalNotes.setText(order.getAdditionalNotes());
        tvOrderDate.setText(order.getOrderDate().toString());
        tvOrderStatus.setText(order.getStatus().toUpperCase());
        
        // Pre-fill admin notes if any
        etAdminNotes.setText(order.getAdminNotes());
        
        // Disable approve/reject buttons if order is already processed
        boolean isProcessed = !order.getStatus().equals("pending");
        btnApprove.setEnabled(!isProcessed);
        btnReject.setEnabled(!isProcessed);
    }

    private void setupClickListeners() {
        btnApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                approveOrder();
            }
        });

        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rejectOrder();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void approveOrder() {
        String adminNotes = etAdminNotes.getText().toString().trim();
        
        // Calculate commission based on subscription plan
        double commission = calculateCommission(order.getSubscriptionPlan());
        
        // Update order status to approved
        boolean success = databaseHelper.updateOrderStatus(orderId, "approved", adminNotes);
        
        if (success) {
            // Update commission for the order
            databaseHelper.updateOrderCommission(orderId, commission);
            
            // Record commission in the commissions table
            int currentAdminId = AuthUtils.getCurrentUser().getId();
            String description = "Commission for order #" + orderId + " - " + order.getSubscriptionPlan();
            databaseHelper.addCommissionForOrder(orderId, currentAdminId, order.getUserId(), commission, description);
            
            Toast.makeText(this, "Order approved successfully!", Toast.LENGTH_SHORT).show();
            
            // Update button states
            btnApprove.setEnabled(false);
            btnReject.setEnabled(false);
            
            // Update status display
            tvOrderStatus.setText("APPROVED");
        } else {
            Toast.makeText(this, "Failed to approve order!", Toast.LENGTH_SHORT).show();
        }
    }

    private void rejectOrder() {
        String adminNotes = etAdminNotes.getText().toString().trim();
        
        // Update order status to rejected
        boolean success = databaseHelper.updateOrderStatus(orderId, "rejected", adminNotes);
        
        if (success) {
            // For rejected orders, we don't award commission, but we still record it as 0 in the commissions table
            int currentAdminId = AuthUtils.getCurrentUser().getId();
            String description = "Order rejected - no commission awarded for order #" + orderId + " - " + order.getSubscriptionPlan();
            databaseHelper.addCommissionForOrder(orderId, currentAdminId, order.getUserId(), 0.0, description);
            
            Toast.makeText(this, "Order rejected successfully!", Toast.LENGTH_SHORT).show();
            
            // Update button states
            btnApprove.setEnabled(false);
            btnReject.setEnabled(false);
            
            // Update status display
            tvOrderStatus.setText("REJECTED");
        } else {
            Toast.makeText(this, "Failed to reject order!", Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateCommission(String planName) {
        // Get all plans and find the one that matches the order plan
        for (SubscriptionPlan plan : databaseHelper.getAllPlans()) {
            if (plan.getPlanName().equals(planName)) {
                return plan.getCommissionRate();
            }
        }
        return 0.0; // Default commission if plan not found
    }
}