package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import adapters.ExpenseDisplayItem;
import adapters.FullExpenseAdapter; // Cần tạo một Adapter đơn giản hơn (hoặc dùng lại một cái)
import models.Expense;

public class FullExpenseListActivity extends BaseActivity implements FullExpenseAdapter.OnItemEditListener {

    private RecyclerView rvFilteredExpenses;
    private Spinner spinnerMonthYear;
    private Spinner spinnerCategory;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private ImageButton btnBack;
    private FullExpenseAdapter expenseAdapter;
    private List<Expense> allExpenses = new ArrayList<>();
    private List<ExpenseDisplayItem> currentFilteredList = new ArrayList<>();

    // Các biến lưu trạng thái lọc
    private String selectedMonthYear = "";
    private String selectedCategory = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_expense_list);

        databaseHelper = new DatabaseHelper(this);
        loadUserId(); // Tải ID người dùng

        rvFilteredExpenses = findViewById(R.id.rvFilteredExpenses);
        spinnerMonthYear = findViewById(R.id.spinnerMonthYear);
        spinnerCategory = findViewById(R.id.spinnerCategory);

        rvFilteredExpenses.setLayoutManager(new LinearLayoutManager(this));

        // GIẢ ĐỊNH BẠN TẠO MỘT FullExpenseAdapter ĐƠN GIẢN HƠN
        // Dựa trên ExpenseAdapter cũ, không cần MonthHeader/SeeMore
        // Cần tạo FullExpenseAdapter nếu GroupedExpenseAdapter quá phức tạp.
        // HOẶC NẾU BẠN TÁI SỬ DỤNG ExpenseAdapter CŨ:
        // expenseAdapter = new ExpenseAdapter(this, currentFilteredList, this);
        // rvFilteredExpenses.setAdapter(expenseAdapter);

        // *** TẠM THỜI DÙNG GroupedExpenseAdapter VỚI List<ExpenseDisplayItem> ***
        // CHÚ Ý: Logic này cần một Adapter đơn giản chỉ chứa ExpenseDisplayItem
        // Giả sử có FullExpenseAdapter đơn giản
        expenseAdapter = new FullExpenseAdapter(this, currentFilteredList, this); // currentFilteredList đã được đổi kiểu
        rvFilteredExpenses.setAdapter(expenseAdapter);
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        // 1. Tải TẤT CẢ chi tiêu để lấy các tháng có sẵn
        loadAllExpenses();

        // 2. Thiết lập Spinners
        setupMonthYearSpinner();

        // 3. Xử lý intent để áp dụng lọc ban đầu nếu đến từ "See More"
        handleIntentData();

        // 4. Thiết lập Listeners
        setupListeners();

        // Tải danh sách lần đầu tiên
        filterAndDisplayExpenses();
    }

    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void loadAllExpenses() {
        // Lấy tất cả chi tiêu, đã được sắp xếp giảm dần theo ngày trong DatabaseHelper
        allExpenses = databaseHelper.getExpensesByUserId(loggedInUserId);
        Log.d("LOAD", "All expenses loaded = " + allExpenses.size());

    }

    private void handleIntentData() {
        Intent intent = getIntent();
        String monthYearFilter = intent.getStringExtra("MONTH_YEAR_FILTER");

        if (intent.getBooleanExtra("IS_MONTHLY_VIEW", false) && monthYearFilter != null) {
            // Đến từ "See More" của một tháng cụ thể (ví dụ: "October 2025")
            // Cần chuyển đổi "MMMM yyyy" sang "yyyy-MM"
            try {
                SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);
                SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
                Date date = displayFormat.parse(monthYearFilter);
                selectedMonthYear = keyFormat.format(date);
            } catch (Exception e) {
                Log.e("FullExpenseList", "Error parsing monthYearFilter: " + e.getMessage());
                selectedMonthYear = "";
            }
        } else {
            // Đến từ nút "View Full History" hoặc lần đầu khởi tạo
            // Thiết lập tháng/năm hiện tại làm mặc định
            selectedMonthYear = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        }
    }

    private void setupMonthYearSpinner() {
        Set<String> monthYearKeys = new TreeSet<>(String.CASE_INSENSITIVE_ORDER); // Sắp xếp

        // Thu thập tất cả các tháng (YYYY-MM) từ các chi tiêu
        for (Expense expense : allExpenses) {
            if (expense.getDate() != null && expense.getDate().length() >= 7) {
                monthYearKeys.add(expense.getDate().substring(0, 7)); // Lấy YYYY-MM
            }
        }

        // Nếu không có chi tiêu, thêm tháng hiện tại
        if (monthYearKeys.isEmpty()) {
            monthYearKeys.add(new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date()));
        }

        List<String> displayMonths = new ArrayList<>();
        // Chuyển đổi YYYY-MM thành định dạng hiển thị (MMMM yyyy)
        SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);

        // Lặp qua các key đã sắp xếp
        for (String key : monthYearKeys) {
            try {
                Date date = keyFormat.parse(key);
                displayMonths.add(displayFormat.format(date));
            } catch (Exception e) {
                displayMonths.add(key); // Fallback
            }
        }

        // Đảo ngược danh sách để tháng mới nhất lên đầu
        java.util.Collections.reverse(displayMonths);

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, displayMonths);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonthYear.setAdapter(monthAdapter);

        // Thiết lập giá trị mặc định dựa trên selectedMonthYear
        String initialDisplayMonth = "";
        try {
            Date initialDate = keyFormat.parse(selectedMonthYear);
            initialDisplayMonth = displayFormat.format(initialDate);
        } catch (Exception e) {
            // Sử dụng tháng đầu tiên trong danh sách
            if (!displayMonths.isEmpty()) {
                initialDisplayMonth = displayMonths.get(0);
            }
        }

        int selectionPosition = monthAdapter.getPosition(initialDisplayMonth);
        if (selectionPosition >= 0) {
            spinnerMonthYear.setSelection(selectionPosition);
        }

        // Lấy tháng đã chọn ban đầu (dạng yyyy-MM) để thiết lập Category Spinner
        selectedMonthYear = convertToKey(initialDisplayMonth);
        setupCategorySpinner(selectedMonthYear);
    }

    private void setupCategorySpinner(String monthKey) {
        // Lấy danh mục cho tháng đã chọn (Dùng phương thức từ DatabaseHelper)
        List<String> categories = databaseHelper.getCategoryNamesByUserId(loggedInUserId, monthKey);

        List<String> displayCategories = new ArrayList<>();
        displayCategories.add("All Categories"); // Tùy chọn mặc định
        displayCategories.addAll(categories);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, displayCategories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
        Log.d("SPINNER", "MonthKey = " + monthKey);
        Log.d("SPINNER", "Categories = " + categories.toString());

        // Luôn đặt mặc định là "All Categories"
        selectedCategory = "";
    }

    private void setupListeners() {
        // Listener cho Spinner Tháng/Năm
        spinnerMonthYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String displayMonth = (String) parent.getItemAtPosition(position);
                String monthKey = convertToKey(displayMonth);

                if (!monthKey.equals(selectedMonthYear)) {
                    selectedMonthYear = monthKey;
                    // Khi tháng thay đổi, cần tải lại danh mục và áp dụng bộ lọc
                    setupCategorySpinner(selectedMonthYear);
                    filterAndDisplayExpenses();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Listener cho Spinner Category
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String category = (String) parent.getItemAtPosition(position);
                selectedCategory = category.equals("All Categories") ? "" : category;

                // Áp dụng bộ lọc
                filterAndDisplayExpenses();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private String convertToKey(String displayMonth) {
        try {
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);
            SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
            Date date = displayFormat.parse(displayMonth);
            return keyFormat.format(date);
        } catch (Exception e) {
            return "";
        }
    }

    private void filterAndDisplayExpenses() {
        // Lấy dữ liệu đã lọc (List<Expense>) từ DatabaseHelper
        List<Expense> rawExpenses = databaseHelper.getExpensesByMonthAndCategory(
                loggedInUserId,
                selectedMonthYear,
                selectedCategory
        );
        Log.d("FILTER", "Filtered expenses count = " + rawExpenses.size());

        // CHUYỂN ĐỔI List<Expense> sang List<ExpenseDisplayItem>
        List<ExpenseDisplayItem> newDisplayItems = new ArrayList<>();
        for (Expense expense : rawExpenses) {
            newDisplayItems.add(new ExpenseDisplayItem(expense));
        }

        // Cập nhật Adapter
        currentFilteredList = newDisplayItems; // Gán lại danh sách đã chuyển đổi
        expenseAdapter.updateData(newDisplayItems);

        if (newDisplayItems.isEmpty()) {
            Toast.makeText(this, "No expenses found for the selected filters.", Toast.LENGTH_SHORT).show();
        }
    }

    // Phương thức xử lý chỉnh sửa (Yêu cầu của Adapter)
    @Override
    public void onExpenseEditClick(ExpenseDisplayItem expenseItem) {
        // Lấy đối tượng Expense thực tế
        Expense expense = expenseItem.getExpense();

        Intent intent = new Intent(FullExpenseListActivity.this, EditExpenseActivity.class);
        intent.putExtra("EXPENSE_ID", expense.getId());
        intent.putExtra("USER_ID", expense.getUserId());
        intent.putExtra("DESCRIPTION", expense.getDescription());
        intent.putExtra("AMOUNT", expense.getAmount());
        intent.putExtra("CATEGORY", expense.getCategory());
        intent.putExtra("DATE", expense.getDate());
        Log.d("EDIT", "Editing expense id=" + expense.getId());

        startActivityForResult(intent, 101);

    }

    @Override
    public void onExpenseDeleteClick(ExpenseDisplayItem expenseItem) {
        // Lấy đối tượng Expense thực tế
        Expense expense = expenseItem.getExpense();

        int rowsAffected = databaseHelper.deleteExpense(expense.getId());
        if (rowsAffected > 0) {
            // Tải lại dữ liệu cục bộ và lọc lại
            loadAllExpenses();
            filterAndDisplayExpenses();
            // Thông báo cho màn hình trước để tải lại danh sách giới hạn
            setResult(RESULT_OK);
            Toast.makeText(this, "Expense deleted successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to delete expense.", Toast.LENGTH_SHORT).show();
        }
    }

    // Xử lý kết quả trả về từ EditExpenseActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            // Khi chỉnh sửa thành công, tải lại danh sách cục bộ và áp dụng bộ lọc
            loadAllExpenses();
            filterAndDisplayExpenses();
            // Đặt RESULT_OK cho Activity cha để nó cũng tải lại
            setResult(RESULT_OK);
        }
    }

    // Khi bấm nút Back trên thanh tiêu đề
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
