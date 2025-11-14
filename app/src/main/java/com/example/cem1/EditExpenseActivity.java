package com.example.cem1;
import com.example.cem1.LoginActivity; // Cần import LoginActivity
import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import models.Expense; // Assuming class Expense exists
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EditExpenseActivity extends AppCompatActivity {

    private EditText etDescription, etAmount;
    private Spinner spinnerCategory;
    private TextView tvDate;
    private Button btnSaveEdit, btnCancel;
    private TextView tvTitle;

    private Expense originalExpense;
    private DatabaseHelper databaseHelper;
    private long expenseIdToEdit;
    private long loggedInUserId;

    final Calendar myCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense); // Reuse the Add layout

        databaseHelper = new DatabaseHelper(this);

        // --- View IDs (Same as AddExpenseActivity) ---
        tvTitle = findViewById(R.id.tvTitle);
        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvDate = findViewById(R.id.tvDate);
        btnSaveEdit = findViewById(R.id.btnSaveExpense);
        btnCancel = findViewById(R.id.btnCancel);

        // Update Title
        tvTitle.setText("Edit Expense");

        // 1. Load User ID
        loadUserId();

        // 2. Get the ID of the Expense to edit and load the data
        Intent intent = getIntent();
        // FIX: Change the key to match ExpenseListActivity.java's putExtra key
        expenseIdToEdit = intent.getLongExtra("EXPENSE_ID", -1);

        if (expenseIdToEdit != -1) {
            loadExpenseData();
        } else {
            // FIX: Toast message translated to English as requested
            Toast.makeText(this, "Error: Cannot find expense ID.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // --- Setup Listeners ---
        btnSaveEdit.setOnClickListener(v -> saveEditExpense());
        btnCancel.setOnClickListener(v -> finish());
        setupDatePicker();
    }

    // --- Load User ID ---
    private void loadUserId() {
        // SỬA: Dùng hằng số từ LoginActivity để đảm bảo khớp với AddExpenseActivity
        SharedPreferences sharedPreferences = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        loggedInUserId = sharedPreferences.getLong(LoginActivity.PREF_USER_ID, -1);

        // Thêm kiểm tra lỗi tương tự AddExpenseActivity để dễ debug
        if (loggedInUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    // --- Load Old Expense Data ---
    private void loadExpenseData() {
        // Assuming databaseHelper.getExpenseById(long) exists
        originalExpense = databaseHelper.getExpenseById(expenseIdToEdit);

        if (originalExpense != null) {
            // Display data on UI
            etDescription.setText(originalExpense.getDescription());
            etAmount.setText(String.valueOf(originalExpense.getAmount()));
            tvDate.setText(originalExpense.getDate());

            // Setup dynamic Category Spinner
            setupCategorySpinner();

            // Select the correct Category on the Spinner
            selectSpinnerItemByValue(spinnerCategory, originalExpense.getCategory());

            // Update Calendar for DatePicker
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                myCalendar.setTime(sdf.parse(originalExpense.getDate()));
            } catch (Exception e) {
                // Ignore parsing error or log it
            }

        } else {
            // FIX: Toast message translated to English as requested
            Toast.makeText(this, "Expense not found in database.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }


    // --- DYNAMIC Category Spinner Setup (Corrected logic retained) ---
    private void setupCategorySpinner() {
        // 1. Lấy tháng hiện tại từ ngày đang được giữ trong myCalendar (dù là ngày gốc hay ngày mới chọn)
        String myFormatMonth = "yyyy-MM";
        SimpleDateFormat sdfMonth = new SimpleDateFormat(myFormatMonth, Locale.US);
        // Lấy YYYY-MM từ ngày trong Calendar
        String selectedMonthYYYYMM = sdfMonth.format(myCalendar.getTime());

        // 2. FIX LỖI: Gọi hàm DB với 2 tham số: userId và month
        List<String> categoryNames = databaseHelper.getCategoryNamesByUserId(loggedInUserId, selectedMonthYYYYMM);

        // Convert List<String> to String[]
        String[] categories = categoryNames.toArray(new String[0]);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // 3. Chọn Category hiện tại của Expense
        if (originalExpense != null) {
            String currentCategory = originalExpense.getCategory();
            int spinnerPosition = adapter.getPosition(currentCategory);
            if (spinnerPosition >= 0) {
                spinnerCategory.setSelection(spinnerPosition);
            }
        }
    }

    // --- Helper function to select Spinner item ---
    private void selectSpinnerItemByValue(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }


    // --- Save Expense Edit ---
    private void saveEditExpense() {
        String description = etDescription.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = tvDate.getText().toString();

        if (TextUtils.isEmpty(description) || TextUtils.isEmpty(amountStr) || TextUtils.isEmpty(date)) {
            // FIX: Toast message translated to English as requested
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                // FIX: Toast message translated to English as requested
                Toast.makeText(this, "Amount must be greater than zero.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            // FIX: Toast message translated to English as requested
            Toast.makeText(this, "Invalid amount format.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create the new updated Expense object
        Expense updatedExpense = new Expense(expenseIdToEdit, loggedInUserId, description, amount, category, date);

        // Call the UPDATE method
        // Assuming databaseHelper.updateExpense(Expense) exists
        int rowsAffected = databaseHelper.updateExpense(updatedExpense);

        if (rowsAffected > 0) {
            // FIX: Toast message translated to English as requested
            Toast.makeText(this, "Expense updated successfully!", Toast.LENGTH_SHORT).show();

            // IMPORTANT: Signal the calling Activity to refresh data (Budget/List)
            setResult(RESULT_OK);

            finish();
        } else {
            // FIX: Toast message translated to English as requested
            Toast.makeText(this, "Error updating expense in database.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- DatePicker Helpers (retained) ---
    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener date = (view, year, monthOfYear, dayOfMonth) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        };

        tvDate.setOnClickListener(v -> new DatePickerDialog(EditExpenseActivity.this, date, myCalendar
                .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void updateLabel() {
        String myFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        tvDate.setText(sdf.format(myCalendar.getTime()));
    }
}