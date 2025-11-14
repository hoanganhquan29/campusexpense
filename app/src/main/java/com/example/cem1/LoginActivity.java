package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;



public class LoginActivity extends AppCompatActivity {

    private EditText etEmail; // etLoginEmail
    private EditText etPassword; // etLoginPassword
    private Button btnLogin; // btnSignIn
    private TextView tvSignUp; // tvSignUp
    private DatabaseHelper databaseHelper;

    // Key for SharedPreferences (unchanged)
    public static final String PREF_NAME = "UserSession";
    public static final String PREF_USER_ID = "LoggedInUserId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Check if user is already logged in (This logic remains the same)
        SharedPreferences sharedPref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        if (sharedPref.getLong(PREF_USER_ID, -1) != -1) {
            navigateToMainExpenseActivity();
            return;
        }

        // Map Layout IDs
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnSignIn);
        tvSignUp = findViewById(R.id.tvSignUp); // For navigating to Register

        databaseHelper = new DatabaseHelper(this);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to RegisterActivity
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim(); // Use email as username
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check credentials in database
        long userId = databaseHelper.checkUser(email, password);

        if (userId != -1) {
            // Login Successful. Save User ID to SharedPreferences
            SharedPreferences sharedPref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putLong(PREF_USER_ID, userId);
            editor.apply();

            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
            navigateToMainExpenseActivity();
        } else {
            Toast.makeText(this, "Login Failed. Invalid email or password.", Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToMainExpenseActivity() {
        // IMPORTANT: You must create ExpenseListActivity.java first!
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }
}
