package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import adapters.BudgetSummaryAdapter;
import com.example.cem1.DatabaseHelper;
import models.BudgetSummary;
import models.Budget;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BudgetOverviewActivity extends AppCompatActivity {

    private RecyclerView rvBudgetSummary;
    private TextView tvOverallBudget;
    private TextView tvOverallSpent;
    private TextView tvOverallRemaining;
    private ImageButton btnEditBudget;
    private BudgetSummaryAdapter adapter;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private String currentMonthYear;
    private final DecimalFormat currencyFormat = new DecimalFormat("#,###");

    private static final int EDIT_BUDGET_REQUEST_CODE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_overview);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        rvBudgetSummary = findViewById(R.id.rvBudgetSummary);
        tvOverallBudget = findViewById(R.id.tvOverallBudget);
        tvOverallSpent = findViewById(R.id.tvOverallSpent);
        tvOverallRemaining = findViewById(R.id.tvOverallRemaining);
        btnEditBudget = findViewById(R.id.btnEditBudget);

        // Get current month in YYYY-MM format
        SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        currentMonthYear = dbDateFormat.format(Calendar.getInstance().getTime());

        rvBudgetSummary.setLayoutManager(new LinearLayoutManager(this));

        // Initial data load
        loadBudgetSummaryData();

        btnEditBudget.setOnClickListener(v -> {
            // Navigate to BudgetSettingActivity to edit budgets
            Intent intent = new Intent(BudgetOverviewActivity.this, BudgetSettingActivity.class);
            startActivityForResult(intent, EDIT_BUDGET_REQUEST_CODE);
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this screen
        loadBudgetSummaryData();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_BUDGET_REQUEST_CODE && resultCode == RESULT_OK) {
            // Reload data after saving new budgets
            loadBudgetSummaryData();
            Toast.makeText(this, "Budgets updated!", Toast.LENGTH_SHORT).show();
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

    /**
     * Loads the budget and spending data for each category and updates the overall summary.
     */
    private void loadBudgetSummaryData() {
        // 1. Get all categories
        List<String> allCategories = Arrays.asList(getResources().getStringArray(R.array.expense_categories));
        List<BudgetSummary> summaries = new ArrayList<>();
        double totalBudget = 0.0;
        double totalSpent = 0.0;

        // 2. Iterate through each category to find budget and spending
        for (String category : allCategories) {
            double budget = databaseHelper.getBudgetAmount(loggedInUserId, category, currentMonthYear);

            // Only show categories that have a budget set (> 0)
            if (budget > 0) {
                double spent = databaseHelper.getTotalSpendingForCategory(loggedInUserId, category, currentMonthYear);
                summaries.add(new BudgetSummary(category, budget, spent));

                totalBudget += budget;
                totalSpent += spent;
            }
        }

        // 3. Update Overall Summary Card
        updateOverallSummary(totalBudget, totalSpent);

        // 4. Update RecyclerView (Breakdown)
        if (adapter == null) {
            adapter = new BudgetSummaryAdapter(this, summaries);
            rvBudgetSummary.setAdapter(adapter);
        } else {
            adapter.updateData(summaries);
        }
    }

    /**
     * Updates the top summary card with total monthly budget, spent, and remaining.
     */
    private void updateOverallSummary(double totalBudget, double totalSpent) {
        double totalRemaining = totalBudget - totalSpent;

        tvOverallBudget.setText(String.format(Locale.US, "%s VND", currencyFormat.format(totalBudget)));
        tvOverallSpent.setText(String.format(Locale.US, "Spent: %s VND", currencyFormat.format(totalSpent)));

        // Remaining
        String remainingText;
        int remainingColor;

        if (totalRemaining >= 0) {
            remainingText = String.format(Locale.US, "Remaining: %s VND", currencyFormat.format(totalRemaining));
            remainingColor = ContextCompat.getColor(this, android.R.color.holo_green_dark);
        } else {
            remainingText = String.format(Locale.US, "Overspent: %s VND", currencyFormat.format(Math.abs(totalRemaining)));
            remainingColor = ContextCompat.getColor(this, android.R.color.holo_red_dark);
        }

        tvOverallRemaining.setText(remainingText);
        tvOverallRemaining.setTextColor(remainingColor);
    }

    // Setup Bottom Navigation
    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_budget);

        // Set the 'Budget' tab as selected
        bottomNavigationView.setSelectedItemId(R.id.nav_budget);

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
                return true;
            }
            return false;
        });
    }
}
