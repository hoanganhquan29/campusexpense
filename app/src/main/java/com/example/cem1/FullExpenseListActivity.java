package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import adapters.ExpenseAdapter; // Sử dụng lại ExpenseAdapter cũ (hoặc GroupedExpenseAdapter nếu bạn muốn)
import models.Expense;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FullExpenseListActivity extends AppCompatActivity implements ExpenseAdapter.OnItemEditListener {

    private RecyclerView rvFullExpenses;
    private TextView tvHeaderTitle;
    private DatabaseHelper databaseHelper;
    private ExpenseAdapter expenseAdapter;
    private long loggedInUserId;
    private String monthFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 🚨 Cần tạo layout mới: activity_full_expense_list.xml
        setContentView(R.layout.activity_full_expense_list);

        databaseHelper = new DatabaseHelper(this);
        loadUserId(); // Tải ID người dùng đã đăng nhập

        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        rvFullExpenses = findViewById(R.id.rvFullExpenses);

        // 1. Lấy tham số tháng từ Intent
        monthFilter = getIntent().getStringExtra("MONTH_YEAR_FILTER");

        if (monthFilter == null) {
            Toast.makeText(this, "Month filter missing.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvHeaderTitle.setText(String.format("Expenses for %s", monthFilter));

        // 2. Setup RecyclerView
        rvFullExpenses.setLayoutManager(new LinearLayoutManager(this));

        // Sử dụng ExpenseAdapter cũ (chỉ hiển thị Item chi tiêu, không có Header/SeeMore)
        expenseAdapter = new ExpenseAdapter(this, new ArrayList<>(), this);
        rvFullExpenses.setAdapter(expenseAdapter);

        // 3. Tải dữ liệu đã lọc
        loadFilteredExpenses();
    }

    // 4. Logic tải dữ liệu đã lọc
    private void loadFilteredExpenses() {
        // Chuyển đổi tên tháng hiển thị (vd: "October 2025") thành key DB (vd: "2025-10")
        String dbMonthKey = convertMonthToDbKey(monthFilter);

        if (dbMonthKey == null) {
            Toast.makeText(this, "Invalid month format.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy dữ liệu từ DatabaseHelper
        List<Expense> monthlyExpenses = databaseHelper.getExpensesByMonth(loggedInUserId, dbMonthKey);

        // Cập nhật Adapter
        expenseAdapter.updateData(monthlyExpenses);

        if (monthlyExpenses.isEmpty()) {
            Toast.makeText(this, "No expenses found for this month.", Toast.LENGTH_LONG).show();
        }
    }

    // 5. Helper method để chuyển đổi định dạng tháng
    private String convertMonthToDbKey(String displayMonth) {
        // Loại bỏ phần "This Month ( )" nếu có
        if (displayMonth.startsWith("This Month (")) {
            displayMonth = displayMonth.substring(
                    displayMonth.indexOf("(") + 1,
                    displayMonth.indexOf(")")
            );
        }

        try {
            // Định dạng đầu vào (MMMM yyyy)
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);
            // Định dạng đầu ra (yyyy-MM)
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM", Locale.US);

            Date date = displayFormat.parse(displayMonth);
            return dbFormat.format(date);
        } catch (Exception e) {
            return null;
        }
    }

    // 6. Triển khai Listener (để có thể Chỉnh sửa/Xóa từ màn hình này)
    @Override
    public void onEditClick(Expense expense) {
        // Logic điều hướng đến màn hình Edit Expense (tương tự như trong ExpenseListActivity)
        Intent intent = new Intent(FullExpenseListActivity.this, EditExpenseActivity.class); // Cần có EditExpenseActivity
        intent.putExtra("EXPENSE_ID", expense.getId());
        // ... (truyền các extra khác)
        startActivityForResult(intent, 1);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        // Logic xóa và tải lại danh sách
        databaseHelper.deleteExpense(expense.getId());
        loadFilteredExpenses(); // Tải lại dữ liệu sau khi xóa
        Toast.makeText(this, "Expense deleted successfully!", Toast.LENGTH_SHORT).show();
    }

    // 7. Tải lại danh sách sau khi chỉnh sửa/xóa thành công
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadFilteredExpenses();
        }
    }

    // 8. Tải ID người dùng (Tương tự như trong ExpenseListActivity)
    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            // Quay về Login nếu không tìm thấy ID
            finish();
        }
    }
}