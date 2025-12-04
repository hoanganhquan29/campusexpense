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
import com.example.cem1.PasswordHasher;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail; // etLoginEmail
    private EditText etPassword; // etLoginPassword
    private Button btnLogin; // btnSignIn
    private TextView tvSignUp; // tvSignUp
    private DatabaseHelper databaseHelper;
    // Thêm khai báo này
    private ExecutorService executorService;
    private Handler mainHandler;


    public static final String PREF_NAME = "UserSession";
    public static final String PREF_USER_ID = "LoggedInUserId";
    public static final String PREF_USER_ROLE = "UserRole";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
        SharedPreferences sharedPref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        long userId = sharedPref.getLong(PREF_USER_ID, -1);
        if (userId != -1) {
            String userRole = sharedPref.getString(PREF_USER_ROLE, "user");
            navigateBasedOnRole(userRole);
            return;
        }
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnSignIn);
        tvSignUp = findViewById(R.id.tvSignUp);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void loginUser() {
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(new Runnable() {
            @Override
            public void run() {
                // *** ADD DatabaseHelper initialization here (on the background thread) ***
                if (databaseHelper == null) {
                    databaseHelper = new DatabaseHelper(LoginActivity.this);
                }
                final Map<String, String> userData = databaseHelper.getUserDataForLogin(email);
                long userId = -1;
                boolean loginSuccess = false;
                String userRole = null;
                final int deletionStatus = databaseHelper.getUserDeletionStatus(email);

                // 1. CHECK FOR DELETED STATUS IMMEDIATELY
                if (deletionStatus == 1) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            // Notify immediately and stop the process
                            Toast.makeText(LoginActivity.this,
                                    "Your account has been deleted.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                    return; // Stop the background thread execution
                }

                // 2. PROCEED WITH LOGIN IF ACCOUNT IS ACTIVE (deletionStatus == 0) or NOT FOUND (-1)
                if (userData != null && deletionStatus == 0) {
                    try {
                        String hashedPassword = userData.get("password_hash");
                        if (hashedPassword != null && PasswordHasher.checkPassword(password, hashedPassword)) {
                            userId = Long.parseLong(userData.get("id"));

                            // Get user role
                            boolean isAdmin = databaseHelper.isUserAdmin(userId);
                            userRole = isAdmin ? "admin" : "user";

                            loginSuccess = true;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        loginSuccess = false;
                    }
                }

                final long finalUserId = userId;
                final boolean finalLoginSuccess = loginSuccess;
                final String finalUserRole = userRole;
                final int finalDeletionStatus = deletionStatus; // Pass status to UI thread

                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        // If deletionStatus was 1, the execution was stopped by 'return;' above.

                        if (finalLoginSuccess) {
                            // Login Successful (only happens if deletionStatus was 0)

                            // Save user ID and role
                            SharedPreferences sharedPref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putLong(PREF_USER_ID, finalUserId);
                            editor.putString(PREF_USER_ROLE, finalUserRole); // Save role
                            editor.apply();

                            String welcomeMessage = finalUserRole.equals("admin") ?
                                    "Welcome Admin!" : "Login Successful!";
                            Toast.makeText(LoginActivity.this, welcomeMessage, Toast.LENGTH_SHORT).show();

                            navigateBasedOnRole(finalUserRole);
                        } else {
                            // Login Failed (Invalid credentials or user not found/active)
                            // This case handles:
                            // - Password mismatch (userData != null, deletionStatus == 0)
                            // - User not found (userData == null, deletionStatus == -1)
                            if (finalDeletionStatus != 1) {
                                Toast.makeText(LoginActivity.this,
                                        "Login Failed. Invalid email or password.",
                                        Toast.LENGTH_LONG).show();
                            }
                            // Note: If deletionStatus was 1, the Toast would have been shown already.
                        }
                    }
                });
            }
        });
    }
    private void navigateBasedOnRole(String role) {
        Intent intent;
        if ("admin".equals(role)) {
            // Admin goes to Admin Dashboard or Management Screen
            intent = new Intent(LoginActivity.this, AdminManageUsersActivity.class);
        } else {
            // Regular user goes to normal Dashboard
            intent = new Intent(LoginActivity.this, DashboardActivity.class);
        }
        startActivity(intent);
        finish();
    }
    private void navigateToMainExpenseActivity() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }
}
