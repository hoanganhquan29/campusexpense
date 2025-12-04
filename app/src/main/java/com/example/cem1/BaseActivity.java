package com.example.cem1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log; // Import cần thiết cho Log
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import models.User;
import com.google.android.material.bottomnavigation.BottomNavigationView;
/**
 * BaseActivity chứa logic chung cho tất cả các Activity (như Toolbar, User ID, Profile Menu, và logic hiển thị tên người dùng).
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected BottomNavigationView bottomNavigationView;
    protected DatabaseHelper databaseHelper;
    protected long loggedInUserId = -1;
    private TextView tvHelloUser;
    private ImageView ivProfileIcon;
    public static final String TAG = "BaseActivity";

    // Use a background thread for database operations
    protected ExecutorService executorService = Executors.newSingleThreadExecutor();
    protected Handler mainHandler = new Handler(Looper.getMainLooper());

    // Hằng số cho SharedPreferences (ĐÃ ĐỒNG BỘ VỚI LoginActivity)
    private static final String PREF_NAME = "UserSession"; // <-- ĐÃ SỬA: Đồng bộ với LoginActivity
    private static final String PREF_USER_ID = "LoggedInUserId"; // <-- ĐÃ SỬA: Đồng bộ với LoginActivity
    private static final int MENU_PROFILE = 1;
    private static final int MENU_LOGOUT = 2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Khởi tạo DatabaseHelper và tải ID người dùng ngay khi Activity được tạo
        databaseHelper = new DatabaseHelper(this);
        loadUserId();
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Kiểm tra trạng thái tài khoản mỗi khi Activity được resume
        checkUserAccountStatus();
        //updateBottomNavigationSelection();
    }
    /*protected void updateBottomNavigationSelection() {
        // Method này sẽ được override trong các Activity con
    }*/
    /**
     * Kiểm tra xem tài khoản người dùng có bị xóa không.
     * Nếu bị xóa, tự động đăng xuất và chuyển về màn hình login.
     */
    private void checkUserAccountStatus() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        long userId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);

        // Nếu không có userId trong SharedPreferences, bỏ qua kiểm tra
        if (userId == -1) {
            return;
        }

        // Kiểm tra xem user có tồn tại và chưa bị xóa không
        User user = databaseHelper.getUserById(userId);

        if (user == null) {
            // User đã bị xóa (is_deleted = 1) hoặc không tồn tại
            Log.w(TAG, "User account with ID " + userId + " has been deleted");
            forceLogout("Your account has been deleted by an administrator");
        }
    }

    /**
     * Buộc người dùng đăng xuất và chuyển về màn hình login.
     * @param message Thông báo hiển thị cho người dùng
     */
    protected void forceLogout(String message) {
        // Xóa tất cả dữ liệu trong SharedPreferences
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.clear();
        editor.apply();

        Log.i(TAG, "User forced to logout: " + message);

        // Chuyển về LoginActivity và xóa toàn bộ activity stack
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // Thêm message vào Intent để LoginActivity có thể hiển thị
        intent.putExtra("LOGOUT_MESSAGE", message);

        startActivity(intent);

        // Hiển thị thông báo
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        // Kết thúc Activity hiện tại
        finish();
    }
    // --- LOGIC TOOLBAR & HIỂN THỊ TÊN NGƯỜI DÙNG ---

    /**
     * Finds and initializes toolbar views and starts loading user data.
     * PHẢI được gọi bởi các Activity con SAU khi gọi setContentView().
     */
    protected void setupToolbar() {
        Log.d(TAG, "Setting up toolbar...");

        // 1. Tìm các View bằng ID
        tvHelloUser = findViewById(R.id.tvHelloUser);
        ivProfileIcon = findViewById(R.id.ivProfileIcon);

        // Kiểm tra xem View có được tìm thấy không
        if (tvHelloUser == null) {
            Log.e(TAG, "tvHelloUser is NULL. Check if toolbar_custom.xml is included correctly in your layout.");
        }

        // 2. Thiết lập Listener cho Profile Icon
        if (ivProfileIcon != null) {
            ivProfileIcon.setOnClickListener(this::showProfileMenu);
        }

        // 3. Tải tên người dùng
        loadUsernameAsync();
    }

    /**
     * Loads the logged-in user ID from SharedPreferences.
     */
    private void loadUserId() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // Lấy ID người dùng từ SharedPreferences đã được lưu trong LoginActivity
        loggedInUserId = sharedPreferences.getLong(PREF_USER_ID, -1);
    }

    /**
     * Fetches the username from the database asynchronously and updates the toolbar.
     */
    protected void loadUsernameAsync() {
        // Log ID người dùng hiện tại (lần này sẽ không còn là -1 nếu đăng nhập thành công)
        Log.d(TAG, "Loading username for user ID: " + loggedInUserId);

        if (loggedInUserId > 0) {
            executorService.execute(() -> {
                // SỬA LỖI: Dùng getUsername() thay vì getUsernameById()
                String username = databaseHelper.getUserFullName(loggedInUserId);

                Log.d(TAG, "Database returned username: " + (username != null ? username : "null"));

                // Chuyển sang main thread để cập nhật UI
                mainHandler.post(() -> {
                    updateToolbarUsername(username);
                });
            });
        } else {
            Log.d(TAG, "User not logged in (ID <= 0). Hiding tvHelloUser.");
            updateToolbarUsername(null);
        }
    }

    /**
     * Updates the "Hello, [Username]" text in the toolbar.
     */
    protected void updateToolbarUsername(String username) {
        if (tvHelloUser == null) {
            // Log lỗi đã được xử lý trong setupToolbar()
            return;
        }

        if (username != null && !username.trim().isEmpty()) {
            // Hiển thị tên người dùng
            tvHelloUser.setText("Hello, " + username);
            tvHelloUser.setVisibility(View.VISIBLE);
            Log.d(TAG, "Toolbar updated to: Hello, " + username);
        } else {
            // Ẩn TextView nếu không có tên người dùng
            tvHelloUser.setVisibility(View.GONE);
        }
    }


    // --- LOGIC QUẢN LÝ SESSION ---

    /**
     * Displays the profile menu when the profile icon is clicked.
     */
    protected void showProfileMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        // Thêm các mục menu
        popup.getMenu().add(0, MENU_PROFILE, 0, "User Profile");
        popup.getMenu().add(0, MENU_LOGOUT, 1, "Logout");

        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == MENU_PROFILE) {
                    // Navigate to User Profile Activity (Thay thế bằng Activity của bạn)
                    Toast.makeText(BaseActivity.this, "Opening User Profile...", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(BaseActivity.this, UserProfileActivity.class));
                    return true;
                } else if (id == MENU_LOGOUT) {
                    performLogout();
                    return true;
                }
                return false;
            }
        });

        popup.show();
    }

    /**
     * Clears user session and redirects to the login screen.
     */
    private void performLogout() {
        // 1. Clear SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(PREF_USER_ID);
        editor.apply();

        // 2. Redirect to Login Screen (ĐÃ KÍCH HOẠT)
        Toast.makeText(this, "Logged out successfully.", Toast.LENGTH_SHORT).show();

        // --- BỎ COMMENT ĐOẠN NÀY ---
        Intent intent = new Intent(this, LoginActivity.class);
        // FLAG_ACTIVITY_CLEAR_TASK đảm bảo người dùng không thể nhấn nút back để quay lại màn hình chính
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Kết thúc BaseActivity hiện tại
        // ---------------------------
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Tắt ExecutorService khi Activity bị hủy
        if (!executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }


    protected void setupBottomNavigation(int currentMenuItemId) {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        if (bottomNavigationView == null) {
            return; // Layout này không có bottom navigation
        }    // ⭐ BƯỚC 1: TẮT TẠM THỜI LISTENER
        // Điều này ngăn listener cũ (nếu có) chạy lung tung trong khi chúng ta thiết lập.
        bottomNavigationView.setOnItemSelectedListener(null);

        // ⭐ BƯỚC 2: CHỦ ĐỘNG LÀM SÁNG NÚT HIỆN TẠI
        // Đây là lệnh trực tiếp và quan trọng nhất, đảm bảo Activity hiện tại luôn sáng đúng nút của nó.
        bottomNavigationView.setSelectedItemId(currentMenuItemId);

        // ⭐ BƯỚC 3: THIẾT LẬP LẠI LISTENER MỚI
        // Listener này chỉ có một nhiệm vụ: khởi chạy Activity mới khi một nút KHÁC được bấm.
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // Nếu người dùng bấm vào nút của trang hiện tại, KHÔNG làm gì cả.
            // Trả về false để ngăn item được re-select một cách không cần thiết.
            if (itemId == currentMenuItemId) {
                return false;
            }

            // Tạo Intent để chuyển trang
            Intent intent = null;
            if (itemId == R.id.nav_dashboard) {
                intent = new Intent(this, DashboardActivity.class);
            } else if (itemId == R.id.nav_expense) {
                intent = new Intent(this, ExpenseListActivity.class);
            } else if (itemId == R.id.nav_budget) {
                intent = new Intent(this, CategoryManagementActivity.class);
            } else if (itemId == R.id.nav_recurring) {
                // Giả sử bạn có Activity này, nếu không hãy xóa dòng này
                intent = new Intent(this, RecurringExpenseActivity.class);
            } else if (itemId == R.id.nav_report) {
                intent = new Intent(this, ReportsActivity.class);
            } else if (itemId == R.id.nav_notifications) {
                intent = new Intent(this, NotificationsActivity.class);
            }

            if (intent != null) {
                // Các flag này rất quan trọng để quản lý "lịch sử" trang,
                // đảm bảo người dùng không bị kẹt trong một vòng lặp khi nhấn nút back.
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);

                // Không cần làm gì thêm. Hệ thống sẽ tự xử lý.
                // Chúng ta KHÔNG return true ở đây để tránh kích hoạt lại việc re-select.
                // Việc chuyển Activity đã là hành động cuối cùng.
            }

            // Luôn trả về false để ngăn các hành vi re-selection không mong muốn từ chính listener.
            // Việc làm sáng nút sẽ do Activity mới tự quyết định trong onCreate của nó.
            return false;
        });
    }

}