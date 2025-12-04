package com.example.cem1;

import androidx.core.content.ContextCompat;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView; // THÊM DÒNG NÀY
import android.view.MenuItem; // Cần thiết cho OnItemSelectedListener
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import adapters.CategoryAdapter;
import com.example.cem1.DatabaseHelper;
import models.Category;
import java.util.ArrayList;
import models.CategoryDisplayItem;
import java.util.List;
import androidx.annotation.Nullable;
import utils.FormatUtils;
import android.widget.Button;

public class CategoryManagementActivity extends BaseActivity implements CategoryAdapter.OnCategoryActionListener {

    private RecyclerView rvCategories;
    private Button btnAddCategoryText;
    private DatabaseHelper databaseHelper;
    private CategoryAdapter adapter;
    private long loggedInUserId;
    private TextView tvMonthYear;
    private TextView tvMonthlyBudgetStatus;
    private ProgressBar monthlyBudgetProgressBar;
    private TextView tvMonthlyBudgetRemaining;
    private static final int EXPENSE_ACTIVITY_REQUEST_CODE = 1;
    private String selectedMonthYYYYMM; // Biến lưu trữ tháng được chọn
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_management);
        setupToolbar();
        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        rvCategories = findViewById(R.id.rvCategories);
        btnAddCategoryText = findViewById(R.id.btnAddCategoryText);
        tvMonthYear = findViewById(R.id.tvMonthYear);
        tvMonthlyBudgetStatus = findViewById(R.id.tvMonthlyBudgetStatus);
        tvMonthlyBudgetRemaining = findViewById(R.id.tvMonthlyBudgetRemaining);
        monthlyBudgetProgressBar = findViewById(R.id.monthlyBudgetProgressBar);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));

        // 1. Khởi tạo tháng được chọn là tháng hiện tại
        selectedMonthYYYYMM = getCurrentMonthYYYYMM();

        loadCategories();

        CardView cardMonthlyBudget = findViewById(R.id.cardMonthlyBudget);
        // 2. Thiết lập click listener để chọn tháng khác
        cardMonthlyBudget.setOnClickListener(v -> showMonthSelectorDialog());

        btnAddCategoryText.setOnClickListener(v -> showAddEditDialog(null));
        setupBottomNavigation();
    }
    private void setupBottomNavigation() {
        setupBottomNavigation(R.id.nav_budget);
    }
    /*@Override
    protected void updateBottomNavigationSelection() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_budget);
        }
    }*/
    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void loadCategories() {
        // ... (Logic tải và khởi tạo Category)
        if (loggedInUserId == -1) {
            Toast.makeText(this, "Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
            // Chuyển hướng người dùng về màn hình đăng nhập hoặc Activity chính
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return; // Dừng Activity hiện tại
        }

        // Nếu loggedInUserId hợp lệ:
        tvMonthYear.setText(selectedMonthYYYYMM);

        List<Category> categories = databaseHelper.getAllCategoriesByUserId(loggedInUserId,selectedMonthYYYYMM);

        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        String initKey = "INITIAL_CATEGORIES_INSERTED_" + loggedInUserId+ "_" + selectedMonthYYYYMM;
        boolean isInitialized = sharedPref.getBoolean(initKey, false);

        if (categories.isEmpty() && !isInitialized) {
            insertInitialCategories();
            sharedPref.edit().putBoolean(initKey, true).apply();
            categories = databaseHelper.getAllCategoriesByUserId(loggedInUserId, selectedMonthYYYYMM);
        }

        // --- Logic Tính toán Budget và Spent cho Adapter DÙNG THÁNG ĐANG CHỌN ---
        String monthToLoad = selectedMonthYYYYMM;
        List<CategoryDisplayItem> displayList = new ArrayList<>();

        for (Category category : categories) {
            // Lấy Budget và Spent cho từng danh mục
            double budget = databaseHelper.getBudgetAmount(loggedInUserId, category.getName(), monthToLoad);
            double spent = databaseHelper.getTotalSpentAmount(loggedInUserId, category.getName(), monthToLoad);

            CategoryDisplayItem item = new CategoryDisplayItem(category, budget, spent);
            displayList.add(item);
        }

        // Cập nhật Adapter
        if (adapter == null) {
            adapter = new CategoryAdapter(this, displayList, this);
            rvCategories.setAdapter(adapter);
        } else {
            // Đã kiểm tra: updateData trong Adapter gọi notifyDataSetChanged()
            adapter.updateData(displayList);
        }

        // Cập nhật Box tổng Ngân sách/Chi tiêu
        updateMonthlyBudgetBox();
    }

    private void insertInitialCategories() {
        String[] defaultCategories = getResources().getStringArray(R.array.expense_categories);
        String currentMonth = selectedMonthYYYYMM; // Lấy tháng hiện tại được chọn
        for (String name : defaultCategories) {
            // TRUYỀN THÁNG VÀO CONSTRUCTOR MỚI
            databaseHelper.addCategory(new Category(loggedInUserId, name, currentMonth));
        }
    }

    private void showAddEditDialog(final Category categoryToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_category, null);
        builder.setView(dialogView);

        final EditText etCategoryName = dialogView.findViewById(R.id.etCategoryName);
        final EditText etBudgetAmount = dialogView.findViewById(R.id.etBudgetAmount);


        final String monthToEdit = selectedMonthYYYYMM;

        if (categoryToEdit != null) {
            builder.setTitle("Edit Category");
            etCategoryName.setText(categoryToEdit.getName());
            double currentBudget = databaseHelper.getBudgetAmount(loggedInUserId, categoryToEdit.getName(), monthToEdit);

            if (currentBudget > 0) {
                String budgetDisplay = (currentBudget == (long) currentBudget) ? String.valueOf((long) currentBudget) : String.valueOf(currentBudget);
                etBudgetAmount.setText(budgetDisplay);
            }

        } else {
            builder.setTitle("Add New Category");
        }

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etCategoryName.getText().toString().trim();
            String budgetStr = etBudgetAmount.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Category name cannot be empty.", Toast.LENGTH_SHORT).show();
                return;
            }

            double budgetAmount = 0.0;
            if (!TextUtils.isEmpty(budgetStr)) {
                try {
                    budgetAmount = Double.parseDouble(budgetStr);
                    if (budgetAmount < 0) {
                        Toast.makeText(this, "Budget amount cannot be negative.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid budget amount format.", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            boolean success = false;
            String toastMessage = "";
            String categoryNameForBudget = name;

            if (categoryToEdit != null) {
                try {
                    String oldCategoryName = categoryToEdit.getName();
                    categoryToEdit.setName(name);
                    categoryToEdit.setMonth(monthToEdit);
                    int rowsAffected = databaseHelper.updateCategory(categoryToEdit);

                    // Cập nhật/Thêm ngân sách mới (cho tên danh mục mới)
                    models.Budget budget = new models.Budget(loggedInUserId, categoryNameForBudget, budgetAmount, monthToEdit);
                    databaseHelper.setBudget(budget); // setBudget sẽ INSERT hoặc REPLACE

                    if (rowsAffected > 0 || !name.equals(oldCategoryName) || budgetAmount >= 0) {
                        toastMessage = "Category and Budget **updated** successfully!";
                        success = true;
                    } else {
                        toastMessage = "Update failed! Category name might already exist.";
                    }
                } catch (Exception e) {
                    toastMessage = "Update failed due to a database error.";
                }
            } else {
                // --- ADD logic ---
                Category newCategory = new Category(loggedInUserId, name, monthToEdit);
                long newId = databaseHelper.addCategory(new Category(loggedInUserId, name,monthToEdit));
                if (newId != -1) {
                    // Dùng monthToEdit
                    models.Budget budget = new models.Budget(loggedInUserId, categoryNameForBudget, budgetAmount, monthToEdit);
                    databaseHelper.setBudget(budget);

                    toastMessage = "Category and Budget **added** successfully!";
                    success = true;
                } else {
                    toastMessage = "Add failed! Category name already exists.";
                }
            }

            Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();

            if (success) {
                loadCategories();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }



    @Override
    public void onEditClick(Category category) {
        showAddEditDialog(category);
    }

    @Override
    public void onDeleteClick(Category category) {
        // Lấy ID và Month của category để xóa chính xác theo tháng
        final String monthToDelete = selectedMonthYYYYMM;
        final long categoryId = category.getId();
        final String categoryName = category.getName();

        new AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage("Are you sure you want to delete '" + category.getName() + "' for the month of " + monthToDelete + "? All associated expenses will become uncategorized or require manual update.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    try {
                        // ✅ SỬA LỖI: Dùng phương thức deleteCategoryFully thay vì deleteCategory
                        // deleteCategoryFully sẽ xóa:
                        // 1. Category từ bảng CATEGORIES
                        // 2. Budget liên quan từ bảng BUDGETS
                        int rowsAffected = databaseHelper.deleteCategoryFully(
                                categoryId,           // Category ID
                                loggedInUserId,       // User ID
                                categoryName,         // Category Name
                                monthToDelete         // Month
                        );

                        if (rowsAffected > 0) {
                            Toast.makeText(this, "'" + categoryName + "' deleted successfully for this month.", Toast.LENGTH_SHORT).show();
                            loadCategories(); // Refresh RecyclerView
                        } else {
                            Toast.makeText(this, "Failed to delete category. Please try again.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error deleting category: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        android.util.Log.e("DeleteCategory", "Error: " + e.getMessage());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getCurrentMonthYYYYMM() {
        return new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EXPENSE_ACTIVITY_REQUEST_CODE && resultCode == RESULT_OK) {
            loadCategories();
        }
    }

    private void updateMonthlyBudgetBox() {

        String monthToDisplay = selectedMonthYYYYMM;

        // Declare SimpleDateFormat variable
        SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        // 1. Format the current month for display (e.g., "November 2025")
        String currentMonthDisplay;
        try {
            Date date = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(monthToDisplay);
            currentMonthDisplay = displayFormat.format(date);
        } catch (java.text.ParseException e) {
            currentMonthDisplay = monthToDisplay;
        }

        // 2. Get data from DatabaseHelper using monthToDisplay
        double totalBudget = databaseHelper.getTotalMonthlyBudget(loggedInUserId, monthToDisplay);
        double totalSpent = databaseHelper.getTotalMonthlySpending(loggedInUserId, monthToDisplay);

        // 3. Calculate remaining amount
        double remaining = totalBudget - totalSpent;

        // 4. Update TextViews

        // ✅ SỬ DỤNG FormatUtils.formatVnd ĐỂ ĐỊNH DẠNG SỐ TIỀN
        String formattedTotalSpent = utils.FormatUtils.formatVnd(totalSpent);
        String formattedTotalBudget = utils.FormatUtils.formatVnd(totalBudget);
        String formattedRemaining = utils.FormatUtils.formatVnd(remaining);


        tvMonthYear.setText("Current Month: " + currentMonthDisplay);

        // Cập nhật tvMonthlyBudgetStatus
        tvMonthlyBudgetStatus.setText(
                String.format("Total Spent: %s / Total Budget: %s", formattedTotalSpent, formattedTotalBudget)
        );

        // Cập nhật tvMonthlyBudgetRemaining
        tvMonthlyBudgetRemaining.setText(String.format("Remaining: %s", formattedRemaining));

        // Change text color based on remaining amount
        if (remaining < 0) {
            // Over budget - red color
            tvMonthlyBudgetRemaining.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        } else if (remaining < totalBudget * 0.2) {
            // Less than 20% remaining - orange warning
            tvMonthlyBudgetRemaining.setTextColor(ContextCompat.getColor(this, android.R.color.holo_orange_dark));
        } else {
            // Good amount remaining - green
            tvMonthlyBudgetRemaining.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
        }

        // 5. Update ProgressBar
        int progress = 0;
        if (totalBudget > 0) {
            progress = (int) ((totalSpent / totalBudget) * 100);
            if (progress > 100) {
                progress = 100;
            }
        }
        monthlyBudgetProgressBar.setProgress(progress);

        // 6. Change progress bar color
        if (totalSpent > totalBudget && totalBudget > 0) {
            monthlyBudgetProgressBar.setProgressTintList(
                    ContextCompat.getColorStateList(this, android.R.color.holo_red_light));
        } else {
            monthlyBudgetProgressBar.setProgressTintList(
                    ContextCompat.getColorStateList(this, android.R.color.holo_green_light));
        }
    }

    private void showMonthSelectorDialog() {
        try {
            Date date = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(selectedMonthYYYYMM);
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.setTime(date);

            int year = calendar.get(java.util.Calendar.YEAR);
            int month = calendar.get(java.util.Calendar.MONTH);

            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, dayOfMonth) -> {
                        // Cập nhật selectedMonthYYYYMM và tải lại danh mục
                        java.util.Calendar newCalendar = java.util.Calendar.getInstance();
                        newCalendar.set(java.util.Calendar.YEAR, selectedYear);
                        newCalendar.set(java.util.Calendar.MONTH, selectedMonth);
                        newCalendar.set(java.util.Calendar.DAY_OF_MONTH, 1);

                        SimpleDateFormat newFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
                        selectedMonthYYYYMM = newFormat.format(newCalendar.getTime());
                        Toast.makeText(this, "Month updated to: " + selectedMonthYYYYMM, Toast.LENGTH_LONG).show();
                        loadCategories(); // Tải lại dữ liệu cho tháng mới
                    },
                    year,
                    month,
                    1
            );
            datePickerDialog.show();
        } catch (java.text.ParseException e) {
            Toast.makeText(this, "Error parsing current month.", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Bổ sung dòng này để đảm bảo dữ liệu (bao gồm cả Budget và Spent) được tải lại
        // mỗi khi Activity này trở lại trạng thái hiển thị (foreground)
        loadCategories();
    }

}