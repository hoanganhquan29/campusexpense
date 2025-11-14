package com.example.cem1;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * BaseActivity chứa logic chung cho tất cả các Activity (như Toolbar, User ID).
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected DatabaseHelper databaseHelper;
    protected long loggedInUserId = -1;
    private TextView tvHelloUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(this);
        loadUserId();
    }

    // Phương thức tải ID người dùng
    protected void loadUserId() {
        // Giả định LoginActivity.PREF_NAME và LoginActivity.PREF_USER_ID là hằng số
        // Nếu không có, bạn cần khai báo lại chúng tại đây hoặc trong một file Constants
        String PREF_NAME = "MyAppPrefs"; // Thay thế bằng PREF_NAME thực tế của bạn
        String PREF_USER_ID = "loggedInUserId"; // Thay thế bằng PREF_USER_ID thực tế của bạn

        SharedPreferences sharedPref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(PREF_USER_ID, -1);

        // Bạn có thể thêm logic chuyển hướng đến Login nếu loggedInUserId == -1 tại đây
    }

    // Phương thức hiển thị tên người dùng
    protected void setupCustomToolbar() {
        // Ánh xạ TextView từ layout được include
        tvHelloUser = findViewById(R.id.tvHelloUser);

        if (tvHelloUser != null && loggedInUserId != -1) {
            String username = databaseHelper.getUsernameById(loggedInUserId);
            if (username != null) {
                // Chỉ lấy phần tên đầu tiên hoặc tên đệm
                String firstName = username.split(" ")[0];
                tvHelloUser.setText("Hello, " + firstName);
            } else {
                tvHelloUser.setText("Hello!");
            }
        }
    }
}
