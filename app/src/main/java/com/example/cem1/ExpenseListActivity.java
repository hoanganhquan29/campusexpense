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
import android.widget.Button;
import models.Expense;
import adapters.ExpenseDisplayItem;
import adapters.DisplayItem;
// IMPORTS MỚI CẦN THIẾT
import adapters.MonthHeaderItem;
import adapters.SeeMoreItem;
import android.util.Log;
import java.text.ParseException;
import java.util.HashMap;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import android.widget.ImageButton;

// Triển khai interface mới
public class ExpenseListActivity extends BaseActivity implements GroupedExpenseAdapter.OnItemClickListener {

    private RecyclerView rvAllExpenses;
    private BottomNavigationView bottomNavigationView;
    // Đã thay thế ExpenseAdapter bằng GroupedExpenseAdapter
    private GroupedExpenseAdapter groupedExpenseAdapter;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private Button btnAddExpenseHeader;
    private Button btnViewFullHistory;
    private List<DisplayItem> currentDisplayList = new ArrayList<>();
    private static final int ADD_EXPENSE_REQUEST_CODE = 1;
    private static final int EDIT_EXPENSE_REQUEST_CODE = 2;
    private static final int FULL_EXPENSE_REQUEST_CODE = 3;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Tên layout: Bạn cần tạo activity_expense_list.xml
        setContentView(R.layout.activity_expense_list);
        setupToolbar();
        databaseHelper = new DatabaseHelper(this);
        loadUserId(); // Tải ID người dùng đã đăng nhập
        setupBottomNavigation(); // Đảm bảo bottom navigation được thiết lập

        rvAllExpenses = findViewById(R.id.rvAllExpenses);
        btnAddExpenseHeader = findViewById(R.id.btnAddExpenseHeader);
        btnViewFullHistory = findViewById(R.id.btnViewFullHistory);
        rvAllExpenses.setLayoutManager(new LinearLayoutManager(this));
        // Khởi tạo GroupedExpenseAdapter
        groupedExpenseAdapter = new GroupedExpenseAdapter(this, currentDisplayList, this);
        rvAllExpenses.setAdapter(groupedExpenseAdapter);
        processAndLoadExpenses();
        // Bắt sự kiện bấm nút Add Expense
        btnAddExpenseHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Điều hướng đến màn hình Add Expense
                Intent intent = new Intent(ExpenseListActivity.this, AddExpenseActivity.class);
                startActivityForResult(intent, ADD_EXPENSE_REQUEST_CODE);
            }
        });
// 🚨 THÊM SỰ KIỆN CHO NÚT MỚI
        btnViewFullHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Điều hướng đến màn hình Full Expense List
                Intent intent = new Intent(ExpenseListActivity.this, FullExpenseListActivity.class);
                // Truyền một cờ để FullExpenseListActivity biết là ta muốn xem TOÀN BỘ (không phải từ See More)
                intent.putExtra("IS_FULL_VIEW", true);
                startActivityForResult(intent, FULL_EXPENSE_REQUEST_CODE);
            }
        });
        // 🚨 GỌI HÀM PROCESS ĐỊNH KỲ VÀ TẢI DỮ LIỆU LẦN ĐẦU
        processAndLoadExpenses();
    }
    @Override
    protected void onResume() {
        super.onResume();
        // 🚨 GỌI HÀM PROCESS ĐỊNH KỲ VÀ TẢI DỮ LIỆU KHI QUAY LẠI MÀN HÌNH
        processAndLoadExpenses();
    }

    // 🚨 THÊM PHƯƠNG THỨC MỚI NÀY
    private void processAndLoadExpenses() {
        // Lấy ngày hiện tại ở định dạng YYYY-MM-DD
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        // Xử lý các khoản chi tiêu định kỳ
        int count = databaseHelper.processRecurringExpenses(loggedInUserId, currentDate);
        if (count > 0) {
            // Thông báo nếu có chi tiêu định kỳ mới được tạo
            // Toast.makeText(this, count + " recurring expenses were processed.", Toast.LENGTH_SHORT).show();
        }

        // Tải danh sách chi tiêu (bao gồm cả chi tiêu định kỳ đã được tạo)
        loadGroupedExpenses();
    }

    // 🚨 NEW METHOD: Load and group the expenses
    private void loadGroupedExpenses() {
        // 1. Fetch all expenses (assuming DatabaseHelper.getExpensesByUserId is implemented)
        // Sử dụng phương thức getExpensesByUserId hiện có, nó đã sắp xếp DESC
        List<Expense> allExpenses = databaseHelper.getExpensesByUserId(loggedInUserId);

        // 🚨 THAY ĐỔI MỚI: Chỉ lấy 5 chi tiêu mới nhất TỔNG THỂ
        List<Expense> latestExpenses;
        if (allExpenses.size() > 5) {
            // Lấy 5 phần tử đầu tiên (5 chi tiêu mới nhất)
            latestExpenses = allExpenses.subList(0, 5);
        } else {
            latestExpenses = allExpenses;
        }

        // 2. Process data to group
        // Dùng danh sách đã được giới hạn (latestExpenses)
        List<DisplayItem> groupedList = createGroupedAndLimitedList(latestExpenses);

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
        // SỬ DỤNG HashMap cho monthlyTotalMap để giải quyết lỗi "Cannot resolve symbol 'HashMap'"
        LinkedHashMap<String, List<Expense>> groupedMap = new LinkedHashMap<>();
        HashMap<String, Double> monthlyTotalMap = new HashMap<>();

        for (Expense expense : allExpenses) {
            try {
                Date date = expenseDateFormat.parse(expense.getDate());
                String monthKey = monthKeyFormat.format(date);

                // 🚨 THAY THẾ computeIfAbsent (API 24+) bằng logic API 21
                List<Expense> expensesForMonth = groupedMap.get(monthKey);
                if (expensesForMonth == null) {
                    expensesForMonth = new ArrayList<>();
                    groupedMap.put(monthKey, expensesForMonth);
                }
                expensesForMonth.add(expense);

                // 🚨 THAY THẾ getOrDefault (API 24+) bằng logic API 21
                Double currentTotal = monthlyTotalMap.get(monthKey);
                if (currentTotal == null) {
                    currentTotal = 0.0;
                }
                monthlyTotalMap.put(monthKey, currentTotal + expense.getAmount());

            } catch (ParseException e) {
                // 🚨 Lỗi 'Log' được giải quyết bằng import 'android.util.Log'
                // Lỗi 'getMessage()' được giải quyết khi 'ParseException' được resolve
                Log.e("ExpenseList", "Date parse error: " + e.getMessage());
            }
        }

        // 2. Iterate and build the final list (Logic này giữ nguyên)
        for (Map.Entry<String, List<Expense>> entry : groupedMap.entrySet()) {
            String monthKey = entry.getKey();
            List<Expense> monthlyExpenses = entry.getValue();
            Double totalAmount = monthlyTotalMap.get(monthKey);

            String displayMonthYear = "";
            try {
                Date date = monthKeyFormat.parse(monthKey);
                displayMonthYear = monthDisplayFormat.format(date);
            } catch (ParseException e) {
                // 🚨 Lỗi 'ParseException' được giải quyết khi import
                Log.e("ExpenseList", "Month key parse error: " + e.getMessage());
                displayMonthYear = monthKey; // Fallback
            }

            // Thêm tiêu đề tháng (MonthHeaderItem)
            MonthHeaderItem header = new MonthHeaderItem(displayMonthYear, totalAmount);
            finalList.add(header);

            // Chỉ cần thêm TẤT CẢ các mục trong nhóm (đã được giới hạn tổng thể 5 ở loadGroupedExpenses)
            int limit = monthlyExpenses.size();
            for (int i = 0; i < limit; i++) {
                finalList.add(new ExpenseDisplayItem(monthlyExpenses.get(i)));
            }

            // Không thêm nút "Xem thêm"
        }
        return finalList;
    }

    // 🚨 IMPLEMENTATION of GroupedExpenseAdapter.OnItemClickListener

    // 1. Required method: See More click
    @Override
    public void onSeeMoreClick(String monthYear) {
        Intent intent = new Intent(this, FullExpenseListActivity.class);
        // Truyền tên tháng cần lọc (ví dụ: "October 2025")
        intent.putExtra("MONTH_YEAR_FILTER", monthYear);
        // THÊM cờ này để FullExpenseListActivity biết là ta muốn xem theo tháng
        intent.putExtra("IS_MONTHLY_VIEW", true);
        startActivityForResult(intent, FULL_EXPENSE_REQUEST_CODE); // SỬ DỤNG REQUEST CODE MỚI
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
        setupBottomNavigation(R.id.nav_expense);
    }
    /*@Override
    protected void updateBottomNavigationSelection() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_expense);
        }
    }*/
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
            if (requestCode == ADD_EXPENSE_REQUEST_CODE ||
                    requestCode == EDIT_EXPENSE_REQUEST_CODE ||
                    requestCode == FULL_EXPENSE_REQUEST_CODE // 🚨 THÊM REQUEST CODE MỚI
            ) {
                // Reload danh sách khi thêm/chỉnh sửa/xóa thành công từ bất kỳ màn hình nào
                loadGroupedExpenses();
                Toast.makeText(this, "Expense list updated!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}