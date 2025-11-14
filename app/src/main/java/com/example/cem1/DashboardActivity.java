package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import adapters.ExpenseAdapter;
import adapters.ExpenseAdapter.OnItemEditListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.cem1.DatabaseHelper;
import models.Expense;
import adapters.ExpenseAdapter;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements OnItemEditListener {

    private RecyclerView rvRecentExpenses;
    private ExpenseAdapter expenseAdapter;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private LinearLayout llAddExpense; // Nút Quick Action "Add Expense"
    private BottomNavigationView bottomNavigationView;

    private static final int ADD_EXPENSE_REQUEST_CODE = 1;
    private static final int EDIT_EXPENSE_REQUEST_CODE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        rvRecentExpenses = findViewById(R.id.rvRecentExpenses); // ID của RecyclerView trong mục Recent Expenses
        llAddExpense = findViewById(R.id.llQuickAddExpense); // ID của layout/button "Add Expense" trong Quick Actions

        rvRecentExpenses.setLayoutManager(new LinearLayoutManager(this));

        loadRecentExpenses();

        llAddExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Điều hướng đến màn hình thêm chi tiêu
                Intent intent = new Intent(DashboardActivity.this, AddExpenseActivity.class);
                startActivityForResult(intent, ADD_EXPENSE_REQUEST_CODE);
            }
        });

        setupBottomNavigation();
    }

    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            // Quay về Login nếu không tìm thấy ID
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();

        // Tự động tạo chi tiêu định kỳ
        processRecurrences();

        // Tải lại dữ liệu Dashboard (đã bao gồm các chi tiêu định kỳ vừa tạo)
        loadDashboardData();
    }
    private void loadDashboardData() {
        loadRecentExpenses();
        // 🚨 BỔ SUNG: Ở đây sẽ gọi các phương thức tải dữ liệu tổng quan ngân sách sau này (ví dụ: updateBudgetOverview()).
    }
    private void processRecurrences() {
        // 1. Lấy ngày hiện tại
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String currentDate = dateFormat.format(Calendar.getInstance().getTime());

        // 2. Chạy hàm xử lý trong DatabaseHelper
        int count = databaseHelper.processRecurringExpenses(loggedInUserId, currentDate);

        if (count > 0) {
            Toast.makeText(this, "Created " + count + " new recurring expenses.", Toast.LENGTH_LONG).show();
        }
    }
    // 🚨 TRIỂN KHAI PHƯƠNG THỨC EDIT TỪ INTERFACE
    @Override
    public void onEditClick(Expense expense) {
        // Điều hướng đến EditExpenseActivity
        Intent intent = new Intent(DashboardActivity.this, EditExpenseActivity.class);

        // Truyền ID và các thông tin khác của Expense
        intent.putExtra("EXPENSE_ID", expense.getId());
        intent.putExtra("USER_ID", expense.getUserId());
        intent.putExtra("DESCRIPTION", expense.getDescription());
        intent.putExtra("AMOUNT", expense.getAmount());
        intent.putExtra("CATEGORY", expense.getCategory());
        intent.putExtra("DATE", expense.getDate());

        startActivityForResult(intent, EDIT_EXPENSE_REQUEST_CODE);
    }

    // 🚨 BỔ SUNG PHƯƠNG THỨC MỚI TỪ INTERFACE 🚨
    @Override
    public void onDeleteClick(Expense expense) {
        // Nếu bạn không muốn Dashboard xử lý sự kiện xóa, hãy để trống.
        // Nếu bạn muốn Dashboard cũng có thể xóa, hãy thêm logic tương tự ExpenseListActivity.
        // Hiện tại, ta sẽ để trống (hoặc hiển thị thông báo) để khắc phục lỗi compile.
        Toast.makeText(this, "Delete feature not supported here.", Toast.LENGTH_SHORT).show();
    }


    private void loadRecentExpenses() {
        // Tải toàn bộ, sau đó chỉ lấy 5 khoản đầu tiên cho Dashboard
        List<Expense> allExpenses = databaseHelper.getExpensesByUserId(loggedInUserId);


        if (expenseAdapter == null) {
            // 🚨 SỬA LỖI: Thêm tham số thứ 3 (this) vào constructor
            expenseAdapter = new ExpenseAdapter(this, allExpenses, this);
            rvRecentExpenses.setAdapter(expenseAdapter);
        } else {
            expenseAdapter.updateData(allExpenses);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == ADD_EXPENSE_REQUEST_CODE || requestCode == EDIT_EXPENSE_REQUEST_CODE) { // 🚨 Bổ sung EDIT_REQUEST_CODE
                // Tải lại dữ liệu sau khi thêm hoặc sửa thành công
                loadRecentExpenses();
                // Có thể cập nhật cả Budget Overview tại đây nếu cần
            }
        }
    }

    // Thiết lập Thanh điều hướng dưới cùng
    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                return true; // Đã ở màn hình Dashboard
            } else if (itemId == R.id.nav_expense) {
                // SỬ DỤNG FLAG ĐỂ LÀM SẠCH VÀ CHUYỂN HƯỚNG MẠNH MẼ HƠN
                Intent intent = new Intent(DashboardActivity.this, ExpenseListActivity.class);

                // Cờ này: Xóa tất cả Activity phía trên nó và đặt Activity mới lên trên cùng
                // (Giúp ngăn chặn việc lặp lại khi có nhiều Activity)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                startActivity(intent);
                return true;
            }else if (itemId == R.id.nav_budget) {
                // SỬ DỤNG FLAG ĐỂ LÀM SẠCH VÀ CHUYỂN HƯỚNG MẠNH MẼ HƠN
                Intent intent = new Intent(DashboardActivity.this, CategoryManagementActivity.class);

                // Cờ này: Xóa tất cả Activity phía trên nó và đặt Activity mới lên trên cùng
                // (Giúp ngăn chặn việc lặp lại khi có nhiều Activity)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                startActivity(intent);
                return true;
            }else if (itemId == R.id.nav_recurring) { // <-- NEW
                startActivity(new Intent(this, RecurringExpenseActivity.class));
                finish();
                return true;
            }
            // ... (Các nút khác)
            return false;
        });

    }
}
