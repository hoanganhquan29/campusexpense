package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

// Lỗi cũ: Import 'models.Expense;' là không chuẩn, tôi giả định cấu trúc chính xác là com.example.cem1.models.Expense
import models.Expense;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText etDescription, etAmount;
    private Spinner spinnerCategory;
    private TextView tvDate;
    private Button btnSaveExpense, btnCancel; // Thêm btnCancel

    // NOTE: tvTitle không cần là biến thành viên nếu chỉ dùng để hiển thị
    // private TextView tvTitle;

    private DatabaseHelper databaseHelper;
    private long loggedInUserId;

    // Calendar instance để quản lý ngày tháng
    final Calendar myCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        databaseHelper = new DatabaseHelper(this);
        loadUserId(); // Load the currently logged-in user ID

        // --- ÁNH XẠ VIEW IDs (ĐÃ KIỂM TRA VỚI XML) ---

        // 1. Tiêu đề (tvTitle) - Không cần biến thành viên
        TextView tvTitle = findViewById(R.id.tvTitle);

        // 2. Các trường nhập liệu (etDescription, etAmount)
        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);

        // 3. Spinner và Date
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvDate = findViewById(R.id.tvDate);

        // 4. Các nút (btnSaveExpense, btnCancel)
        btnSaveExpense = findViewById(R.id.btnSaveExpense);
        btnCancel = findViewById(R.id.btnCancel);

        // --- THIẾT LẬP LOGIC ---
        setupCategorySpinner();
        setupDatePicker();
        updateLabel();

        btnSaveExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveExpense();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Quay lại màn hình trước
            }
        });
    }

    private void loadUserId() {
        // Sử dụng constants từ LoginActivity
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);

        if (loggedInUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID người dùng. Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupCategorySpinner() {
        // OLD: String[] categories = getResources().getStringArray(R.array.expense_categories);
        // NEW:
        // 1. Lấy tháng hiện tại từ ngày đang được chọn (myCalendar)
        String myFormatMonth = "yyyy-MM";
        // Sử dụng SimpleDateFormat để trích xuất YYYY-MM từ myCalendar
        SimpleDateFormat sdfMonth = new SimpleDateFormat(myFormatMonth, Locale.US);
        String selectedMonthYYYYMM = sdfMonth.format(myCalendar.getTime());
        List<String> categoryNames = databaseHelper.getCategoryNamesByUserId(loggedInUserId,selectedMonthYYYYMM);

        // Convert List<String> to String[]
        String[] categories = categoryNames.toArray(new String[0]);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(android.widget.DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
                // BỔ SUNG: Tải lại Spinner để hiển thị categories của tháng mới
                setupCategorySpinner();
            }
        };

        tvDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(AddExpenseActivity.this, date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
    }

    private void updateLabel() {
        String myFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        tvDate.setText(sdf.format(myCalendar.getTime()));
    }

    private void saveExpense() {
        String description = etDescription.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = tvDate.getText().toString();

        if (description.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mô tả và số tiền.", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(this, "Số tiền phải lớn hơn không.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo đối tượng Expense (Giả định Expense.java đã tồn tại)
        Expense newExpense = new Expense(loggedInUserId, description, amount, category, date);

        // Gọi phương thức thêm chi tiêu
        // CẦN PHẢI CÓ databaseHelper.addExpense(Expense) trong DatabaseHelper.java
        long result = databaseHelper.addExpense(newExpense);
        if (result > 0) { // Kiểm tra nếu thêm vào DB thành công
            Toast.makeText(this, "Chi tiêu đã được thêm thành công!", Toast.LENGTH_SHORT).show();

            // >>> BỔ SUNG 3 DÒNG SAU <<<
            setResult(RESULT_OK); // Đặt kết quả thành công cho Activity gọi
            finish();             // Đóng AddExpenseActivity, quay lại ExpenseListActivity
        } else {
            Toast.makeText(this, "Lỗi khi lưu chi tiêu vào database.", Toast.LENGTH_SHORT).show();
        }
        /* Tạm thời bỏ qua phần DB để đảm bảo Activity compile được */

        Toast.makeText(this, "Dữ liệu hợp lệ: " + description + " - " + amount, Toast.LENGTH_SHORT).show();
        // finish();
    }
}