package com.example.cem1;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent; // Import for Intent
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button; // Import for Button
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import models.User;
import adapters.UserAdapter;

public class AdminManageUsersActivity extends BaseActivity implements UserAdapter.OnUserActionListener {

    private RecyclerView rvUsers;
    private UserAdapter userAdapter;
    private DatabaseHelper databaseHelper;
    private long currentAdminId;
    private Button btnToggleView;
    private boolean isViewingDeletedUsers = false; // Trạng thái ban đầu: Active Users
    private List<User> userList = new ArrayList<>();

    // NEW: Button for Logout
    private ImageButton btnLogoutAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_users);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manage Users");
        }

        databaseHelper = new DatabaseHelper(this);

        // Get current admin ID
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        currentAdminId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);

        // Verify admin access
        if (!databaseHelper.isUserAdmin(currentAdminId)) {
            Toast.makeText(this, "Access Denied: Admin privileges required", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Setup RecyclerView
        rvUsers = findViewById(R.id.rvUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        // NEW: Find and set up the Logout button
        btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);
        btnLogoutAdmin.setOnClickListener(v -> confirmLogout());
// NEW: Khởi tạo nút Toggle View
        btnToggleView = findViewById(R.id.btnToggleView);
        updateToggleButtonState(); // Cập nhật trạng thái ban đầu

        // NEW: Xử lý sự kiện khi nhấn nút Toggle View
        btnToggleView.setOnClickListener(v -> {
            isViewingDeletedUsers = !isViewingDeletedUsers; // Đảo ngược trạng thái
            loadUsers(); // Tải lại danh sách người dùng
            updateToggleButtonState(); // Cập nhật text/màu nút
        });

        loadUsers();
    }
    private void updateToggleButtonState() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isViewingDeletedUsers ? "Deleted Users" : "Manage Users");
        }
        if (isViewingDeletedUsers) {
            btnToggleView.setText("View Active Users");
            // Tùy chọn: Đặt màu nền khác
            btnToggleView.setBackgroundColor(getResources().getColor(R.color.accent));
        } else {
            btnToggleView.setText("View Deleted Users");
            btnToggleView.setBackgroundColor(getResources().getColor(android.R.color.holo_orange_dark));
        }
    }

    // NEW: Method to confirm and perform logout
    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // NEW: Method to handle the actual logout process
    private void performLogout() {
        // Clear SharedPreferences
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.remove(LoginActivity.PREF_USER_ID); // Assuming this is how the user ID is stored
        editor.apply();

        // Redirect to LoginActivity (assuming LoginActivity exists and is the entry point)
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear the activity stack
        startActivity(intent);
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        finish(); // Finish the current activity
    }


    private void loadUsers() {
        // 1. Lấy dữ liệu
        if (isViewingDeletedUsers) {
            userList = databaseHelper.getDeletedUsers(); // Lấy danh sách đã xóa
        } else {
            // Giả sử databaseHelper.getAllUsers() trả về người dùng đang hoạt động
            userList = databaseHelper.getAllUsers();
        }

        // 2. Khởi tạo/Cập nhật Adapter
        if (userAdapter == null) {
            userAdapter = new UserAdapter(this, userList, currentAdminId, this, isViewingDeletedUsers);
            rvUsers.setLayoutManager(new LinearLayoutManager(this));
            rvUsers.setAdapter(userAdapter);
        } else {
            userAdapter.setUserList(userList);
            userAdapter.setIsViewingDeletedUsers(isViewingDeletedUsers); // Cập nhật chế độ xem
            userAdapter.notifyDataSetChanged();
        }

        // 3. Xử lý trạng thái rỗng
        if (userList.isEmpty()) {
            rvUsers.setVisibility(View.GONE);
            findViewById(R.id.tvEmptyState).setVisibility(View.VISIBLE);
            // Cập nhật thông báo trạng thái rỗng
            ((TextView) findViewById(R.id.tvEmptyState)).setText(isViewingDeletedUsers ? "No deleted users found." : "No active users found.");
        } else {
            rvUsers.setVisibility(View.VISIBLE);
            findViewById(R.id.tvEmptyState).setVisibility(View.GONE);
        }
    }

    // ... (rest of the methods: onChangeRole, onDeleteUser, onViewDetails, onOptionsItemSelected, onResume)

    @Override
    public void onChangeRole(User user) {
        // Show dialog to change role
        String[] roles = {"user", "admin"};
        String currentRole = user.getRole();
        int checkedItem = currentRole.equals("admin") ? 1 : 0;

        new AlertDialog.Builder(this)
                .setTitle("Change Role for " + user.getFullName())
                .setSingleChoiceItems(roles, checkedItem, null)
                .setPositiveButton("Update", (dialog, which) -> {
                    int selectedPosition = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
                    String newRole = roles[selectedPosition];

                    if (!newRole.equals(currentRole)) {
                        boolean success = databaseHelper.updateUserRole(user.getId(), newRole);
                        if (success) {
                            Toast.makeText(this, "Role updated successfully", Toast.LENGTH_SHORT).show();
                            loadUsers(); // Refresh list
                        } else {
                            Toast.makeText(this, "Failed to update role", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDeleteUser(User user) {
        if (user.getId() == currentAdminId) {
            Toast.makeText(this, "Không thể xóa tài khoản Admin hiện tại.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa tài khoản của người dùng " + user.getUsername() + "? Họ sẽ không thể đăng nhập lại.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    // Thực hiện xóa mềm
                    boolean isDeleted = databaseHelper.deleteUserAccount(user.getId());

                    if (isDeleted) {
                        // 1. Cập nhật danh sách người dùng trên giao diện
                        loadUsers();

                        // 2. Thông báo thành công
                        Toast.makeText(this, "Đã xóa tài khoản " + user.getUsername() + " thành công.", Toast.LENGTH_LONG).show();

                        // 🚨 QUAN TRỌNG: Thông báo cho Admin biết user sẽ bị đăng xuất.
                        // Đối với ứng dụng Android độc lập (không có server),
                        // người dùng này sẽ *bị chặn đăng nhập lại* ngay lập tức nhờ logic đã sửa trong DatabaseHelper.
                        // Nếu người dùng đang online, họ sẽ nhận được lỗi khi gọi các API cần xác thực (nếu có)
                        // hoặc sẽ bị buộc đăng xuất khi khởi động lại ứng dụng.

                    } else {
                        Toast.makeText(this, "Lỗi khi xóa tài khoản " + user.getUsername() + ". Vui lòng thử lại.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onViewDetails(User user) {
        // Get user statistics
        Map<String, Integer> stats = databaseHelper.getUserStatistics(user.getId());

        // Safely retrieve counts, handling null if key is missing (Pre-API 24 compatibility)
        Integer expenseCount = stats.get("expenseCount");
        int expense = (expenseCount != null) ? expenseCount : 0;

        Integer budgetCount = stats.get("budgetCount");
        int budget = (budgetCount != null) ? budgetCount : 0;

        Integer recurringCount = stats.get("recurringCount");
        int recurring = (recurringCount != null) ? recurringCount : 0;

        String message = "User Details:\n\n" +
                "ID: " + user.getId() + "\n" +
                "Username: " + user.getUsername() + "\n" +
                "Name: " + user.getFullName() + "\n" +
                "Role: " + user.getRole().toUpperCase() + "\n\n"
               /* "Statistics:\n" +
                "• Expenses: " + expense + "\n" +
                "• Budgets: " + budget + "\n" +
                "• Recurring: " + recurring*/;

        new AlertDialog.Builder(this)
                .setTitle("User Information")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers(); // Refresh when returning to activity
    }
    @Override
    public void restoreUserAccount(User user) {
        // 1. Show a confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Confirm Restore")
                .setMessage("Are you sure you want to restore the account for " + user.getFullName() + "? This user will be able to log in again.")
                .setPositiveButton("Restore", (dialog, which) -> {
                    // 2. Call the restore method in the background thread
                    executorService.execute(() -> {
                        boolean success = databaseHelper.restoreUserAccount(user.getId()); // Call DatabaseHelper method

                        // 3. Update UI on the main thread
                        mainHandler.post(() -> {
                            if (success) {
                                Toast.makeText(AdminManageUsersActivity.this, "User " + user.getFullName() + " has been restored.", Toast.LENGTH_SHORT).show();
                                loadUsers(); // Refresh the list to remove the user from the deleted list
                            } else {
                                Toast.makeText(AdminManageUsersActivity.this, "Failed to restore user " + user.getFullName() + ".", Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}