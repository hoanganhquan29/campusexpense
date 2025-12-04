

package com.example.cem1;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.cem1.PasswordHasher;
import androidx.annotation.NonNull;

import models.User; // Cần tạo class User (xem bước 3)

public class UserProfileActivity extends BaseActivity {

    private EditText etUsername, etFirstName, etLastName, etPassword;
    private Button btnCancel;
    private Button btnSaveProfile;
    private User currentUser;
    private EditText etOldPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sử dụng layout sẽ được tạo ở Bước 2
        setContentView(R.layout.activity_user_profile);

        // Initialize views
        etUsername = findViewById(R.id.etUsername);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPassword = findViewById(R.id.etPassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        etOldPassword = findViewById(R.id.etOldPassword);
        btnCancel = findViewById(R.id.btnCancel);
        // Load user data on creation
        loadUserData();

        btnSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileChanges();
            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() { // THÊM LISTENER CHO NÚT CANCEL
            @Override
            public void onClick(View v) {
                finish(); // Đóng Activity hiện tại và trở về màn hình trước
            }
        });
    }

    private void loadUserData() {
        if (loggedInUserId == -1) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Run database operation on background thread
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                currentUser = databaseHelper.getUserById(loggedInUserId);

                // Update UI on the main thread
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (currentUser != null) {
                            displayUserData(currentUser);
                        } else {
                            Toast.makeText(UserProfileActivity.this, "Failed to load user data.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }

    private void displayUserData(User user) {
        etUsername.setText(user.getUsername());
        etFirstName.setText(user.getFirstName());
        etLastName.setText(user.getLastName());
        etPassword.setText("");
    }

    private void saveProfileChanges() {
        final String newFirstName = etFirstName.getText().toString().trim();
        final String newLastName = etLastName.getText().toString().trim();
        final String newPassword = etPassword.getText().toString();
        final String oldPassword = etOldPassword.getText().toString();
        if (currentUser == null) {
            Toast.makeText(this, "User data not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (oldPassword.isEmpty()) {
            mainHandler.post(() -> Toast.makeText(this, "Please enter your old password to save changes.", Toast.LENGTH_LONG).show());
            return;
        }
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                String hashedPasswordFromDb = databaseHelper.getUserHashedPassword(currentUser.getId());
                boolean isPasswordCorrect = false;

                if (hashedPasswordFromDb == null) {
                    Log.e(TAG, "Lỗi: Không tìm thấy mật khẩu băm cho User ID: " + currentUser.getId());
                    // Về mặt bảo mật, tốt nhất là hiển thị lỗi chung (như mật khẩu không đúng)
                } else {
                    // SỬ DỤNG PasswordHasher.checkPassword CỦA BẠN
                    isPasswordCorrect = PasswordHasher.checkPassword(oldPassword, hashedPasswordFromDb);
                }

                if (!isPasswordCorrect) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(UserProfileActivity.this, "Mật khẩu cũ không đúng.", Toast.LENGTH_LONG).show();
                            etOldPassword.setText(""); // Xóa trường mật khẩu cũ
                        }
                    });
                    return; // Dừng nếu mật khẩu cũ sai
                }

                // 3. Mật khẩu cũ đúng, tiến hành lưu thay đổi
                String finalPasswordToSave = null;
                if (!newPassword.isEmpty()) {
                    // BĂM MẬT KHẨU MỚI TRƯỚC KHI LƯU
                    try {
                        finalPasswordToSave = PasswordHasher.hashPassword(newPassword); // SỬ DỤNG PasswordHasher.hashPassword
                    } catch (Exception e) {
                        Log.e(TAG, "Lỗi băm mật khẩu mới: " + e.getMessage());
                        mainHandler.post(() -> Toast.makeText(UserProfileActivity.this, "Lỗi xử lý mật khẩu mới. Vui lòng thử lại.", Toast.LENGTH_SHORT).show());
                        return;
                    }
                }

                // Cập nhật các trường khác trong đối tượng User
                currentUser.setFirstName(newFirstName);
                currentUser.setLastName(newLastName);
                if (finalPasswordToSave != null) {
                    currentUser.setPassword(finalPasswordToSave);
                }

                final boolean success = databaseHelper.updateUser(currentUser);

                // Update UI on the main thread
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (success) {
                            Toast.makeText(UserProfileActivity.this, "Cập nhật hồ sơ thành công!", Toast.LENGTH_SHORT).show();

                            // CHUYỂN HƯỚNG VỀ DASHBOARD (nhảy ra dashboard)
                            Intent intent = new Intent(UserProfileActivity.this, DashboardActivity.class); // <-- THAY THẾ BẰNG ACTIVITY DASHBOARD CỦA BẠN (ví dụ: MainActivity.class hoặc DashboardActivity.class)
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish(); // Kết thúc màn hình Profile
                        } else {
                            Toast.makeText(UserProfileActivity.this, "Lỗi cập nhật hồ sơ. Vui lòng kiểm tra log.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }
}