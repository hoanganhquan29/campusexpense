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
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NotificationsActivity extends BaseActivity {

    private DatabaseHelper dbHelper;
    private NotificationAdapter adapter;
    private RecyclerView recyclerView;
    private TabLayout tabLayout;
    private long currentUserId ; // ⭐ THAY THẾ bằng ID của người dùng hiện tại
    private BottomNavigationView bottomNavigationView;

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
        /*Toolbar toolbar = findViewById(R.id.customToolbar);
        setSupportActionBar(toolbar);
        // Thiết lập tiêu đề cho Activity
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Notifications");
        }*/
        setupToolbar();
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
    @Override
    protected void updateBottomNavigationSelection() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_notifications);
        }
    }
    // [CODE MỚI] Tạo menu cho Toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Giả sử bạn tạo tệp menu tên là 'menu_notifications.xml'
        getMenuInflater().inflate(R.menu.menu_notifications, menu);
        return true;
    }

    // [CODE MỚI] Xử lý sự kiện khi một mục menu được chọn
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Thay R.id.action_clear_all bằng ID của mục menu bạn sẽ tạo
        if (item.getItemId() == R.id.action_clear_all) {
            clearAllNotifications();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * [CODE MỚI] Xóa tất cả thông báo và cập nhật giao diện.
     */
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