package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Context;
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
import java.text.ParseException;

import com.example.cem1.DatabaseHelper;
import models.RecurringExpense;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddEditRecurringActivity extends BaseActivity {

    private TextView tvHeader, tvStartDate,tvEndDate;
    private EditText etAmount, etDescription;
    private Spinner spinnerCategory, spinnerCycle;
    private Button btnSave,btnCancel;

    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private long expenseId = -1; // -1 cho chế độ ADD, ID thực cho chế độ EDIT
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    // Chu kỳ lặp cố định
    private final String[] RECURRENCE_CYCLES = {"Monthly", "Weekly", "Daily", "Yearly"};
    private static final String DEFAULT_END_DATE_TEXT = "Select Date";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_recurring);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        // Khởi tạo Views
        tvHeader = findViewById(R.id.tvAddEditHeader);
        etAmount = findViewById(R.id.etAmount);
        etDescription = findViewById(R.id.etDescription);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate); // <-- Khởi tạo
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerCycle = findViewById(R.id.spinnerCycle);
        btnSave = findViewById(R.id.btnSaveRecurring);
        btnCancel = findViewById(R.id.btnCancel);
        // Thiết lập Spinner
        setupSpinners();

        // Thiết lập Ngày
        tvStartDate.setOnClickListener(v -> showDatePickerDialog(tvStartDate));
        tvEndDate.setOnClickListener(v -> showDatePickerDialog(tvEndDate)); // <-- Thêm Listener cho End Date
        // Kiểm tra chế độ EDIT
        if (getIntent().hasExtra("EXPENSE_ID")) {
            expenseId = getIntent().getLongExtra("EXPENSE_ID", -1);
            loadExpenseData(expenseId);
        } else {
            // Chế độ ADD: Thiết lập ngày mặc định là hôm nay
            tvStartDate.setText(dateFormat.format(new Date()));
            tvEndDate.setText(DEFAULT_END_DATE_TEXT);
        }

        // Sự kiện Lưu
        btnSave.setOnClickListener(v -> saveRecurringExpense());
        btnCancel.setOnClickListener(v -> {
            // Đóng Activity hiện tại và quay về màn hình trước đó
            finish();
        });
    }

    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            finish();
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSpinners() {
        Calendar calendar = Calendar.getInstance();
        String currentMonthYYYYMM = new SimpleDateFormat("yyyy-MM", Locale.US).format(calendar.getTime());
        List<String> categoryNames = databaseHelper.getCategoryNamesByUserId(loggedInUserId, currentMonthYYYYMM);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categoryNames);
        spinnerCategory.setAdapter(categoryAdapter);

        // Thiết lập chu kỳ lặp
        ArrayAdapter<String> cycleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, RECURRENCE_CYCLES);
        spinnerCycle.setAdapter(cycleAdapter);
    }
    // THÊM: Hàm kiểm tra tính hợp lệ của ngày kết thúc
    private boolean isDateValid(String startDateStr, String endDateStr) {
        try {
            Date startDate = dateFormat.parse(startDateStr);
            Date endDate = dateFormat.parse(endDateStr);
            return !endDate.before(startDate);
        } catch (ParseException e) {
            return false;
        }
    }
    private void showDatePickerDialog(final TextView dateTextView) {
        Calendar calendar = Calendar.getInstance();

        // SỬA ĐỔI: Lấy ngày hiển thị mặc định từ TextView được truyền vào (dateTextView)
        try {
            String currentText = dateTextView.getText().toString();
            // Kiểm tra xem TextView có đang hiển thị DEFAULT_END_DATE_TEXT không
            if (!currentText.equals(DEFAULT_END_DATE_TEXT)) {
                Date currentSelectedDate = dateFormat.parse(currentText);
                calendar.setTime(currentSelectedDate);
            }
        } catch (Exception ignored) {
            // Nếu không parse được hoặc là ngày mặc định, dùng ngày hiện tại
        }

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    // SỬA ĐỔI: Gán ngày đã chọn vào TextView được truyền vào (dateTextView)
                    dateTextView.setText(dateFormat.format(selectedDate.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void loadExpenseData(long id) {
        tvHeader.setText("Edit Recurring Expense");
        btnSave.setText("Edit");

        // Lấy RecurringExpense từ database
        RecurringExpense expense = databaseHelper.getRecurringExpenseById(id);

        if (expense != null) {
            etAmount.setText(String.valueOf((int) expense.getAmount()));
            etDescription.setText(expense.getDescription());
            tvStartDate.setText(expense.getStartDate());

            // 💡 THÊM MỚI: Xử lý và hiển thị End Date
            String endDate = expense.getEndDate();
            if (endDate != null && !endDate.isEmpty()) {
                tvEndDate.setText(endDate);
            } else {
                tvEndDate.setText("Select Date"); // Đặt giá trị mặc định nếu End Date chưa được lưu
            }

            // Chọn Category
            ArrayAdapter categoryAdapter = (ArrayAdapter) spinnerCategory.getAdapter();
            if (categoryAdapter != null) {
                int position = categoryAdapter.getPosition(expense.getCategoryName());
                spinnerCategory.setSelection(position);
            }

            // Chọn Cycle
            ArrayAdapter cycleAdapter = (ArrayAdapter) spinnerCycle.getAdapter();
            if (cycleAdapter != null) {
                int position = cycleAdapter.getPosition(expense.getRecurrenceCycle());
                spinnerCycle.setSelection(position);
            }
        } else {
            Toast.makeText(this, "Error: Expense not found.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * Thực hiện lưu/cập nhật chi tiêu định kỳ
     */
    private void saveRecurringExpense() {
        String amountStr = etAmount.getText().toString();
        String description = etDescription.getText().toString().trim();
        String categoryName = spinnerCategory.getSelectedItem().toString();
        String startDate = tvStartDate.getText().toString();
        String endDate = tvEndDate.getText().toString();
        String cycle = spinnerCycle.getSelectedItem().toString();

        if (!endDate.equals(DEFAULT_END_DATE_TEXT) && !isDateValid(startDate, endDate)) {
            Toast.makeText(this, "End Date must be the same as or after the Start Date.", Toast.LENGTH_LONG).show();
            return;
        }
        if (TextUtils.isEmpty(description) || description.length() > 50) {
            Toast.makeText(this, "Description cannot be empty or too long.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (startDate.equals("Select Date")) {
            Toast.makeText(this, "Please select a Start Date.", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        String finalEndDate = endDate.equals(DEFAULT_END_DATE_TEXT) ? null : endDate;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount.", Toast.LENGTH_SHORT).show();
            return;
        }



        if (finalEndDate != null) {
            try {
                Date start = dateFormat.parse(startDate);
                Date end = dateFormat.parse(finalEndDate);

                if (end.before(start)) {
                    Toast.makeText(this, "End Date must be after Start Date.", Toast.LENGTH_LONG).show();
                    return;
                }
            } catch (java.text.ParseException e) {
                Toast.makeText(this, "Date format error.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // 3. Thực hiện lưu/cập nhật
        if (expenseId == -1) {
            // ADD mode
            // Cập nhật constructor để nhận finalEndDate
            RecurringExpense newRec = new RecurringExpense(loggedInUserId, amount, categoryName,
                    description, startDate, finalEndDate, cycle, null); // <-- TRUYỀN finalEndDate

            // databaseHelper.addRecurringExpense() sẽ tự động tạo khoản chi đầu tiên
            long newId = databaseHelper.addRecurringExpense(newRec);
            if (newId != -1) {
                Toast.makeText(this, "Recurring expense added. Initial expense created and deducted from the budget of the starting month.", Toast.LENGTH_LONG).show();
            }

        } else {
            // EDIT mode
            RecurringExpense existingRec = databaseHelper.getRecurringExpenseById(expenseId);
            if (existingRec != null) {
                String oldStartDate = existingRec.getStartDate();
                String oldCycle = existingRec.getRecurrenceCycle(); // <--- LẤY CHU KỲ CŨ
                existingRec.setAmount(amount);
                existingRec.setDescription(description);
                existingRec.setCategoryName(categoryName);
                existingRec.setStartDate(startDate);
                existingRec.setEndDate(finalEndDate); // <-- THÊM SETTER CHO END DATE
                existingRec.setRecurrenceCycle(cycle);
                existingRec.setRecurrenceCycle(cycle);

                if (!oldStartDate.equals(startDate) || !oldCycle.equals(cycle) ) { // <--- ĐÃ SỬA THÊM ĐIỀU KIỆN CYCLE
                    // 1. Xóa tất cả các chi tiêu đã được tạo từ khoản định kỳ này
                    databaseHelper.deleteExpensesByRecurringId(expenseId);

                    // 2. Gán null để buộc DatabaseHelper.processRecurringExpenses() sử dụng Start Date mới
                    existingRec.setLastProcessedDate(null);
                }
// THÊM LOGIC NÀY: Nếu Start Date bị thay đổi, đặt LastProcessedDate về null
                if (!oldStartDate.equals(startDate)) {
                    // Gán null để buộc DatabaseHelper.processRecurringExpenses() sử dụng Start Date mới
                    existingRec.setLastProcessedDate(null);
                }
                // KHÔNG CẬP NHẬT LastProcessedDate ở đây
                databaseHelper.updateRecurringExpense(existingRec);
                Toast.makeText(this, "Recurring expense updated.", Toast.LENGTH_SHORT).show();
            }
        }

        // Trả kết quả về RecurringExpenseActivity để nó biết tải lại danh sách
        setResult(RESULT_OK);
        finish();
    }

}
