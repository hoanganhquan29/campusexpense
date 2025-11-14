package com.example.cem1;



import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import adapters.BudgetInputAdapter;
import models.Budget;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetSettingActivity extends AppCompatActivity {

    private RecyclerView rvBudgetInput;
    private Button btnSaveBudgets;
    private TextView tvCurrentMonth;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private String currentMonthYear; // Stores YYYY-MM
    private BudgetInputAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_setting);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        rvBudgetInput = findViewById(R.id.rvBudgetInput);
        btnSaveBudgets = findViewById(R.id.btnSaveBudgets);
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth);

        // Get current month in YYYY-MM format
        SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        currentMonthYear = dbDateFormat.format(Calendar.getInstance().getTime());

        // Display current month in a readable format
        SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);
        tvCurrentMonth.setText("Budgeting for: " + displayFormat.format(Calendar.getInstance().getTime()));

        loadBudgetsAndSetupRecyclerView();

        btnSaveBudgets.setOnClickListener(v -> saveBudgets());
    }

    private void loadUserId() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        loggedInUserId = sharedPref.getLong(LoginActivity.PREF_USER_ID, -1);
        if (loggedInUserId == -1) {
            Toast.makeText(this, "User not logged in. Redirecting to Login.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadBudgetsAndSetupRecyclerView() {
        List<String> categories = databaseHelper.getCategoryNamesByUserId(loggedInUserId, currentMonthYear);
        HashMap<String, Double> initialBudgets = new HashMap<>();

        // Load existing budgets for the current month
        for (String category : categories) {
            double amount = databaseHelper.getBudgetAmount(loggedInUserId, category, currentMonthYear);
            initialBudgets.put(category, amount);
        }

        // Setup RecyclerView
        adapter = new BudgetInputAdapter(this, categories, initialBudgets);
        rvBudgetInput.setLayoutManager(new LinearLayoutManager(this));
        rvBudgetInput.setAdapter(adapter);
    }

    private void saveBudgets() {
        HashMap<String, Double> budgetsToSave = adapter.getBudgetValues();
        int savedCount = 0;

        for (Map.Entry<String, Double> entry : budgetsToSave.entrySet()) {
            String category = entry.getKey();
            double amount = entry.getValue();

            // Only save/update if the amount is greater than 0
            if (amount > 0) {
                Budget budget = new Budget(loggedInUserId, category, amount, currentMonthYear);
                databaseHelper.setBudget(budget);
                savedCount++;
            }
        }

        Toast.makeText(this, "Saved " + savedCount + " budgets for " + currentMonthYear, Toast.LENGTH_SHORT).show();

        // Notify the calling activity (Dashboard) to refresh the overview
        setResult(RESULT_OK);
        finish();
    }
}