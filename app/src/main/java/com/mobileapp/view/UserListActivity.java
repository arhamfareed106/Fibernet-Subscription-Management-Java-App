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
import com.mobileapp.model.User;
import com.mobileapp.utils.AuthUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UserListActivity extends AppCompatActivity {
    private ListView lvUsers;
    private TextView tvNoUsers;
    private DatabaseHelper databaseHelper;
    private List<User> users;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        if (!AuthUtils.isAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupDatabase();
        loadUsers();
        displayUsers();
    }

    private void initializeViews() {
        lvUsers = findViewById(R.id.lvUsers);
        tvNoUsers = findViewById(R.id.tvNoUsers);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadUsers() {
        users = databaseHelper.getAllUsers();
    }

    private void displayUsers() {
        if (users.isEmpty()) {
            tvNoUsers.setVisibility(View.VISIBLE);
            lvUsers.setVisibility(View.GONE);
            return;
        }

        tvNoUsers.setVisibility(View.GONE);
        lvUsers.setVisibility(View.VISIBLE);

        // Prepare data for SimpleAdapter
        List<HashMap<String, String>> userData = new ArrayList<>();

        for (User user : users) {
            HashMap<String, String> map = new HashMap<>();
            map.put("fullName", user.getFullName());
            map.put("email", user.getEmail());
            map.put("phone", user.getPhoneNumber());
            map.put("role", user.getRole().toUpperCase());
            map.put("status", user.isActive() ? "Active" : "Inactive");
            
            userData.add(map);
        }

        // Define the layout for each list item
        String[] from = new String[]{"fullName", "email", "phone", "role", "status"};
        int[] to = new int[]{R.id.tvFullName, R.id.tvEmail, R.id.tvPhone, R.id.tvRole, R.id.tvStatus};

        SimpleAdapter adapter = new SimpleAdapter(this, userData, R.layout.user_list_item, from, to);
        lvUsers.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the user list when returning to this activity
        loadUsers();
        displayUsers();
    }
}