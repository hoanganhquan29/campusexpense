package com.example.cem1;

// Đã loại bỏ import ExpenseAdapter.OnItemEditListener cũ
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
// Đã loại bỏ import adapters.ExpenseAdapter;
import adapters.GroupedExpenseAdapter;
import com.example.cem1.DatabaseHelper;
import models.Expense;
import adapters.ExpenseDisplayItem;
import adapters.DisplayItem;
// IMPORTS MỚI CẦN THIẾT
import adapters.MonthHeaderItem;
import adapters.SeeMoreItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


// Triển khai interface mới
public class ExpenseListActivity extends AppCompatActivity implements GroupedExpenseAdapter.OnItemClickListener {

    private RecyclerView rvAllExpenses;
    private BottomNavigationView bottomNavigationView;
    // Đã thay thế ExpenseAdapter bằng GroupedExpenseAdapter
    private GroupedExpenseAdapter groupedExpenseAdapter;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private FloatingActionButton fabAddExpense; // Nút Add Expense
    private List<DisplayItem> currentDisplayList = new ArrayList<>();
    private static final int ADD_EXPENSE_REQUEST_CODE = 1;
    private static final int EDIT_EXPENSE_REQUEST_CODE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Tên layout: Bạn cần tạo activity_expense_list.xml
        setContentView(R.layout.activity_expense_list);

        databaseHelper = new DatabaseHelper(this);
        loadUserId(); // Tải ID người dùng đã đăng nhập
        setupBottomNavigation(); // Đảm bảo bottom navigation được thiết lập

        rvAllExpenses = findViewById(R.id.rvAllExpenses);
        fabAddExpense = findViewById(R.id.fabAddExpense); // ID của FloatingActionButton

        rvAllExpenses.setLayoutManager(new LinearLayoutManager(this));
        // Khởi tạo GroupedExpenseAdapter
        groupedExpenseAdapter = new GroupedExpenseAdapter(this, currentDisplayList, this);
        rvAllExpenses.setAdapter(groupedExpenseAdapter);
        loadGroupedExpenses(); // Load grouped data

        // Bắt sự kiện bấm nút Add Expense
        fabAddExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Điều hướng đến màn hình Add Expense
                Intent intent = new Intent(ExpenseListActivity.this, AddExpenseActivity.class);
                startActivityForResult(intent, ADD_EXPENSE_REQUEST_CODE);
            }
        });
    }

    // 🚨 NEW METHOD: Load and group the expenses
    private void loadGroupedExpenses() {
        // 1. Fetch all expenses (assuming DatabaseHelper.getExpensesByUserId is implemented)
        // Sử dụng phương thức getExpensesByUserId hiện có, nó đã sắp xếp DESC
        List<Expense> allExpenses = databaseHelper.getExpensesByUserId(loggedInUserId);

        // 2. Process data to group and limit
        List<DisplayItem> groupedList = createGroupedAndLimitedList(allExpenses);

        // 3. Update the adapter
        groupedExpenseAdapter.updateData(groupedList);
    }

    // 🚨 NEW HELPER METHOD: Grouping and Limiting Logic (REFACTORED to avoid Stream API)
    private List<DisplayItem> createGroupedAndLimitedList(List<Expense> allExpenses) {
        List<DisplayItem> finalList = new ArrayList<>();

        if (allExpenses == null || allExpenses.isEmpty()) {
            return finalList;
        }

        // Setup date formatters
        SimpleDateFormat expenseDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat monthKeyFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        SimpleDateFormat monthDisplayFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);

        // 1. Group expenses by month key (YYYY-MM) using traditional loop
        // LinkedHashMap preserves insertion order (which is DESC due to DB query)
        LinkedHashMap<String, List<Expense>> groupedMap = new LinkedHashMap<>();

        for (Expense expense : allExpenses) {
            try {
                Date date = expenseDateFormat.parse(expense.getDate());
                String monthKey = monthKeyFormat.format(date);

                // Add to map
                if (!groupedMap.containsKey(monthKey)) {
                    groupedMap.put(monthKey, new ArrayList<>());
                }
                groupedMap.get(monthKey).add(expense);

            } catch (Exception e) {
                // Xử lý lỗi phân tích ngày
                // Log.e("ExpenseListActivity", "Date parsing error: " + expense.getDate(), e);
            }
        }

        // 2. Iterate through the grouped map to create DisplayItems
        boolean isFirstMonthBlock = true;

        for (Map.Entry<String, List<Expense>> entry : groupedMap.entrySet()) {
            String monthKey = entry.getKey();
            List<Expense> monthlyExpenses = entry.getValue();

            // Calculate total spending for the header using traditional loop (REPLACED STREAM)
            double totalMonthlySpending = 0.0;
            for (Expense expense : monthlyExpenses) {
                totalMonthlySpending += expense.getAmount();
            }

            // Format the month for display
            String displayMonthYear;
            try {
                Date monthDate = monthKeyFormat.parse(monthKey);
                displayMonthYear = monthDisplayFormat.format(monthDate);

                // Set the title for the very first month to "This Month"
                if (isFirstMonthBlock) {
                    displayMonthYear = "This Month (" + displayMonthYear + ")";
                }

            } catch (Exception e) {
                displayMonthYear = monthKey;
            }

            // A. Add Month Header
            // *Bạn cần đảm bảo đã tạo các lớp MonthHeaderItem và SeeMoreItem*
            finalList.add(new MonthHeaderItem(displayMonthYear, totalMonthlySpending));

            // B. Apply limiting logic
            if (isFirstMonthBlock) {
                // Show all expenses for the first month (Current Month)
                for (Expense expense : monthlyExpenses) {
                    finalList.add(new ExpenseDisplayItem(expense));
                }
            } else {
                // Show only the first 5 expenses for past months
                int limit = Math.min(monthlyExpenses.size(), 5);
                for (int i = 0; i < limit; i++) {
                    finalList.add(new ExpenseDisplayItem(monthlyExpenses.get(i)));
                }

                // Add "See More" button if there are more than 5
                if (monthlyExpenses.size() > 5) {
                    finalList.add(new SeeMoreItem(displayMonthYear));
                }
            }

            isFirstMonthBlock = false;
        }

        return finalList;
    }

    // 🚨 IMPLEMENTATION of GroupedExpenseAdapter.OnItemClickListener

    // 1. Required method: See More click
    @Override
    public void onSeeMoreClick(String monthYear) {
        // 1. Chuyển sang màn hình mới FullExpenseListActivity (Bạn sẽ tạo lớp này sau)
        Intent intent = new Intent(this, FullExpenseListActivity.class);

        // 2. Truyền tên tháng cần lọc (ví dụ: "October 2025")
        intent.putExtra("MONTH_YEAR_FILTER", monthYear);

        startActivity(intent);
    }

    // 2. Required method: Expense Edit click (DELEGATE TO HELPER)
    @Override
    public void onExpenseEditClick(ExpenseDisplayItem expenseItem) {
        // Delegate to existing edit logic
        onEditClick(expenseItem.getExpense());
    }

    // 3. Required method: Expense Delete click (DELEGATE TO HELPER)
    @Override
    public void onExpenseDeleteClick(ExpenseDisplayItem expenseItem) {
        // Delegate to existing delete logic
        onDeleteClick(expenseItem.getExpense());
    }

    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        // Kiểm tra xem bottom_navigation_expense có tồn tại không
        if (bottomNavigationView == null) {
            bottomNavigationView = findViewById(R.id.bottom_navigation_expense);
        }

        if (bottomNavigationView != null) {
            // Giả định R.id.nav_expense tồn tại
            bottomNavigationView.setSelectedItemId(R.id.nav_expense);

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_dashboard) {
                    // >>> THAY start/finish BẰNG Intent FLAG MẠNH MẼ <<<
                    Intent intent = new Intent(ExpenseListActivity.this, DashboardActivity.class);

                    // Cờ này: Nếu DashboardActivity đã chạy, không tạo cái mới, mà đưa cái cũ lên trên.
                    // Điều này làm sạch stack và quay về Dashboard ban đầu.
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                    startActivity(intent);

                    // Vẫn giữ finish() để đóng ExpenseListActivity hiện tại (đảm bảo)
                    finish();
                    return true;

                } else if (itemId == R.id.nav_expense) {
                    return true;
                }
                // ... (Các nút khác)

                return false;
            });
        }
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

    // Phương thức này hiện KHÔNG được sử dụng nữa và đã được thay thế bằng loadGroupedExpenses()
    // Nó được giữ lại dưới dạng helper/legacy, nhưng cần đảm bảo nó gọi logic mới (nếu được gọi)
    private void loadAllExpenses() {
        // CHỈNH SỬA: Thay thế logic cũ bằng việc gọi logic nhóm mới
        loadGroupedExpenses();
    }

    // Helper method để thực hiện hành động chỉnh sửa (không cần @Override)
    public void onEditClick(Expense expense) {
        // Navigate to the Edit Expense screen
        Intent intent = new Intent(ExpenseListActivity.this, EditExpenseActivity.class);

        // Pass all necessary data via Intent Extras
        intent.putExtra("EXPENSE_ID", expense.getId()); // CẦN THIẾT
        intent.putExtra("USER_ID", expense.getUserId());
        intent.putExtra("DESCRIPTION", expense.getDescription());
        intent.putExtra("AMOUNT", expense.getAmount());
        intent.putExtra("CATEGORY", expense.getCategory());
        intent.putExtra("DATE", expense.getDate());

        startActivityForResult(intent, EDIT_EXPENSE_REQUEST_CODE);
    }

    // Helper method để thực hiện hành động xóa (không cần @Override)
    public void onDeleteClick(Expense expense) {
        // Gọi phương thức xóa từ DatabaseHelper
        int rowsAffected = databaseHelper.deleteExpense(expense.getId());

        if (rowsAffected > 0) {
            // Tải lại danh sách sau khi xóa thành công (sử dụng logic nhóm mới)
            loadGroupedExpenses();
            Toast.makeText(this, "Expense deleted successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to delete expense.", Toast.LENGTH_SHORT).show();
        }
    }
    // Xử lý kết quả trả về từ AddExpenseActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == ADD_EXPENSE_REQUEST_CODE || requestCode == EDIT_EXPENSE_REQUEST_CODE) {
                // Reload danh sách khi thêm/chỉnh sửa thành công
                loadGroupedExpenses();
                Toast.makeText(this, "Expense list updated!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}