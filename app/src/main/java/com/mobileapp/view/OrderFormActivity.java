package com.mobileapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.mobileapp.R;
import com.mobileapp.database.DatabaseHelper;
import com.mobileapp.model.Order;
import com.mobileapp.model.SubscriptionPlan;
import com.mobileapp.utils.AuthUtils;
import java.util.ArrayList;
import java.util.List;

public class OrderFormActivity extends AppCompatActivity {
    private EditText etCustomerName, etCustomerMobile, etCustomerAddress, etAdditionalNotes;
    private Spinner spinnerPlan;
    private Button btnSubmitOrder;
    private DatabaseHelper databaseHelper;
    private List<SubscriptionPlan> plans;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_form);

        if (!AuthUtils.isNormalUser()) {
            Toast.makeText(this, "Access denied. Normal user privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupDatabase();
        loadPlans();
        setupPlanSpinner();
        setupClickListeners();
    }

    private void initializeViews() {
        etCustomerName = findViewById(R.id.etCustomerName);
        etCustomerMobile = findViewById(R.id.etCustomerMobile);
        etCustomerAddress = findViewById(R.id.etCustomerAddress);
        etAdditionalNotes = findViewById(R.id.etAdditionalNotes);
        spinnerPlan = findViewById(R.id.spinnerPlan);
        btnSubmitOrder = findViewById(R.id.btnSubmitOrder);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadPlans() {
        plans = databaseHelper.getAllPlans();
    }

    private void setupPlanSpinner() {
        List<String> planNames = new ArrayList<>();
        for (SubscriptionPlan plan : plans) {
            planNames.add(plan.getPlanName() + " (" + plan.getPrice() + " OMR)");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, planNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPlan.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnSubmitOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitOrder();
            }
        });
    }

    private void submitOrder() {
        String customerName = etCustomerName.getText().toString().trim();
        String customerMobile = etCustomerMobile.getText().toString().trim();
        String customerAddress = etCustomerAddress.getText().toString().trim();
        String additionalNotes = etAdditionalNotes.getText().toString().trim();
        String selectedPlan = spinnerPlan.getSelectedItem().toString();
        
        // Extract plan name from the selected item (remove price part)
        String planName = selectedPlan.split(" \\(")[0];

        // Validate inputs
        if (customerName.isEmpty()) {
            etCustomerName.setError("Customer name is required");
            etCustomerName.requestFocus();
            return;
        }

        if (customerMobile.isEmpty()) {
            etCustomerMobile.setError("Customer mobile is required");
            etCustomerMobile.requestFocus();
            return;
        }

        if (customerAddress.isEmpty()) {
            etCustomerAddress.setError("Customer address is required");
            etCustomerAddress.requestFocus();
            return;
        }

        // Create order
        Order order = new Order(
            AuthUtils.getCurrentUser().getId(),
            customerName,
            customerMobile,
            customerAddress,
            planName,
            additionalNotes
        );

        // Add order to database
        long result = databaseHelper.addOrder(order);

        if (result != -1) {
            Toast.makeText(this, "Order submitted successfully!", Toast.LENGTH_SHORT).show();
            // Clear the form
            clearForm();
        } else {
            Toast.makeText(this, "Failed to submit order!", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        etCustomerName.setText("");
        etCustomerMobile.setText("");
        etCustomerAddress.setText("");
        etAdditionalNotes.setText("");
        spinnerPlan.setSelection(0);
    }
}