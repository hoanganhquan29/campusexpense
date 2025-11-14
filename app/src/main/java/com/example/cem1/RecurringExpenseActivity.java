package com.example.cem1;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import adapters.RecurringExpenseAdapter;
import com.example.cem1.DatabaseHelper;
import models.RecurringExpense;

import java.util.List;

public class RecurringExpenseActivity extends AppCompatActivity implements RecurringExpenseAdapter.OnRecurringActionListener {

    private RecyclerView rvRecurringExpenses;
    private FloatingActionButton fabAddRecurring;
    private DatabaseHelper databaseHelper;
    private RecurringExpenseAdapter adapter;
    private long loggedInUserId;

    private static final int ADD_EDIT_RECURRING_REQUEST = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recurring_expense);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        rvRecurringExpenses = findViewById(R.id.rvRecurringExpenses);
        fabAddRecurring = findViewById(R.id.fabAddRecurring);

        rvRecurringExpenses.setLayoutManager(new LinearLayoutManager(this));

        loadRecurringExpenses();

        fabAddRecurring.setOnClickListener(v -> {
            // Mở màn hình Thêm/Sửa (chúng ta sẽ tạo màn hình này ở bước tiếp theo)
            Intent intent = new Intent(RecurringExpenseActivity.this, AddEditRecurringActivity.class);
            startActivityForResult(intent, ADD_EDIT_RECURRING_REQUEST);
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecurringExpenses(); // Tải lại dữ liệu khi quay lại màn hình
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ADD_EDIT_RECURRING_REQUEST && resultCode == RESULT_OK) {
            Toast.makeText(this, "Recurring expense saved!", Toast.LENGTH_SHORT).show();
            loadRecurringExpenses(); // Tải lại sau khi thêm/sửa thành công
        }
    }

    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void loadRecurringExpenses() {
        Log.d("RecurrenceCheck", "User ID: " + loggedInUserId);
        List<RecurringExpense> expenses = databaseHelper.getAllRecurringExpenses(loggedInUserId);
        Log.d("RecurrenceCheck", "Expenses loaded: " + expenses.size());
        if (adapter == null) {
            adapter = new RecurringExpenseAdapter(this, expenses, this);
            rvRecurringExpenses.setAdapter(adapter);
        } else {
            adapter.updateData(expenses);
        }
    }

    // --- OnRecurringActionListener Implementation ---

    @Override
    public void onEditClick(RecurringExpense expense) {
        // Logic cho Edit (giống như trong onEditRecurringClicked)
        Intent intent = new Intent(this, AddEditRecurringActivity.class);
        // Truyền ID để chuyển sang chế độ EDIT
        intent.putExtra("EXPENSE_ID", expense.getId());
        // Sử dụng startActivityForResult để tải lại danh sách sau khi chỉnh sửa xong
        startActivityForResult(intent, ADD_EDIT_RECURRING_REQUEST);
    }

    @Override
    public void onDeleteClick(RecurringExpense expense) {
        // Logic cho Delete (sử dụng thông báo chi tiết hơn từ onDeleteRecurringClicked)
        new AlertDialog.Builder(this)
                .setTitle("Delete Recurring Expense")
                // THÔNG BÁO QUAN TRỌNG: Việc xóa cài đặt định kỳ sẽ KHÔNG xóa các chi tiêu đã được tạo trước đó.
                .setMessage("Are you sure you want to delete this recurring expense setup? Note: This will not delete previously created expenses.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Thực hiện xóa khỏi database
                    databaseHelper.deleteRecurringExpense(expense.getId());
                    Toast.makeText(this, "Setup deleted.", Toast.LENGTH_SHORT).show();
                    // Tải lại danh sách sau khi xóa thành công
                    loadRecurringExpenses();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    // --- Bottom Navigation Setup ---
    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_recurring);

        // Set the 'Recurring' tab as selected
        bottomNavigationView.setSelectedItemId(R.id.nav_recurring);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_expense) {
                startActivity(new Intent(this, ExpenseListActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(this, BudgetOverviewActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_recurring) {
                return true;
            }
            return false;
        });
    }
}
