package com.mobileapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.mobileapp.MainActivity;
import com.mobileapp.R;
import com.mobileapp.database.DatabaseHelper;
import com.mobileapp.model.User;
import com.mobileapp.utils.AuthUtils;

public class RegistrationActivity extends AppCompatActivity {
    private EditText etFullName, etEmail, etPhone, etPassword;
    private RadioGroup rgRole;
    private Button btnRegister;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        initializeViews();
        setupDatabase();
        setupRoleSpinner();
        setupClickListeners();
    }

    private void initializeViews() {
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        btnRegister = findViewById(R.id.btnRegister);
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupRoleSpinner() {
        // We'll use RadioGroup for role selection instead of Spinner for better UX
        RadioButton rbAdmin = findViewById(R.id.rbAdmin);
        RadioButton rbNormal = findViewById(R.id.rbNormal);
        
        // Set admin as default
        rbAdmin.setChecked(true);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        // Get selected role from RadioGroup
        int selectedRoleId = rgRole.getCheckedRadioButtonId();
        String role = "normal"; // default
        if (selectedRoleId == R.id.rbAdmin) {
            role = "admin";
        }

        // Validate inputs
        if (!validateInputs(fullName, email, phone, password)) {
            return;
        }

        // Check if user already exists
        if (databaseHelper.checkUserExists(email)) {
            Toast.makeText(this, "User with this email already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create new user
        User user = new User(fullName, email, phone, password, role);
        long result = databaseHelper.addUser(user);

        if (result != -1) {
            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
            
            // Automatically log in the user after registration
            AuthUtils.setCurrentUser(user);
            
            // Navigate to appropriate dashboard based on role
            if ("admin".equals(role)) {
                startActivity(new Intent(RegistrationActivity.this, AdminDashboardActivity.class));
            } else {
                startActivity(new Intent(RegistrationActivity.this, UserDashboardActivity.class));
            }
            finish();
        } else {
            Toast.makeText(this, "Registration failed!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String fullName, String email, String phone, String password) {
        if (!AuthUtils.isValidName(fullName)) {
            etFullName.setError("Please enter a valid name (at least 2 characters)");
            etFullName.requestFocus();
            return false;
        }

        if (!AuthUtils.isValidEmail(email)) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return false;
        }

        if (!AuthUtils.isValidPhone(phone)) {
            etPhone.setError("Please enter a valid phone number (at least 7 digits)");
            etPhone.requestFocus();
            return false;
        }

        if (!AuthUtils.isValidPassword(password)) {
            etPassword.setError("Password must be at least 6 characters long");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }
}