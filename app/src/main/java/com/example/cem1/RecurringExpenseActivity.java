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
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import adapters.RecurringExpenseAdapter;
import com.example.cem1.DatabaseHelper;
import models.RecurringExpense;
import utils.FormatUtils;
import androidx.core.content.ContextCompat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.view.Menu;
import android.view.MenuItem;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;

public class RecurringExpenseActivity extends BaseActivity implements RecurringExpenseAdapter.OnRecurringActionListener {

    private RecyclerView rvRecurringExpenses;
    private RecyclerView rvUpcomingPayments;
    private FloatingActionButton fabAddRecurring;
    private DatabaseHelper databaseHelper;
    private RecurringExpenseAdapter adapterThisMonth;
    private RecurringExpenseAdapter adapterUpcoming;
    private TextView tvMonthlyTotal;
    private TextView tvNextPaymentDate;
    private TextView tvActiveCount;
    private TextView tvUpcomingCount;
    private LinearLayout emptyStateThisMonth;
    private LinearLayout emptyStateUpcoming;
    private LinearLayout categoryFilterLayout; // Layout chứa các chip
    private String selectedCategory = "All";
    private long loggedInUserId;

    private static final int ADD_EDIT_RECURRING_REQUEST = 3;
    private boolean isUserAdmin = false;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recurring_expense);
        setupToolbar();
        databaseHelper = new DatabaseHelper(this);
        checkAdminStatus();
        loadUserId();

        // Initialize views
        rvRecurringExpenses = findViewById(R.id.rvRecurringExpenses);
        rvUpcomingPayments = findViewById(R.id.rvUpcomingPayments);
        fabAddRecurring = findViewById(R.id.fabAddRecurring);
        tvMonthlyTotal = findViewById(R.id.tvMonthlyTotal);
        tvNextPaymentDate = findViewById(R.id.tvNextPaymentDate);
        tvActiveCount = findViewById(R.id.tvActiveCount);
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount);
        emptyStateThisMonth = findViewById(R.id.emptyStateThisMonth);
        emptyStateUpcoming = findViewById(R.id.emptyStateUpcoming);
        categoryFilterLayout = findViewById(R.id.categoryFilterLayout);
        // Setup RecyclerViews
        rvRecurringExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvUpcomingPayments.setLayoutManager(new LinearLayoutManager(this));

        loadRecurringExpenses();
        setupCategoryFilter();
        // Add New button
        TextView tvAddNew = findViewById(R.id.tvAddNew);
        tvAddNew.setOnClickListener(v -> {
            Intent intent = new Intent(RecurringExpenseActivity.this, AddEditRecurringActivity.class);
            startActivityForResult(intent, ADD_EDIT_RECURRING_REQUEST);
        });

        // FAB click listener
        fabAddRecurring.setOnClickListener(v -> {
            Intent intent = new Intent(RecurringExpenseActivity.this, AddEditRecurringActivity.class);
            startActivityForResult(intent, ADD_EDIT_RECURRING_REQUEST);
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecurringExpenses();
        displayRecurringSummary();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ADD_EDIT_RECURRING_REQUEST && resultCode == RESULT_OK) {
            Toast.makeText(this, "Recurring expense saved!", Toast.LENGTH_SHORT).show();
            loadRecurringExpenses();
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
        // 1. Fetch ALL recurring expenses for the user
        List<RecurringExpense> allRecs = databaseHelper.getAllRecurringExpenses(loggedInUserId);
        SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        // 2. Filter by selected category
        List<RecurringExpense> filteredRecs;
        if (selectedCategory.equals("All")) {
            filteredRecs = allRecs;
        } else {
            filteredRecs = new ArrayList<>();
            for (RecurringExpense rec : allRecs) {
                // Filter based on the category name
                if (rec.getCategoryName().equals(selectedCategory)) {
                    filteredRecs.add(rec);
                }
            }
        }

        // 3. Split the filtered list into This Month and Upcoming (logic remains the same)
        List<RecurringExpense> thisMonthExpenses = new ArrayList<>();
        List<RecurringExpense> upcomingExpenses = new ArrayList<>();

        // Lấy tháng hiện tại chỉ một lần
        String currentMonth = monthFormat.format(new Date());


        for (RecurringExpense expense : filteredRecs) {
            try {
                // Lấy Start Date của khoản chi
                Date startDate = dateFormat.parse(expense.getStartDate());
                String startMonth = monthFormat.format(startDate);

                // Lấy End Date của khoản chi (chỉ khi nó tồn tại)
                Date endDate = null;
                String endMonth = null;

                if (expense.getEndDate() != null && !expense.getEndDate().isEmpty()) {
                    endDate = dateFormat.parse(expense.getEndDate());
                    endMonth = monthFormat.format(endDate);
                }

                // --- ĐIỀU KIỆN PHÂN LOẠI MỚI (Ưu tiên) ---

                // B. Khoản chi BẮT ĐẦU trong tháng này
                boolean isStartingThisMonth = startMonth.equals(currentMonth);

                // C. Khoản chi KẾT THÚC trong tháng này
                boolean isEndingThisMonth = (endMonth != null && endMonth.equals(currentMonth));


                // 4. Phân loại ưu tiên: Nếu BẮT ĐẦU hoặc KẾT THÚC trong tháng này, thêm vào This Month và bỏ qua
                if (isStartingThisMonth || isEndingThisMonth) {
                    thisMonthExpenses.add(expense);
                    continue; // Chuyển sang khoản chi tiếp theo
                }

                // --- XỬ LÝ CHO CÁC KHOẢN CHI ĐANG DIỄN RA (Next Payment Date) ---

                // 1. Get the next payment date as a Date object
                Date nextPaymentDate = calculateNextPaymentDate(expense, new Date());

                // Kiểm tra nextPaymentDate (chỉ cho các khoản chi đang diễn ra)
                if (nextPaymentDate != null) {
                    String nextPaymentMonth = monthFormat.format(nextPaymentDate);

                    // A. Khoản chi dự kiến thanh toán trong tháng này (Logic gốc)
                    boolean isDueThisMonth = nextPaymentMonth.equals(currentMonth);

                    if (isDueThisMonth) {
                        thisMonthExpenses.add(expense);
                    } else {
                        upcomingExpenses.add(expense);
                    }
                }
                // Nếu nextPaymentDate là null và không thuộc trường hợp B hay C,
                // nó đã kết thúc và sẽ không được thêm vào danh sách nào.

            } catch (Exception e) {
                Log.e("RecurringActivity", "Error processing expense: " + e.getMessage());
            }
        }

        // 4. Update RecyclerViews (Adapter logic remains the same)
        if (adapterThisMonth == null) {
            adapterThisMonth = new RecurringExpenseAdapter(this, thisMonthExpenses, this);
            rvRecurringExpenses.setAdapter(adapterThisMonth);
        } else {
            adapterThisMonth.updateData(thisMonthExpenses);
        }

        if (adapterUpcoming == null) {
            adapterUpcoming = new RecurringExpenseAdapter(this, upcomingExpenses, this);
            rvUpcomingPayments.setAdapter(adapterUpcoming);
        } else {
            adapterUpcoming.updateData(upcomingExpenses);
        }

        // 5. Update Empty States
        if (thisMonthExpenses.isEmpty()) {
            rvRecurringExpenses.setVisibility(View.GONE);
            emptyStateThisMonth.setVisibility(View.VISIBLE);
        } else {
            rvRecurringExpenses.setVisibility(View.VISIBLE);
            emptyStateThisMonth.setVisibility(View.GONE);
        }

        if (upcomingExpenses.isEmpty()) {
            rvUpcomingPayments.setVisibility(View.GONE);
            emptyStateUpcoming.setVisibility(View.VISIBLE);
        } else {
            rvUpcomingPayments.setVisibility(View.VISIBLE);
            emptyStateUpcoming.setVisibility(View.GONE);
        }

        // 6. Update counts (assuming tvActiveCount and tvUpcomingCount exist)
        tvActiveCount.setText(String.valueOf(thisMonthExpenses.size()));
        tvUpcomingCount.setText(String.valueOf(upcomingExpenses.size()));

        // 7. Summary should be re-displayed to ensure consistency, even if it uses unfiltered data.
        displayRecurringSummary();
    }

    private Date calculateNextPaymentDate(RecurringExpense expense, Date today) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date startDate = dateFormat.parse(expense.getStartDate());

            // Reset time to 00:00:00 for accurate comparison
            Calendar todayCal = Calendar.getInstance();
            todayCal.setTime(today);
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);
            today = todayCal.getTime();

            Calendar calculatedDate = Calendar.getInstance();
            calculatedDate.setTime(startDate);
            calculatedDate.set(Calendar.HOUR_OF_DAY, 0);
            calculatedDate.set(Calendar.MINUTE, 0);
            calculatedDate.set(Calendar.SECOND, 0);
            calculatedDate.set(Calendar.MILLISECOND, 0);

            int iterations = 0;
            int maxIterations = 365 * 10; // 10 years max

            // Calculate next payment date
            while (calculatedDate.getTime().before(today) && iterations < maxIterations) {
                switch (expense.getRecurrenceCycle()) {
                    case "Daily":
                        calculatedDate.add(Calendar.DAY_OF_YEAR, 1);
                        break;
                    case "Weekly":
                        calculatedDate.add(Calendar.WEEK_OF_YEAR, 1);
                        break;
                    case "Monthly":
                        calculatedDate.add(Calendar.MONTH, 1);
                        break;
                    case "Yearly":
                        calculatedDate.add(Calendar.YEAR, 1);
                        break;
                }
                iterations++;
            }

            if (iterations >= maxIterations) {
                return null;
            }

            // Check if next payment exceeds end date
            if (expense.getEndDate() != null && !expense.getEndDate().isEmpty()) {
                Date endDate = dateFormat.parse(expense.getEndDate());
                if (calculatedDate.getTime().after(endDate)) {
                    return null;
                }
            }

            return calculatedDate.getTime();

        } catch (ParseException e) {
            Log.e("RecurringActivity", "Error calculating next payment: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void onEditClick(RecurringExpense expense) {
        Intent intent = new Intent(this, AddEditRecurringActivity.class);
        intent.putExtra("EXPENSE_ID", expense.getId());
        startActivityForResult(intent, ADD_EDIT_RECURRING_REQUEST);
    }

    @Override
    public void onDeleteClick(RecurringExpense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Recurring Expense")
                .setMessage("Are you sure you want to delete this recurring expense setup? This will also **delete all previously created expenses** associated with this setup.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteRecurringExpense(expense.getId());
                    Toast.makeText(this, "Recurring setup and associated expenses deleted.", Toast.LENGTH_LONG).show();
                    loadRecurringExpenses();
                    displayRecurringSummary();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNavigation() {
        setupBottomNavigation(R.id.nav_recurring);
    }
    /*@Override
    protected void updateBottomNavigationSelection() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_recurring);
        }
    }*/
    private void displayRecurringSummary() {
        // Monthly Total
        double monthlyTotal = databaseHelper.getMonthlyRecurringExpenseTotal(loggedInUserId);
        String totalFormatted = utils.FormatUtils.formatVnd(monthlyTotal);
        tvMonthlyTotal.setText(totalFormatted);

        // Next Payment Date
        String nextPaymentDateStr = databaseHelper.getNextRecurringPaymentDate(loggedInUserId);

        if (nextPaymentDateStr != null && !nextPaymentDateStr.isEmpty()) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                Date date = inputFormat.parse(nextPaymentDateStr);
                nextPaymentDateStr = outputFormat.format(date);
            } catch (Exception e) {
                Log.e("RecurringActivity", "Error formatting date: " + e.getMessage());
            }
            tvNextPaymentDate.setText(nextPaymentDateStr);
        } else {
            tvNextPaymentDate.setText("N/A");
        }
    }
    private void setupCategoryFilter() {
        List<String> categories = databaseHelper.getAllUniqueCategoryNamesForUser(loggedInUserId);
        // Add "All" option at the beginning
        categories.add(0, "All");

        categoryFilterLayout.removeAllViews(); // Clear any existing views

        for (String category : categories) {
            TextView chip = createCategoryChip(category);
            categoryFilterLayout.addView(chip);
        }

        // Select the "All" chip by default on load
        if (categoryFilterLayout.getChildCount() > 0) {
            // Manually set selectedCategory to "All" and update selection UI
            selectedCategory = "All";
            updateChipSelection();
        }
    }

    /**
     * Creates a TextView styled as a category filter chip and sets its click listener.
     */
    private TextView createCategoryChip(String categoryName) {
        TextView chip = new TextView(this);
        chip.setText(categoryName);
        chip.setTag(categoryName); // Use Tag to store the category name

        // Layout Parameters and Styling (Assume R.dimen and R.color/R.drawable exist)
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        // Example: 8dp margin end
        params.setMarginEnd((int) getResources().getDimension(R.dimen.chip_margin_end));
        chip.setLayoutParams(params);

        // Styling: Padding
        int paddingHorizontal = (int) getResources().getDimension(R.dimen.chip_padding_horizontal);
        int paddingVertical = (int) getResources().getDimension(R.dimen.chip_padding_vertical);
        chip.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, paddingVertical);

        chip.setTextSize(14f); // 14sp
        chip.setGravity(android.view.Gravity.CENTER);

        // Set click listener
        chip.setOnClickListener(v -> {
            String newCategory = (String) v.getTag();
            if (!selectedCategory.equals(newCategory)) {
                selectedCategory = newCategory;
                // Update UI and reload data
                updateChipSelection();
                loadRecurringExpenses();
            }
        });

        return chip;
    }

    /**
     * Highlights the selected category chip and unhighlights others.
     * (Note: You need to define chip_selected_background and chip_unselected_background drawables
     * and filter_text_color resource.)
     */
    private void updateChipSelection() {
        for (int i = 0; i < categoryFilterLayout.getChildCount(); i++) {
            View view = categoryFilterLayout.getChildAt(i);
            if (view instanceof TextView) {
                TextView chip = (TextView) view;
                String category = (String) chip.getTag();

                // Set appearance based on selection state
                if (selectedCategory.equals(category)) {
                    // Selected state: Solid background, white text
                    chip.setBackgroundResource(R.drawable.chip_background_unselected);
                    // SỬA LỖI API LEVEL 23
                    chip.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                } else {
                    // Unselected state: Border/light background, primary text color
                    chip.setBackgroundResource(R.drawable.chip_background_selected);
                    // SỬA LỖI API LEVEL 23
                    chip.setTextColor(ContextCompat.getColor(this, R.color.filter_text_color));
                }
            }
        }
    }
    // NEW: Check if current user is admin (Cần thiết để hiển thị menu Admin)
    private void checkAdminStatus() {
        executorService.execute(() -> {
            // Giả định databaseHelper.isUserAdmin(loggedInUserId) tồn tại và hoạt động
            final boolean adminStatus = databaseHelper.isUserAdmin(loggedInUserId);
            mainHandler.post(() -> {
                isUserAdmin = adminStatus;
                // Force options menu to recreate with updated admin status
                invalidateOptionsMenu();
            });
        });
    }

    // Setup the Options Menu (Toolbar's 3-dot menu)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu); // Dùng menu của dashboard

        // Show admin menu item only for admins
        MenuItem adminMenuItem = menu.findItem(R.id.menu_admin_panel);
        if (adminMenuItem != null) {
            adminMenuItem.setVisible(isUserAdmin);
        }

        return true;
    }

    // Handle options menu item selection
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_admin_panel) {
            // Navigate to Admin Panel (Giả định class AdminManageUsersActivity tồn tại)
            Intent intent = new Intent(this, AdminManageUsersActivity.class);
            startActivity(intent);
            return true;
        }  else if (id == R.id.menu_logout) {
            // Logout functionality
            logoutUser();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // NEW: Logout method
    private void logoutUser() {
        SharedPreferences sharedPref = getSharedPreferences(LoginActivity.PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Đảm bảo đóng ExecutorService
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }
}