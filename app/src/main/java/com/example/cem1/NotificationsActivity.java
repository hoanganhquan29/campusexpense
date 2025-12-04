// File: NotificationsActivity.java
package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import adapters.NotificationAdapter;
import java.util.ArrayList;
import java.util.List;
import models.Notification;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.content.Intent; // Thêm import cho Intent
import android.widget.ImageButton;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NotificationsActivity extends BaseActivity {

    private DatabaseHelper dbHelper;
    private NotificationAdapter adapter;
    private RecyclerView recyclerView;
    private TabLayout tabLayout;
    private long currentUserId ; // ⭐ THAY THẾ bằng ID của người dùng hiện tại
    private BottomNavigationView bottomNavigationView;
    private ImageButton btnClearAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
// Lấy SharedPreferences, sử dụng hằng số từ LoginActivity
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        // Lấy ID người dùng. Dùng -1 làm giá trị mặc định nếu không tìm thấy.
        currentUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);

        if (currentUserId == -1) {
            // Xử lý lỗi: Không có ID người dùng, nghĩa là chưa đăng nhập.
            Toast.makeText(this, "Lỗi: Không tìm thấy ID người dùng. Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
            // Tùy chọn: Chuyển hướng người dùng về màn hình đăng nhập
            // startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        setupToolbar();
        btnClearAll = findViewById(R.id.btnClearAllNotifications);
        btnClearAll.setOnClickListener(v -> {
            clearAllNotifications(); // Gọi lại phương thức xóa bạn đã có sẵn
        });
        tabLayout = findViewById(R.id.tab_layout);
        recyclerView = findViewById(R.id.notifications_recycler_view);

        // Thiết lập RecyclerView
        adapter = new NotificationAdapter(this, new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        setupTabs();
        setupTabListener();

        // Tải dữ liệu ban đầu (Tab "All")
        loadNotifications(null);
        setupBottomNavigation();
    }
    private void setupBottomNavigation() {
        setupBottomNavigation(R.id.nav_notifications);
    }

    private void clearAllNotifications() {
        // Gọi phương thức xóa mới từ DatabaseHelper
        int deletedCount = dbHelper.deleteAllNotifications(currentUserId);

        // Hiển thị thông báo phản hồi
        Toast.makeText(this, "Cleared " + deletedCount + " notifications.", Toast.LENGTH_SHORT).show();

        // Tải lại dữ liệu (chọn tab "All" để hiển thị danh sách trống)
        loadNotifications(null);
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("All"));
        tabLayout.addTab(tabLayout.newTab().setText("Budget"));
        tabLayout.addTab(tabLayout.newTab().setText("Recurring"));
    }

    private void setupTabListener() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String filterType = null;
                String tabText = tab.getText().toString();

                if ("Budget".equalsIgnoreCase(tabText)) {
                    filterType = Notification.TYPE_BUDGET;
                } else if ("Recurring".equalsIgnoreCase(tabText)) {
                    filterType = Notification.TYPE_RECURRING;
                }
                // Nếu là "All", filterType vẫn là null

                loadNotifications(filterType);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Không làm gì khi tab bị hủy chọn
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Tải lại dữ liệu nếu cần, nhưng thường không cần thiết
            }
        });
    }

    /**
     * Tải danh sách thông báo từ DatabaseHelper và cập nhật RecyclerView.
     * @param filterType Có thể là null (cho All), Notification.TYPE_BUDGET, hoặc Notification.TYPE_RECURRING.
     */
    private void loadNotifications(String filterType) {
        // Tải dữ liệu từ DB
        List<Notification> notifications;
        if (filterType == null) {
            // Lấy tất cả thông báo
            notifications = dbHelper.getAllNotifications(currentUserId);
        } else {
            // Lấy thông báo theo loại
            notifications = dbHelper.getNotificationsByUserId(currentUserId, filterType);
        }

        // Cập nhật Adapter
        adapter.setNotificationList(notifications);
    }
}