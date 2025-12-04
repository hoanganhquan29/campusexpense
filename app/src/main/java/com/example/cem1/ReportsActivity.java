package com.example.cem1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.components.YAxis;
import androidx.cardview.widget.CardView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import static com.example.cem1.LoginActivity.PREF_NAME;
import static com.example.cem1.LoginActivity.PREF_USER_ID;
import adapters.CategoryReportAdapter;
import models.CategoryReport;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
// BỔ SUNG CÂU LỆNH IMPORT VÀO ĐẦU FILE:
import android.graphics.Color;
import android.util.Log;
// BỔ SUNG CÂU LỆNH IMPORT VÀO ĐẦU FILE:
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.github.mikephil.charting.components.YAxis;
import androidx.cardview.widget.CardView;
import android.content.Context;
import android.content.Intent;

public class ReportsActivity extends BaseActivity {

    private Spinner spinnerReportPeriodType;
    private Spinner spinnerReportPeriodKey;
    private Spinner spinnerReportYear;
    private TextView tvTotalExpenses;
    private RecyclerView rvCategoryReport;
    private TextView tvBudgetSummary; // <-- NEW
    private TextView tvDailyAverage; // <-- NEW
    private TextView tvMonthlySpendingChartHeader; // <-- CẦN THÊM
    private TextView tvYearlyComparisonChartHeader;
    private LineChart lineChartSpending;
    private TextView tvChartHeader;
    private LineChart lineChartMonthlySpending;
    private LineChart lineChartYearlyComparison;
    private View chartScrollView;
    private CardView summaryCard;
    private TextView tvBreakdownHeader;
    private TextView tvComparison;
    private CardView cvYearlySummary;
    private TextView tvYearlyTotalSpending;
    private TextView tvYearlyAverageMonthly;
    private TextView tvYearlyComparison;
    private DatabaseHelper databaseHelper;
    private long loggedInUserId;
    private CategoryReportAdapter adapter;
    private List<CategoryReport> currentReportList = new ArrayList<>();

    // Period selection constants
    private static final String MONTHLY = "Monthly";
    private static final String YEARLY = "Yearly";
    private static final String PREF_LAST_SELECTED_YEAR = "lastSelectedReportYear";
    private String selectedPeriodType = MONTHLY;
    private String selectedPeriodKey = ""; // YYYY-MM or YYYY

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        databaseHelper = new DatabaseHelper(this);
        loadUserId();

        if (loggedInUserId == -1) {
            // Handle case where user is not logged in (e.g., redirect to login)
            return;
        }
        setupToolbar(); // Có thể đặt 'true' nếu bạn muốn nút quay lại

        // 2. GỌI setupBottomNavigation()
        setupBottomNavigation();
        // Initialize UI components
        spinnerReportPeriodType = findViewById(R.id.spinnerReportPeriodType);
        spinnerReportPeriodKey = findViewById(R.id.spinnerReportPeriodKey);
        spinnerReportYear = findViewById(R.id.spinnerReportYear);
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        rvCategoryReport = findViewById(R.id.rvCategoryReport);
        tvBudgetSummary = findViewById(R.id.tvBudgetSummary); // <-- NEW
        tvDailyAverage = findViewById(R.id.tvDailyAverage); // <-- NEW
        tvComparison = findViewById(R.id.tvComparison); // <-- NEW
        lineChartSpending = findViewById(R.id.lineChartSpending);
        summaryCard = findViewById(R.id.summaryCard);
        tvChartHeader = findViewById(R.id.tvChartHeader); // <--- THÊM DÒNG NÀY
        chartScrollView = findViewById(R.id.chartScrollView);
        tvBreakdownHeader=findViewById(R.id.tvBreakdownHeader);
        tvMonthlySpendingChartHeader = findViewById(R.id.tvMonthlySpendingChartHeader);
        tvYearlyComparisonChartHeader = findViewById(R.id.tvYearlyComparisonChartHeader);
        // Setup RecyclerView
        rvCategoryReport.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryReportAdapter(this, currentReportList, selectedPeriodType); // <-- FIX
        rvCategoryReport.setAdapter(adapter);
        cvYearlySummary = findViewById(R.id.cvYearlySummary);
        tvYearlyTotalSpending = findViewById(R.id.tvYearlyTotalSpending);
        tvYearlyAverageMonthly = findViewById(R.id.tvYearlyAverageMonthly);
        tvYearlyComparison = findViewById(R.id.tvYearlyComparison);
        lineChartSpending = findViewById(R.id.lineChartSpending);
        lineChartMonthlySpending = findViewById(R.id.lineChartMonthlySpending); // Cần thiết nếu dùng
        lineChartYearlyComparison = findViewById(R.id.lineChartYearlyComparison); // <-- BỔ SUNG DÒNG NÀY
        // Setup Spinners
        setupPeriodTypeSpinner();
        setupYearSpinner();

        // Initial report load logic is handled by spinner listeners
        // after they are initialized with default values.
    }
    private void setupBottomNavigation() {
        setupBottomNavigation(R.id.nav_report);
    }
   /* @Override
    protected void updateBottomNavigationSelection() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_report);
        }
    }*/
    private void loadUserId() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        loggedInUserId = sharedPreferences.getLong(PREF_USER_ID, -1); // Đã sửa key


        Log.d("ReportsActivity", "Logged In User ID: " + loggedInUserId); // <--- THÊM DÒNG NÀY
    }

    private void setupPeriodTypeSpinner() {
        ArrayAdapter<String> periodTypeAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item_custom, new String[]{MONTHLY, YEARLY});
        periodTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportPeriodType.setAdapter(periodTypeAdapter);

        spinnerReportPeriodType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPeriodType = (String) parent.getItemAtPosition(position);
                setupPeriodKeySpinner(); // Update the Month spinner based on selection (or hide it for Yearly)
                loadReport();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupYearSpinner() {
        Log.d("ReportsActivity", "Trying to get years for user ID: " + loggedInUserId);
        List<Integer> years = databaseHelper.getExpenseYears(loggedInUserId);
        Log.d("ReportsActivity", "Years list size: " + years.size()); // <--- THÊM DÒNG NÀY

        if (years.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy dữ liệu chi tiêu cho năm.", Toast.LENGTH_LONG).show();
        }
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        // Ensure current year is in the list
        if (!years.contains(currentYear)) {
            years.add(currentYear);
        }

        // Sort years descending
        java.util.Collections.sort(years, java.util.Collections.reverseOrder());
        Log.d("ReportsActivity", "Final Years list size: " + years.size());
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item_custom, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportYear.setAdapter(yearAdapter);

        spinnerReportYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // LƯU NĂM ĐÃ CHỌN
                int selectedYear = (int) parent.getItemAtPosition(position);
                SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt(PREF_LAST_SELECTED_YEAR, selectedYear);
                editor.apply();

                setupPeriodKeySpinner();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // TẢI NĂM ĐÃ CHỌN TRƯỚC ĐÓ HOẶC SỬ DỤNG NĂM HIỆN TẠI
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        // Lấy năm đã lưu, mặc định là năm hiện tại nếu chưa có
        int lastSelectedYear = sharedPreferences.getInt(PREF_LAST_SELECTED_YEAR, currentYear);

        int defaultPosition;

        if (years.contains(lastSelectedYear)) {
            // Nếu năm đã lưu nằm trong danh sách các năm có dữ liệu, chọn năm đó.
            defaultPosition = yearAdapter.getPosition(lastSelectedYear);
        } else {
            // Nếu không, chọn năm hiện tại (đã được thêm vào danh sách)
            defaultPosition = yearAdapter.getPosition(currentYear);
        }

        // Đảm bảo defaultPosition hợp lệ (phòng trường hợp năm hiện tại không có trong danh sách, mặc dù đã thêm)
        spinnerReportYear.setSelection(defaultPosition >= 0 ? defaultPosition : 0);
    }

    private void setupPeriodKeySpinner() {
        int selectedYear = (int) spinnerReportYear.getSelectedItem();
        List<String> periodDisplayNames = new ArrayList<>();
        List<String> periodKeys = new ArrayList<>(); // Stores YYYY-MM or YYYY


        if (selectedPeriodType.equals(MONTHLY)) {
            spinnerReportPeriodKey.setVisibility(View.VISIBLE);

            // Generate list of months for the selected year
            SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
            // Use MMMM for full month name, change Locale if not English
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM", Locale.US);

            for (int month = 1; month <= 12; month++) {
                Calendar cal = Calendar.getInstance();
                cal.set(selectedYear, month - 1, 1);

                String key = keyFormat.format(cal.getTime());
                String display = displayFormat.format(cal.getTime());

                periodKeys.add(key);
                periodDisplayNames.add(display);
            }
            // Reverse to show latest month first
            java.util.Collections.reverse(periodKeys);
            java.util.Collections.reverse(periodDisplayNames);

            // Set default selection to current month if in the list
            Calendar currentCal = Calendar.getInstance();
            if (currentCal.get(Calendar.YEAR) == selectedYear) {
                int currentMonth = currentCal.get(Calendar.MONTH) + 1;
                int defaultPosition = 12 - currentMonth; // Calculate position from the reversed list
                if (defaultPosition >= 0 && defaultPosition < periodDisplayNames.size()) {
                    spinnerReportPeriodKey.setSelection(defaultPosition);
                    selectedPeriodKey = periodKeys.get(defaultPosition);
                }
            } else if (!periodKeys.isEmpty()) {
                spinnerReportPeriodKey.setSelection(0);
                selectedPeriodKey = periodKeys.get(0);
            }
        } else { // YEARLY
            spinnerReportPeriodKey.setVisibility(View.GONE);
            // Only need the year as the period key
            periodKeys.add(String.valueOf(selectedYear));
            periodDisplayNames.add(String.valueOf(selectedYear));
            selectedPeriodKey = String.valueOf(selectedYear);

        }
        Log.d("ReportsActivity", "Selected Period Type: " + selectedPeriodType);
        Log.d("ReportsActivity", "Period Display Names size: " + periodDisplayNames.size());
        ArrayAdapter<String> periodAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item_custom, periodDisplayNames);
        periodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportPeriodKey.setAdapter(periodAdapter);

        if (selectedPeriodType.equals(MONTHLY)) {
            spinnerReportPeriodKey.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    selectedPeriodKey = periodKeys.get(position);
                    loadReport();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        // If yearly, load report immediately since there's no period spinner selection
        if (selectedPeriodType.equals(YEARLY)) {
            loadReport();
        }
    }


    private void loadReport() {
        // --- 0. Initial Check and Reset ---
        if (selectedPeriodKey == null || selectedPeriodKey.isEmpty()) {
            adapter.updateData(new ArrayList<>());
            tvTotalExpenses.setText("Total Expenses: 0 VNĐ");
            tvBudgetSummary.setText("Budget: N/A");
            tvDailyAverage.setText("Daily Avg: N/A");
            tvComparison.setText("Vs Last Month: N/A");
            // Reset/Clear charts
            // lineChartDailySpending.clear(); // Giả sử biểu đồ hàng ngày
            // lineChartDailySpending.invalidate();
            lineChartYearlyComparison.clear();
            lineChartYearlyComparison.invalidate();
            return;
        }

        String startDate, endDate;
        Date startFullDate = null;
        Date endFullDate = null;
        SimpleDateFormat fullDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat monthYearFormat = new SimpleDateFormat("yyyy-MM", Locale.US);

        try {
            if (selectedPeriodType.equals(MONTHLY)) {
                // Logic tính toán ngày bắt đầu và kết thúc tháng
                Date date = monthYearFormat.parse(selectedPeriodKey);
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);

                cal.set(Calendar.DAY_OF_MONTH, 1);
                startFullDate = cal.getTime();
                startDate = fullDateFormat.format(startFullDate);

                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                endFullDate = cal.getTime();
                Date today = fullDateFormat.parse(fullDateFormat.format(new Date()));
                if (endFullDate.after(today)) {
                    endFullDate = today;
                }
                endDate = fullDateFormat.format(endFullDate);

                // --- UI Visibility for MONTHLY ---
                summaryCard.setVisibility(View.VISIBLE); // Hiện Monthly Summary
                cvYearlySummary.setVisibility(View.GONE); // Ẩn Yearly Summary

                // Daily Spending Chart - CHỈ HIỆN CHO MONTHLY
                tvChartHeader.setVisibility(View.VISIBLE);
                chartScrollView.setVisibility(View.VISIBLE);
                lineChartSpending.setVisibility(View.VISIBLE);

                // Monthly Spending Chart - ẨN CHO MONTHLY
                tvMonthlySpendingChartHeader.setVisibility(View.GONE);
                lineChartMonthlySpending.setVisibility(View.GONE);

                // Yearly Comparison Chart - ẨN CHO MONTHLY
                tvYearlyComparisonChartHeader.setVisibility(View.GONE);
                lineChartYearlyComparison.setVisibility(View.GONE);

                // Category Breakdown
                tvBreakdownHeader.setVisibility(View.VISIBLE);
                rvCategoryReport.setVisibility(View.VISIBLE);
            } else { // YEARLY
                // Logic tính toán ngày bắt đầu và kết thúc năm
                startDate = selectedPeriodKey + "-01-01";
                endDate = selectedPeriodKey + "-12-31";
                startFullDate = fullDateFormat.parse(startDate);
                endFullDate = fullDateFormat.parse(endDate);

                Date today = fullDateFormat.parse(fullDateFormat.format(new Date()));
                if (endFullDate.after(today)) {
                    endFullDate = today;
                }
                endDate = fullDateFormat.format(endFullDate);

                // --- UI Visibility for YEARLY ---
                summaryCard.setVisibility(View.GONE); // Ẩn Monthly Summary
                cvYearlySummary.setVisibility(View.VISIBLE); // Hiện Yearly Summary

                // Daily Spending Chart - ẨN CHO YEARLY
                tvChartHeader.setVisibility(View.GONE);
                chartScrollView.setVisibility(View.GONE);
                lineChartSpending.setVisibility(View.GONE);

                // Monthly Spending Chart - HIỆN CHO YEARLY
                tvMonthlySpendingChartHeader.setVisibility(View.VISIBLE);
                lineChartMonthlySpending.setVisibility(View.VISIBLE);
                lineChartMonthlySpending.bringToFront();

                // Yearly Comparison Chart - HIỆN CHO YEARLY
                tvYearlyComparisonChartHeader.setVisibility(View.VISIBLE);
                lineChartYearlyComparison.setVisibility(View.VISIBLE);
                lineChartYearlyComparison.bringToFront();

                // Category Breakdown - ẨN CHO YEARLY
                tvBreakdownHeader.setVisibility(View.GONE);
                rvCategoryReport.setVisibility(View.GONE);

            }
        } catch (Exception e) {
            Toast.makeText(this, "Error parsing date period.", Toast.LENGTH_SHORT).show();
            Log.e("ReportsActivity", "Date parsing error", e);
            return;
        }

        // --- 1. Generate the Category Breakdown Report ---
        List<CategoryReport> reportData = databaseHelper.generateCategoryReport(
                loggedInUserId, startDate, endDate
        );

        String lastMonthKey = null;
        if (selectedPeriodType.equals(MONTHLY)) {
            try {
                // TÍNH TOÁN KEY CỦA THÁNG TRƯỚC (YYYY-MM)
                Calendar lastMonthCal = Calendar.getInstance();
                lastMonthCal.setTime(monthYearFormat.parse(selectedPeriodKey));
                lastMonthCal.add(Calendar.MONTH, -1);
                lastMonthKey = new SimpleDateFormat("yyyy-MM", Locale.US).format(lastMonthCal.getTime());
            } catch (Exception e) {
                Log.e("ReportsActivity", "Error calculating last month key: " + e.getMessage());
            }

            // Cập nhật Budget và Chi tiêu tháng trước cho TỪNG danh mục (Chỉ cho MONTHLY)
            String periodKeyForBudget = selectedPeriodKey;
            for (CategoryReport report : reportData) {
                double budget = databaseHelper.getBudgetAmount(loggedInUserId, report.getCategoryName(), periodKeyForBudget);
                report.setBudget(budget);

                if (lastMonthKey != null) {
                    double lastMonthTotal = databaseHelper.getTotalSpendingForCategoryInMonth(loggedInUserId, report.getCategoryName(), lastMonthKey);
                    report.setLastMonthTotal(lastMonthTotal);
                }
            }
        }

        // 2. Update the RecyclerView
        adapter.updateData(reportData);

        // 3. Calculate and display the Total Expenses
        double totalExpense = 0;
        for (CategoryReport report : reportData) {
            totalExpense += report.getTotalAmount();
        }

        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        String formattedTotal = nf.format(totalExpense);
        tvTotalExpenses.setText(String.format("Total Expenses: %s VNĐ", formattedTotal));

        // --- 4. CHART & SUMMARY CARD CALCULATIONS (MONTHLY) ---
        if (selectedPeriodType.equals(MONTHLY)) {

            // --- Monthly Daily Chart ---
            Map<String, Double> dailySpendingMap = databaseHelper.getDailySpendingForMonth(
                    loggedInUserId, selectedPeriodKey
            );
            // Cấu hình biểu đồ chi tiêu hàng ngày (sử dụng chartScrollView)
            setupDailySpendingChart(dailySpendingMap, startFullDate, endFullDate);


            // --- Monthly Summary Card ---
            // A. Budget Summary
            double totalBudget = databaseHelper.getTotalMonthlyBudget(loggedInUserId, selectedPeriodKey);
            double remaining = totalBudget - totalExpense;
            String budgetText;

            if (totalBudget > 0) {
                String formattedRemaining = nf.format(Math.abs(remaining));
                String status = remaining >= 0 ? "Remaining" : "Over Budget";
                int color = remaining >= 0 ? getResources().getColor(android.R.color.holo_green_dark) : getResources().getColor(android.R.color.holo_red_dark);
                budgetText = String.format("Budget: %s VNĐ (Total) - %s: %s VNĐ",
                        nf.format(totalBudget), status, formattedRemaining);
                tvBudgetSummary.setTextColor(color);
            } else {
                budgetText = "Budget: Not Set";
                tvBudgetSummary.setTextColor(getResources().getColor(android.R.color.black));
            }
            tvBudgetSummary.setText(budgetText);

            // B. Daily Average Spending
            long diff = endFullDate.getTime() - startFullDate.getTime();
            int days = (int) (diff / (1000 * 60 * 60 * 24)) + 1;
            double avgDaily = days > 0 ? (totalExpense / days) : 0;
            String formattedAvgDaily = nf.format(avgDaily);
            tvDailyAverage.setText(String.format("Daily Avg: %s VNĐ over %d days", formattedAvgDaily, days));

            // C. Comparison to Last Month
            try {
                String comparisonText;
                int color;
                if (lastMonthKey != null) {
                    double lastMonthSpending = databaseHelper.getTotalSpendingForMonth(loggedInUserId, lastMonthKey);
                    double difference = totalExpense - lastMonthSpending;
                    // Avoid division by zero if last month spending was 0
                    double percentage = (lastMonthSpending != 0) ? (difference / lastMonthSpending) * 100 : 0;

                    String sign = difference >= 0 ? "+" : "";
                    String status = difference >= 0 ? "More" : "Less";
                    color = difference <= 0 ? getResources().getColor(android.R.color.holo_green_dark) : getResources().getColor(android.R.color.holo_red_dark);

                    comparisonText = String.format("Vs Last Month: %s%s VNĐ (%s%.2f%%) %s",
                            sign, nf.format(Math.abs(difference)), sign, Math.abs(percentage), status);
                } else {
                    comparisonText = "Vs Last Month: No prior data";
                    color = getResources().getColor(android.R.color.black);
                }

                tvComparison.setText(comparisonText);
                tvComparison.setTextColor(color);
            } catch (Exception e) {
                tvComparison.setText("Vs Last Month: Error calculating");
                tvComparison.setTextColor(getResources().getColor(android.R.color.black));
            }

        } else { // YEARLY mode

            // --- Yearly Summary Card ---
            String yearKey = selectedPeriodKey;
            double totalSpending = databaseHelper.getTotalSpendingForYear(loggedInUserId, yearKey);
            double lastYearSpending = databaseHelper.getTotalSpendingForLastYear(loggedInUserId, yearKey);
            double averageMonthly = totalSpending / 12.0;

            tvYearlyTotalSpending.setText("Total Annual Spending: " + nf.format(totalSpending) + " VNĐ");
            tvYearlyAverageMonthly.setText("Average Monthly Spending: " + nf.format(averageMonthly) + " VNĐ");

            // Comparison with last year (Logic đã có sẵn)
            String comparisonText;
            int comparisonColor;
            if (lastYearSpending > 0) {
                double difference = totalSpending - lastYearSpending;
                double percentage = (difference / lastYearSpending) * 100;

                if (difference > 0) {
                    comparisonText = String.format(Locale.getDefault(), "Increased by %.2f%% compared to last year (+%s VNĐ)", percentage, nf.format(Math.abs(difference)));
                    comparisonColor = getResources().getColor(android.R.color.holo_red_dark);
                } else if (difference < 0) {
                    comparisonText = String.format(Locale.getDefault(), "Decreased by %.2f%% compared to last year (-%s VNĐ)", Math.abs(percentage), nf.format(Math.abs(difference)));
                    comparisonColor = getResources().getColor(android.R.color.holo_green_dark);
                } else {
                    comparisonText = "Same as last year";
                    comparisonColor = getResources().getColor(android.R.color.tab_indicator_text);
                }
            } else {
                comparisonText = "No spending data available for last year";
                comparisonColor = getResources().getColor(android.R.color.tab_indicator_text);
            }

            tvYearlyComparison.setText("Compared to last year: " + comparisonText);
            tvYearlyComparison.setTextColor(comparisonColor);

            // --- CHART 1: Monthly Spending within the selected year ---
            Map<String, Double> monthlySpendingMap = databaseHelper.getMonthlySpendingForYear(
                    loggedInUserId, yearKey
            );
            // Biểu đồ này sẽ hiển thị tổng chi tiêu từng tháng trong năm (sử dụng chartScrollView)
            setupMonthlySpendingLineChart(loggedInUserId, yearKey);

            // --- CHART 2: Comparison of yearly totals (Across years) ---
            Map<String, Double> allYearlySpendingMap = databaseHelper.getYearlySpending(
                    loggedInUserId
            );
            // Biểu đồ này hiển thị tổng chi tiêu của các năm (sử dụng lineChartYearlyComparison)
            setupYearlyComparisonLineChart(loggedInUserId);
        }
    }
    private void setupYearlyComparisonChart(Map<String, Double> monthlySpendingMap, String year) {
        ArrayList<Entry> entries = new ArrayList<>();

        // 1. Chuyển đổi Map thành Entry List
        for (int month = 1; month <= 12; month++) {
            String monthKey = String.format(Locale.getDefault(), "%02d", month);
            Double spendingObject = monthlySpendingMap.get(monthKey);
            double spending = (spendingObject != null) ? spendingObject : 0.0;
            // Trục X: 0 = Tháng 1, 1 = Tháng 2, ...
            entries.add(new Entry(month - 1, (float) spending));
        }

        // 2. Cấu hình DataSet
        LineDataSet dataSet = new LineDataSet(entries, "Monthly Spending in " + year);
        // Cấu hình màu sắc, đường nét, điểm...
        dataSet.setColor(Color.RED);
        dataSet.setDrawCircles(true);
        dataSet.setDrawValues(false);

        // 3. Cấu hình LineData và áp dụng vào biểu đồ
        LineData lineData = new LineData(dataSet);
        lineChartYearlyComparison.setData(lineData);

        // 4. Cấu hình trục X (Hiển thị tên tháng)
        XAxis xAxis = lineChartYearlyComparison.getXAxis();
        xAxis.setValueFormatter(new ValueFormatter() {
            private final String[] months = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < months.length) {
                    return months[index];
                }
                return "";
            }
        });
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f); // steps of 1

        // 5. Cấu hình chung
        lineChartYearlyComparison.getDescription().setText("Chi tiêu hàng tháng");
        lineChartYearlyComparison.animateX(1500);
        lineChartYearlyComparison.invalidate(); // Cần gọi để làm mới
    }

    private void updateCategoryReport(String periodKey, String periodType) {
        // 1. Lấy báo cáo cơ bản từ DB (Sử dụng hàm đã sửa với 3 tham số)
        List<CategoryReport> reportList = databaseHelper.getCategoryReport(loggedInUserId, periodKey, periodType);

        String previousMonthKey = null;

        if ("MONTHLY".equals(periodType)) {
            // Tính toán khóa tháng trước (YYYY-MM)
            try {
                SimpleDateFormat sdfKey = new SimpleDateFormat("yyyy-MM", Locale.US);
                Date currentMonth = sdfKey.parse(periodKey);
                Calendar cal = Calendar.getInstance();
                cal.setTime(currentMonth);
                cal.add(Calendar.MONTH, -1);
                previousMonthKey = sdfKey.format(cal.getTime());
            } catch (Exception e) {
                Log.e("ReportsActivity", "Error calculating previous month key: " + e.getMessage());
            }
        }

        // 2. Lặp qua danh sách, lấy Ngân sách và Chi tiêu tháng trước
        for (CategoryReport report : reportList) {
            // Lấy Ngân sách (Budget)
            double budget = databaseHelper.getBudgetAmount(loggedInUserId, report.getCategoryName(), periodKey);
            report.setBudget(budget);

            // Lấy Chi tiêu tháng trước (Last Month Spending)
            if (previousMonthKey != null) {
                double lastMonthTotal = databaseHelper.getTotalSpendingForCategoryInMonth(
                        loggedInUserId,
                        report.getCategoryName(),
                        previousMonthKey
                );
                report.setLastMonthTotal(lastMonthTotal);
            }
        }

        // 3. Cập nhật RecyclerView Adapter (Truyền 3 tham số)
        CategoryReportAdapter adapter = new CategoryReportAdapter(this, reportList, periodType);
        rvCategoryReport.setLayoutManager(new LinearLayoutManager(this));
        rvCategoryReport.setAdapter(adapter);
    }
    private void setupDailySpendingChart(Map<String, Double> dailySpendingMap, Date start, Date end) {
        if (lineChartSpending == null) return;

        List<Entry> entries = new ArrayList<>();
        List<String> xLabels = new ArrayList<>(); // Để lưu nhãn ngày

        Calendar cal = Calendar.getInstance();
        cal.setTime(start);
        int maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int minChartWidthDp = 50 * maxDaysInMonth;
        // Chuyển đổi dp sang pixel
        float density = getResources().getDisplayMetrics().density;
        int minChartWidthPx = (int) (minChartWidthDp * density);

        // Đảm bảo biểu đồ có chiều rộng tối thiểu này
        lineChartSpending.setMinimumWidth(minChartWidthPx);
        SimpleDateFormat fullDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        // Lặp qua tất cả các ngày trong tháng (từ 1 đến maxDaysInMonth)
        for (int day = 1; day <= maxDaysInMonth; day++) {
            cal.set(Calendar.DAY_OF_MONTH, day);
            Date currentDate = cal.getTime();
            String dateKey = fullDateFormat.format(currentDate);

            // Chỉ thêm data point cho những ngày đã trôi qua
            if (!currentDate.after(end)) {
                Double spendingObject = dailySpendingMap.get(dateKey);
                double spending = (spendingObject != null) ? spendingObject : 0.0;

                // Sử dụng 'day - 1' làm giá trị X (vì MPAndroidChart dùng index 0-based)
                // Y là số tiền chi tiêu
                entries.add(new Entry(day - 1, (float) spending));
            }

            xLabels.add(String.valueOf(day)); // Thêm nhãn ngày (1, 2, 3...)
        }

        // 2. Tạo LineDataSet
        LineDataSet dataSet = new LineDataSet(entries, "Total Daily Spending");
        dataSet.setColor(getResources().getColor(android.R.color.holo_blue_dark));
        dataSet.setCircleColor(getResources().getColor(android.R.color.holo_blue_dark));
        dataSet.setDrawValues(false);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Đường cong mượt mà

        // 3. Đặt LineData vào biểu đồ
        LineData lineData = new LineData(dataSet);
        lineChartSpending.setData(lineData);

        // 4. Cấu hình trục X (Ngày)
        XAxis xAxis = lineChartSpending.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(xLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f); // Chỉ hiển thị số nguyên (ngày)
        xAxis.setLabelCount(Math.min(maxDaysInMonth, 10), true); // Đảm bảo hiển thị đủ nhãn
        xAxis.setDrawGridLines(false);

        // 5. Cấu hình trục Y (Số tiền)
        YAxis rightAxis = lineChartSpending.getAxisRight();
        rightAxis.setEnabled(false); // Tắt trục Y bên phải

        YAxis leftAxis = lineChartSpending.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawGridLines(true);

        // 6. Cấu hình chung
        lineChartSpending.getDescription().setEnabled(false);
        lineChartSpending.getLegend().setEnabled(false);
        lineChartSpending.setTouchEnabled(true);
        lineChartSpending.setDoubleTapToZoomEnabled(false);
        lineChartSpending.invalidate(); // Vẽ lại biểu đồ
    }
    private void setupMonthlySpendingLineChart(long userId, String yearKey) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        // Lấy dữ liệu chi tiêu từng tháng trong năm
        Map<String, Double> monthlyData = dbHelper.getMonthlySpendingForYear(userId, yearKey);

        ArrayList<Entry> entries = new ArrayList<>();
        final String[] months = new String[12];

        // Lặp qua 12 tháng để tạo Entry và Label
        for (int i = 0; i < 12; i++) {
            String monthKey = String.format(Locale.getDefault(), "%02d", i + 1);
            Double spendingObject = monthlyData.get(monthKey);
            double spending = (spendingObject != null) ? spendingObject : 0.0;
            // entries: X là chỉ mục (0-11), Y là số tiền
            entries.add(new Entry(i, (float) spending));
            // labels: "Tháng 1", "Tháng 2",...
            months[i] = String.valueOf(i + 1);
        }

        // 1. Tạo LineDataSet
        LineDataSet dataSet = new LineDataSet(entries, "\n" +
                "Total monthly expenses");
        dataSet.setColor(getResources().getColor(android.R.color.holo_orange_dark));
        dataSet.setCircleColor(getResources().getColor(android.R.color.holo_orange_dark));
        dataSet.setDrawValues(false);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        // 2. Đặt LineData vào biểu đồ
        LineData lineData = new LineData(dataSet);
        lineChartMonthlySpending.setData(lineData);

        // 3. Cấu hình trục X
        XAxis xAxis = lineChartMonthlySpending.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months)); // Sử dụng labels "Tháng 1",...
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(12, true);
        xAxis.setDrawGridLines(false);
        xAxis.setLabelRotationAngle(45f);
        // 4. Cấu hình trục Y
        YAxis rightAxis = lineChartMonthlySpending.getAxisRight();
        rightAxis.setEnabled(false);

        YAxis leftAxis = lineChartMonthlySpending.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawGridLines(true);

        // 5. Cấu hình chung và làm mới
        lineChartMonthlySpending.getDescription().setEnabled(false);
        lineChartMonthlySpending.animateX(1000);
        lineChartMonthlySpending.invalidate();
    }
    private void setupYearlyComparisonLineChart(long userId) {
        Log.d("ChartSetup", "--- STARTING setupYearlyComparisonLineChart ---");
        // *** 1. Dọn dẹp biểu đồ cũ trước khi vẽ cái mới ***
        lineChartYearlyComparison.clear();

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        // Lấy dữ liệu chi tiêu hàng năm
        Map<String, Double> yearlyDataMap = dbHelper.getYearlySpending(userId);
        Log.d("ChartDebug", "Yearly Spending Map size: " + yearlyDataMap.size());

        if (yearlyDataMap.isEmpty()) {
            lineChartYearlyComparison.setNoDataText("Không có dữ liệu chi tiêu hàng năm.");
            lineChartYearlyComparison.invalidate();
            Log.e("ChartDebug", "Database returned EMPTY data for Yearly Chart!");
            return; // Thoát khỏi hàm nếu không có dữ liệu
        }

        // Sắp xếp dữ liệu theo năm để biểu đồ hiển thị đúng thứ tự
        List<String> sortedYears = new ArrayList<>(yearlyDataMap.keySet());
        Collections.sort(sortedYears);

        ArrayList<Entry> entries = new ArrayList<>();
        final String[] years = sortedYears.toArray(new String[0]);

        // Tạo Entry
        for (int i = 0; i < sortedYears.size(); i++) {
            String year = sortedYears.get(i);
            Double spendingObject = yearlyDataMap.get(year);
            double spending = (spendingObject != null) ? spendingObject : 0.0;
            entries.add(new Entry(i, (float) spending));
        }

        Log.d("ReportsActivity", "Yearly Entries Count: " + entries.size());
        // ... (Không cần log chi tiết ở đây nữa)

        // 2. Tạo LineDataSet
        LineDataSet dataSet = new LineDataSet(entries, "Compare spending over the years");
        dataSet.setColor(getResources().getColor(android.R.color.holo_green_dark));
        dataSet.setCircleColor(getResources().getColor(android.R.color.holo_green_dark));
        dataSet.setDrawValues(true);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);

        // 3. Đặt LineData vào biểu đồ
        LineData lineData = new LineData(dataSet);
        lineChartYearlyComparison.setData(lineData);

        // 4. Cấu hình trục X (ĐÃ SỬA LỖI RANGE)
        XAxis xAxis = lineChartYearlyComparison.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(years));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        // *** CÁC THIẾT LẬP PHẠM VI X-AXIS ***
        // Đặt giá trị min/max rõ ràng
        xAxis.setAxisMinimum(-0.5f); // Bắt đầu trước điểm dữ liệu đầu tiên một chút
        xAxis.setAxisMaximum(entries.size() - 0.5f); // Kết thúc sau điểm dữ liệu cuối cùng một chút
        // Đặt số lượng nhãn (không ép buộc)
        xAxis.setLabelCount(entries.size(), false);
        // Căn giữa nhãn
        xAxis.setCenterAxisLabels(false); // Đặt lại false vì giá trị X của bạn là chỉ mục

        // 5. Cấu hình trục Y
        YAxis rightAxis = lineChartYearlyComparison.getAxisRight();
        rightAxis.setEnabled(false);

        YAxis leftAxis = lineChartYearlyComparison.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawGridLines(true);

        // 6. Cấu hình chung và làm mới
        lineChartYearlyComparison.getDescription().setEnabled(false);
        lineChartYearlyComparison.animateX(1000);

        // Lệnh vẽ lại biểu đồ
        lineChartYearlyComparison.notifyDataSetChanged();
        lineChartYearlyComparison.invalidate();

        // Sau khi sửa, loại bỏ khối if...else ở cuối cùng
    }
}