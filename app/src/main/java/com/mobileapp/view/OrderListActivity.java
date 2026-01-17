package com.mobileapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.mobileapp.R;
import com.mobileapp.database.DatabaseHelper;
import com.mobileapp.model.Order;
import com.mobileapp.model.User;
import com.mobileapp.utils.AuthUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class OrderListActivity extends AppCompatActivity {
    private ListView lvOrders;
    private TextView tvNoOrders;
    private DatabaseHelper databaseHelper;
    private List<Order> orders;
    private boolean isAdminView = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_list);

        // Check if this is an admin viewing all orders or a user viewing their own orders
        isAdminView = AuthUtils.isAdmin();

        initializeViews();
        setupDatabase();
        loadOrders();
        displayOrders();
    }

    private void initializeViews() {
        lvOrders = findViewById(R.id.lvOrders);
        tvNoOrders = findViewById(R.id.tvNoOrders);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadOrders() {
        if (isAdminView) {
            // Admin can see all orders
            orders = databaseHelper.getAllOrders();
        } else {
            // Normal user can see only their own orders
            orders = databaseHelper.getOrdersByUserId(AuthUtils.getCurrentUser().getId());
        }
    }

    private void displayOrders() {
        if (orders.isEmpty()) {
            tvNoOrders.setVisibility(View.VISIBLE);
            lvOrders.setVisibility(View.GONE);
            return;
        }

        tvNoOrders.setVisibility(View.GONE);
        lvOrders.setVisibility(View.VISIBLE);

        // Prepare data for SimpleAdapter
        List<HashMap<String, String>> orderData = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        for (Order order : orders) {
            HashMap<String, String> map = new HashMap<>();
            map.put("customerName", order.getCustomerName());
            map.put("customerMobile", order.getCustomerMobile());
            map.put("subscriptionPlan", order.getSubscriptionPlan());
            map.put("status", order.getStatus().toUpperCase());
            map.put("date", dateFormat.format(order.getOrderDate()));
            
            // If admin view, also show user name
            if (isAdminView) {
                // Get the user name from database using the user ID
                User orderUser = databaseHelper.getUserById(order.getUserId());
                String userName = orderUser != null ? orderUser.getFullName() : "User " + order.getUserId();
                map.put("userName", userName);
            }
            
            orderData.add(map);
        }

        // Define the layout for each list item
        int layout = isAdminView ? R.layout.order_list_item_admin : R.layout.order_list_item_user;
        String[] from = isAdminView ? 
            new String[]{"customerName", "customerMobile", "subscriptionPlan", "status", "date", "userName"} :
            new String[]{"customerName", "customerMobile", "subscriptionPlan", "status", "date"};
        int[] to = isAdminView ? 
            new int[]{R.id.tvCustomerName, R.id.tvCustomerMobile, R.id.tvPlan, R.id.tvStatus, R.id.tvDate, R.id.tvUserName} :
            new int[]{R.id.tvCustomerName, R.id.tvCustomerMobile, R.id.tvPlan, R.id.tvStatus, R.id.tvDate};

        SimpleAdapter adapter = new SimpleAdapter(this, orderData, layout, from, to);
        lvOrders.setAdapter(adapter);
        
        // Set click listener for admin to manage orders
        if (isAdminView) {
            lvOrders.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    Order selectedOrder = orders.get(position);
                    android.content.Intent intent = new android.content.Intent(OrderListActivity.this, OrderManagementActivity.class);
                    intent.putExtra("ORDER_ID", selectedOrder.getId());
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the order list when returning to this activity
        loadOrders();
        displayOrders();
    }
}