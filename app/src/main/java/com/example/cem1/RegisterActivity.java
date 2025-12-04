package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;



public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail; // etRegisterEmail
    private EditText etPassword; // etRegisterPassword
    private EditText etConfirmPassword; // etConfirmRegisterPassword
    private CheckBox cbAgree;
    private EditText etFirstName; // etRegisterFirstName (Tên trường mới)
    private EditText etLastName;  // etRegisterLastName (Tên trường mới
    private Button btnRegister; // btnRegister
    private TextView tvSignIn; // tvSignIn
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Map Layout IDs
        etEmail = findViewById(R.id.etRegisterEmail);
        etPassword = findViewById(R.id.etRegisterPassword);
        etConfirmPassword = findViewById(R.id.etConfirmRegisterPassword);
        etFirstName = findViewById(R.id.etFirstName); // <-- Cần thêm trong layout
        etLastName = findViewById(R.id.etLastName);
        cbAgree = findViewById(R.id.cbAgree);
        btnRegister = findViewById(R.id.btnRegister);
        tvSignIn = findViewById(R.id.tvSignIn);

        databaseHelper = new DatabaseHelper(this);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        tvSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to Login screen
                finish();
            }
        });
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim(); // <-- Lấy giá trị
        String lastName = etLastName.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Password and Confirm Password do not match.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!cbAgree.isChecked()) {
            Toast.makeText(this, "You must agree to the Terms of Services and Privacy Policy.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Attempt to add user to database (using email as username)
        boolean isRegistered = databaseHelper.addUser(email, password, firstName, lastName);
        if (isRegistered) {
            Toast.makeText(this, "Registration Successful! Please log in.", Toast.LENGTH_LONG).show();
            // Go back to Login screen
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Fails if email already exists
            Toast.makeText(this, "Registration Failed. Email might already be registered.", Toast.LENGTH_LONG).show();
        }
    }
}