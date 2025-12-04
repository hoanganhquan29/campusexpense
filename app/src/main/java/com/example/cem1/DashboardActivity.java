package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.view.Menu;
import android.view.MenuItem;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import utils.FormatUtils;
import adapters.CategoryBudgetStatusAdapter;
import adapters.ExpenseAdapter;
import adapters.ExpenseAdapter.OnItemEditListener;
import models.CategoryBudgetStatus;
import models.Expense;
import android.widget.Button;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;

public class DashboardActivity extends BaseActivity implements OnItemEditListener {

    private RecyclerView rvRecentExpenses;
    private ExpenseAdapter expenseAdapter;
    private DatabaseHelper databaseHelper;
    private TextView tvTotalSpentMetric;
    private TextView tvRemainingMetric;
    private TextView tvTransactionCountMetric;
    private Button btnSetBudget;
    private long loggedInUserId;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private LinearLayout llAddExpense;
    private LinearLayout llQuickBudget;
    private LinearLayout llQuickReport;
    private LinearLayout llQuickRecurring;
    private BottomNavigationView bottomNavigationView;
    private TextView tvTotalBudget;
    private TextView tvUsedAmount;
    private TextView tvRemainingAmount;
    private RecyclerView rvCategoryBudgetStatus; // NEW
    private CategoryBudgetStatusAdapter categoryBudgetStatusAdapter;
    private static final int RECENT_EXPENSE_LIMIT = 5;
    private static final int ADD_EXPENSE_REQUEST_CODE = 1;
    private static final int EDIT_EXPENSE_REQUEST_CODE = 2;
    // NEW: Admin related variables
    private boolean isUserAdmin = false;
    private FloatingActionButton fabAdminPanel; // Optional: FAB for admin access

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        setupToolbar();
        databaseHelper = new DatabaseHelper(this);
        rvCategoryBudgetStatus = findViewById(R.id.rvCategoryBudgetStatus);
        rvCategoryBudgetStatus.setLayoutManager(new LinearLayoutManager(this));
        categoryBudgetStatusAdapter = new CategoryBudgetStatusAdapter(new ArrayList<>());
        rvCategoryBudgetStatus.setAdapter(categoryBudgetStatusAdapter);
        loadUserId();
// NEW: Check if user is admin
        checkAdminStatus();
        rvRecentExpenses = findViewById(R.id.rvRecentExpenses);
        btnSetBudget = findViewById(R.id.btnSetBudget);
        llAddExpense = findViewById(R.id.llQuickAddExpense);
        llQuickBudget = findViewById(R.id.llQuickBudget);
        llQuickReport = findViewById(R.id.llQuickReport);
        llQuickRecurring = findViewById(R.id.llQuickRecurring);
        tvTotalBudget = findViewById(R.id.tvTotalBudget);
        tvUsedAmount = findViewById(R.id.tvUsedAmount);
        tvRemainingAmount = findViewById(R.id.tvRemainingAmount);
        rvRecentExpenses.setLayoutManager(new LinearLayoutManager(this));
        tvTotalSpentMetric = findViewById(R.id.tvTotalSpentMetric);
        tvRemainingMetric = findViewById(R.id.tvRemainingMetric);
        tvTransactionCountMetric = findViewById(R.id.tvTransactionCountMetric);


        loadBudgetOverview();
        llAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AddExpenseActivity.class);
            startActivityForResult(intent, ADD_EXPENSE_REQUEST_CODE);
        });
        // CHỨC NĂNG CHO NÚT SET BUDGET (NEW)
        btnSetBudget.setOnClickListener(v -> { // <--- THÊM ONCLICK LISTENER
            Intent intent = new Intent(DashboardActivity.this, CategoryManagementActivity.class);
            startActivity(intent);
        });
        // CHỨC NĂNG CHO NÚT BUDGET
        llQuickBudget.setOnClickListener(v -> {
            // Điều hướng đến Activity quản lý danh mục/ngân sách (CategoryManagementActivity)
            Intent intent = new Intent(DashboardActivity.this, CategoryManagementActivity.class);
            startActivity(intent);
        });

        // CHỨC NĂNG CHO NÚT REPORT
        llQuickReport.setOnClickListener(v -> {
            // Điều hướng đến Activity báo cáo (ReportsActivity)
            Intent intent = new Intent(DashboardActivity.this, ReportsActivity.class);
            startActivity(intent);
        });

        // CHỨC NĂNG CHO NÚT RECURRING
        llQuickRecurring.setOnClickListener(v -> {
            // Điều hướng đến Activity quản lý chi phí định kỳ (RecurringExpenseActivity)
            Intent intent = new Intent(DashboardActivity.this, RecurringExpenseActivity.class);
            startActivity(intent);
        });
// Bắt đầu ẩn Status Bar

       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().getInsetsController().hide(WindowInsets.Type.statusBars());
        } else {
            // Dành cho API cũ (trước Android 11)
            getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        }*/
        setupBottomNavigation();
        Toast.makeText(this, "Dashboard Loaded OK", Toast.LENGTH_SHORT).show();

    }
    // NEW: Check if current user is admin
    private void checkAdminStatus() {
        executorService.execute(() -> {
            final boolean adminStatus = databaseHelper.isUserAdmin(loggedInUserId);
            mainHandler.post(() -> {
                isUserAdmin = adminStatus;
                // Force options menu to recreate with updated admin status
                invalidateOptionsMenu();

                if (isUserAdmin) {
                    Log.d("DashboardActivity", "User is admin. Admin features enabled.");
                }
            });
        });
    }
    public void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);

        if (loggedInUserId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllDashboardDataAsync();
        Log.d("DASHBOARD_CHECK", "DashboardActivity resumed. Reloading data...");

        // Bắt buộc phải gọi lại các phương thức tải dữ liệu để cập nhật
        // Tải lại các chỉ số tổng quan và Category Budget Status
        loadBudgetOverview();
// NEW: Recheck admin status when returning to dashboard
        checkAdminStatus();

    }

    // --------- ADAPTER EVENTS ---------
    @Override
    public void onEditClick(Expense expense) {
        Intent intent = new Intent(this, EditExpenseActivity.class);
        intent.putExtra("EXPENSE_ID", expense.getId());
        intent.putExtra("USER_ID", expense.getUserId());
        intent.putExtra("DESCRIPTION", expense.getDescription());
        intent.putExtra("AMOUNT", expense.getAmount());
        intent.putExtra("CATEGORY", expense.getCategory());
        intent.putExtra("DATE", expense.getDate());
        startActivityForResult(intent, EDIT_EXPENSE_REQUEST_CODE);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        Toast.makeText(this, "Delete is not supported on Dashboard", Toast.LENGTH_SHORT).show();
    }

    // --------- DATA LOADING (MAIN METHOD) ---------
    private void loadAllDashboardDataAsync() {
        // SỬA: Thay thế new Thread().start() bằng executorService.execute()
        executorService.execute(() -> {

            // STEP 1: process recurring expenses (Code giữ nguyên vì đã chạy trên luồng nền)
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String today = sdf.format(Calendar.getInstance().getTime());

            int createdCount = databaseHelper.processRecurringExpenses(loggedInUserId, today);

            if (createdCount > 0) {
                // SỬA: Thay thế runOnUiThread bằng mainHandler.post
                mainHandler.post(() -> Toast.makeText(
                        DashboardActivity.this,
                        "Created " + createdCount + " new recurring expenses.",
                        Toast.LENGTH_LONG).show());
            }

            // STEP 2: load expenses (Code giữ nguyên vì đã chạy trên luồng nền)
            final List<Expense> expenses = databaseHelper.getRecentExpenses(loggedInUserId, RECENT_EXPENSE_LIMIT);

            // STEP 3: update UI
            // SỬA: Thay thế runOnUiThread bằng mainHandler.post
            mainHandler.post(() -> {
                if (expenseAdapter == null) {
                    expenseAdapter = new ExpenseAdapter(
                            DashboardActivity.this,
                            expenses,
                            DashboardActivity.this
                    );
                    rvRecentExpenses.setAdapter(expenseAdapter);
                } else {
                    expenseAdapter.updateData(expenses);
                }
            });

        }); // Executor tự động gọi execute
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // QUAN TRỌNG: Dừng Executor khi Activity bị hủy
        // để ngăn luồng tiếp tục chạy và gây lỗi nếu Activity đã bị đóng.
        if (!executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }

    // --------- ON ACTIVITY RESULT ---------
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == ADD_EXPENSE_REQUEST_CODE ||
                    requestCode == EDIT_EXPENSE_REQUEST_CODE) {
                loadAllDashboardDataAsync();
            }
        }
    }

    // --------- BOTTOM NAV ---------
    private void setupBottomNavigation() {
        setupBottomNavigation(R.id.nav_dashboard);
    }
   /* @Override
    protected void updateBottomNavigationSelection() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);
        }
    }*/
    private void loadBudgetOverview() {
        executorService.execute(() -> {
            // 1. Prepare month string (e.g., "2023-11")
            Calendar calendar = Calendar.getInstance();
            // Use SimpleDateFormat for consistent YYYY-MM format required by the DB query
            SimpleDateFormat monthYearFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            String currentMonthYear = monthYearFormat.format(calendar.getTime());

            // 2. Fetch data from DB
            Map<String, Double> budgetData = databaseHelper.getMonthlyBudgetAndUsedAmount(loggedInUserId, currentMonthYear);

            // NEW: Fetch transaction count
            final int transactionCount = databaseHelper.getMonthlyTransactionCount(loggedInUserId, currentMonthYear);
// Tải dữ liệu Category Budget Status (TÍCH HỢP TẠI ĐÂY)
            final List<CategoryBudgetStatus> categoryStatusList =
                    databaseHelper.getMonthlyCategoryBudgetStatus(loggedInUserId, currentMonthYear);
            Log.d("DASHBOARD_CHECK", "currentMonthYear: " + currentMonthYear);
            Log.d("DASHBOARD_CHECK", "Category list size: " + categoryStatusList.size());
            final double totalBudget = budgetData.get("totalBudget");
            final double totalUsed = budgetData.get("totalUsed"); // totalUsed is the Total Spent
            final double remaining = totalBudget - totalUsed;

            // 3. Update UI on Main Thread
            mainHandler.post(() -> {
                // Use a specific currency format or simple decimal format
                // Assuming default Locale formatting for two decimal places for currency display
                String formattedBudget = utils.FormatUtils.formatVnd(totalBudget);
                String formattedUsed = utils.FormatUtils.formatVnd(totalUsed);
                String formattedRemaining = utils.FormatUtils.formatVnd(remaining);

                // Existing budget overview updates (keeping them for the main budget card)
                tvTotalBudget.setText(formattedBudget);
                tvUsedAmount.setText(formattedUsed);
                tvRemainingAmount.setText(formattedRemaining);

                // NEW: Update the three new metric TextViews
                tvTotalSpentMetric.setText(formattedUsed);
                tvRemainingMetric.setText(formattedRemaining);
                tvTransactionCountMetric.setText(String.valueOf(transactionCount));
                // Cập nhật Category Budget Status (TÍCH HỢP UI TẠI ĐÂY)

                if (categoryStatusList.isEmpty()) {
                    rvCategoryBudgetStatus.setVisibility(View.GONE);
                } else {
                    rvCategoryBudgetStatus.setVisibility(View.VISIBLE);
                    categoryBudgetStatusAdapter.updateList(categoryStatusList);
                }

            });
        });
    }
    // NEW Method to load Category Budget Status
    /*private void loadCategoryBudgetStatus(String currentMonthYear) {
        executorService.execute(() -> {
            // 1. Fetch data from DB
            final List<CategoryBudgetStatus> categoryStatusList =
                    databaseHelper.getMonthlyCategoryBudgetStatus(loggedInUserId, currentMonthYear);

            // 2. Update UI on Main Thread
            mainHandler.post(() -> {
                if (categoryStatusList.isEmpty()) {
                    // Optional: Hide the RecyclerView or show a message if there are no items
                    rvCategoryBudgetStatus.setVisibility(View.GONE);
                } else {
                    rvCategoryBudgetStatus.setVisibility(View.VISIBLE);
                    categoryBudgetStatusAdapter.updateList(categoryStatusList);
                }
            });
        });
    }*/
    // NEW: Setup FAB for admin panel (optional)
    private void setupAdminFab() {
        if (isUserAdmin) {
            fabAdminPanel.setVisibility(View.VISIBLE);
            fabAdminPanel.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, AdminManageUsersActivity.class);
                startActivity(intent);
            });
        } else {
            fabAdminPanel.setVisibility(View.GONE);
        }
    }

    // NEW: Create options menu with admin item
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);

        // Show admin menu item only for admins
        MenuItem adminMenuItem = menu.findItem(R.id.menu_admin_panel);
        if (adminMenuItem != null) {
            adminMenuItem.setVisible(isUserAdmin);
        }

        return true;
    }

    // NEW: Handle options menu item selection
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_admin_panel) {
            // Navigate to Admin Panel
            Intent intent = new Intent(this, AdminManageUsersActivity.class);
            startActivity(intent);
            return true;
        }  else if (id == R.id.menu_logout) {
            // Logout functionality
            logoutUser();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    // NEW: Logout method
    private void logoutUser() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    // ===== PHƯƠNG THỨC MỚI: Thêm padding cho toolbar =====

}
