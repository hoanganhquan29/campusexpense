package com.example.cem1;

import androidx.core.content.ContextCompat;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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

public class CategoryManagementActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryActionListener {

    private RecyclerView rvCategories;
    private FloatingActionButton fabAddCategory;
    private DatabaseHelper databaseHelper;
    private CategoryAdapter adapter;
    private long loggedInUserId;
    private TextView tvMonthYear;
    private TextView tvMonthlyBudgetStatus;
    private ProgressBar monthlyBudgetProgressBar;
    private static final int EXPENSE_ACTIVITY_REQUEST_CODE = 1;
    private String selectedMonthYYYYMM; // Biến lưu trữ tháng được chọn

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_management);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        rvCategories = findViewById(R.id.rvCategories);
        fabAddCategory = findViewById(R.id.fabAddCategory);
        tvMonthYear = findViewById(R.id.tvMonthYear);
        tvMonthlyBudgetStatus = findViewById(R.id.tvMonthlyBudgetStatus);
        monthlyBudgetProgressBar = findViewById(R.id.monthlyBudgetProgressBar);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));

        // 1. Khởi tạo tháng được chọn là tháng hiện tại
        selectedMonthYYYYMM = getCurrentMonthYYYYMM();

        loadCategories();

        CardView cardMonthlyBudget = findViewById(R.id.cardMonthlyBudget);
        // 2. Thiết lập click listener để chọn tháng khác
        cardMonthlyBudget.setOnClickListener(v -> showMonthSelectorDialog());

        fabAddCategory.setOnClickListener(v -> showAddEditDialog(null));
    }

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

        // Lấy tháng đang được chọn để tra cứu và lưu trữ ngân sách
        final String monthToEdit = selectedMonthYYYYMM;

        if (categoryToEdit != null) {
            builder.setTitle("Edit Category");
            etCategoryName.setText(categoryToEdit.getName());

            // RETRIEVE CURRENT BUDGET FOR THIS CATEGORY/MONTH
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

    // ... (CategoryAdapter.OnCategoryActionListener implementation)

    @Override
    public void onEditClick(Category category) {
        showAddEditDialog(category);
    }

    @Override
    public void onDeleteClick(Category category) {
        // Lấy ID và Month của category để hiển thị và xóa chính xác theo tháng
        final String monthToDelete = selectedMonthYYYYMM; // Lấy tháng đang được chọn

        new AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage("Are you sure you want to delete '" + category.getName() + "' for the month of " + monthToDelete + "? All associated expenses will become uncategorized or require manual update.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // SỬA LỖI: Truyền selectedMonthYYYYMM vào phương thức deleteCategory
                    databaseHelper.deleteCategory(category.getId(), monthToDelete);
                    Toast.makeText(this, "'" + category.getName() + "' deleted for this month.", Toast.LENGTH_SHORT).show();
                    loadCategories(); // Refresh RecyclerView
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

        // Khai báo biến SimpleDateFormat bị thiếu (đã sửa lỗi biên dịch trước đó)
        SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        // 1. Định dạng tháng hiện tại cho hiển thị (ví dụ: "November 2025")
        String currentMonthDisplay;
        try {
            Date date = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(monthToDisplay);
            currentMonthDisplay = displayFormat.format(date);
        } catch (java.text.ParseException e) {
            currentMonthDisplay = monthToDisplay;
        }

        // 2. Lấy dữ liệu từ DatabaseHelper DÙNG monthToDisplay
        double totalBudget = databaseHelper.getTotalMonthlyBudget(loggedInUserId, monthToDisplay); // <--- ĐÃ SỬA
        double totalSpent = databaseHelper.getTotalMonthlySpending(loggedInUserId, monthToDisplay); // <--- ĐÃ SỬA

        // 3. Cập nhật Text
        tvMonthYear.setText("Current Month: " + currentMonthDisplay);
        tvMonthlyBudgetStatus.setText(String.format("Total Spent: %.0f VND / Total Budget: %.0f VND", totalSpent, totalBudget));

        // 4. Cập nhật ProgressBar
        int progress = 0;
        if (totalBudget > 0) {
            progress = (int) ((totalSpent / totalBudget) * 100);
            if (progress > 100) {
                progress = 100;
            }
        }
        monthlyBudgetProgressBar.setProgress(progress);

        // 5. Thay đổi màu thanh tiến trình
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