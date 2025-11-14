package com.example.cem1;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.util.Log;

import models.RecurringExpense;
import models.Category;
import java.util.ArrayList;
import java.util.List;
import models.Budget;
import models.Expense;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "ExpenseManager.db";
    private static final int DATABASE_VERSION = 7;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_EXPENSES = "expenses";
    public static final String TABLE_BUDGETS = "budgets";
    // Categories Table Constants
    public static final String TABLE_CATEGORIES = "categories";
    public static final String CATEGORY_COL_ID = "_id";
    public static final String CATEGORY_COL_USER_ID = "user_id";
    public static final String CATEGORY_COL_NAME = "name";
    public static final String CATEGORY_COL_MONTH = "month";
    // Common columns
    public static final String COLUMN_ID = "_id";

    // Users Table Columns
    public static final String USER_COL_USERNAME = "username";
    public static final String USER_COL_PASSWORD = "password"; // Stored as hash/salt in real app, but simple text for this guide
    public static final String USER_COL_ID = "user_id";
    // Expenses Table Columns
    public static final String EXPENSE_COL_ID = "_id";
    public static final String EXPENSE_COL_USER_ID = "user_id"; // Foreign Key
    public static final String EXPENSE_COL_DESCRIPTION = "description";
    public static final String EXPENSE_COL_AMOUNT = "amount";
    public static final String EXPENSE_COL_CATEGORY = "category";
    public static final String EXPENSE_COL_DATE = "date"; // Stored as text (YYYY-MM-DD)

    // Budgets Table Constants
    public static final String BUDGET_COL_USER_ID = "user_id";
    public static final String BUDGET_COL_CATEGORY = "category";
    public static final String BUDGET_COL_AMOUNT = "budget_amount";
    public static final String BUDGET_COL_MONTH = "budget_month";
    // Recurring Expenses Table Constants
    public static final String TABLE_RECURRING_EXPENSES = "recurring_expenses";
    public static final String RECURRING_COL_ID = "_id";
    public static final String RECURRING_COL_USER_ID = "user_id";
    public static final String RECURRING_COL_AMOUNT = "amount";
    public static final String RECURRING_COL_CATEGORY = "category_name";
    public static final String RECURRING_COL_DESC = "description";
    public static final String RECURRING_COL_START_DATE = "start_date";
    public static final String RECURRING_COL_END_DATE = "end_date";
    public static final String RECURRING_COL_CYCLE = "recurrence_cycle";
    public static final String RECURRING_COL_LAST_PROCESSED = "last_processed_date";

    private static final String CREATE_TABLE_RECURRING_EXPENSES = "CREATE TABLE " + TABLE_RECURRING_EXPENSES + "("
            + RECURRING_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + RECURRING_COL_USER_ID + " INTEGER NOT NULL,"
            + RECURRING_COL_AMOUNT + " REAL NOT NULL,"
            + RECURRING_COL_CATEGORY + " TEXT NOT NULL,"
            + RECURRING_COL_DESC + " TEXT,"
            + RECURRING_COL_START_DATE + " TEXT NOT NULL,"
            + RECURRING_COL_END_DATE + " TEXT,"
            + RECURRING_COL_CYCLE + " TEXT NOT NULL,"
            + RECURRING_COL_LAST_PROCESSED + " TEXT,"
            + "FOREIGN KEY(" + RECURRING_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
            + ")";
    // SQL statement to create the Users table
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + USER_COL_USERNAME + " TEXT UNIQUE,"
            + USER_COL_PASSWORD + " TEXT)"; // Ensure COLUMN_ID is the first column

    // SQL statement to create the Expenses table
    private static final String CREATE_TABLE_EXPENSES = "CREATE TABLE " + TABLE_EXPENSES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + EXPENSE_COL_USER_ID + " INTEGER,"
            + EXPENSE_COL_DESCRIPTION + " TEXT,"
            + EXPENSE_COL_AMOUNT + " REAL,"
            + EXPENSE_COL_CATEGORY + " TEXT,"
            + EXPENSE_COL_DATE + " TEXT,"
            + "FOREIGN KEY(" + EXPENSE_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")" + ")";

    //create budget table
    private static final String CREATE_TABLE_BUDGETS = "CREATE TABLE " + TABLE_BUDGETS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + BUDGET_COL_USER_ID + " INTEGER,"
            + BUDGET_COL_CATEGORY + " TEXT,"
            + BUDGET_COL_AMOUNT + " REAL,"
            + BUDGET_COL_MONTH + " TEXT,"
            // Ngân sách là duy nhất cho mỗi user, category, và tháng
            + "UNIQUE (" + BUDGET_COL_USER_ID + ", " + BUDGET_COL_CATEGORY + ", " + BUDGET_COL_MONTH + ") ON CONFLICT REPLACE,"
            + "FOREIGN KEY(" + BUDGET_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")" + ")";
    // SQL statement to create categories table
    // Sửa lại dòng tạo bảng CATEGORIES
    // SQL statement to create categories table
    private static final String CREATE_TABLE_CATEGORIES = "CREATE TABLE " + TABLE_CATEGORIES + "("
            + CATEGORY_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + CATEGORY_COL_USER_ID + " INTEGER NOT NULL,"
            + CATEGORY_COL_NAME + " TEXT NOT NULL,"
            + CATEGORY_COL_MONTH + " TEXT NOT NULL," // Cột MỚI: Lưu tháng (YYYY-MM)
            // Thay đổi ràng buộc UNIQUE: (User ID, Name, Month) phải là duy nhất
            + "UNIQUE (" + CATEGORY_COL_USER_ID + ", " + CATEGORY_COL_NAME + ", " + CATEGORY_COL_MONTH + ") ON CONFLICT REPLACE,"
            // SỬA LẠI ĐỂ THAM CHIẾU ĐẾN COLUMN_ID (_id) CỦA BẢNG USERS
            + "FOREIGN KEY(" + CATEGORY_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
            + ")";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_EXPENSES);
        db.execSQL(CREATE_TABLE_BUDGETS);
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_RECURRING_EXPENSES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if they exist and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGETS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECURRING_EXPENSES);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            // Enable foreign key constraints
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(USER_COL_USERNAME, username);
        values.put(USER_COL_PASSWORD, password); // NOTE: For production, use secure hashing!

        // Insert Row. result will be -1 if insertion failed (e.g., username already exists)
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }
    /**
     * Checks if user credentials are valid.
     * @return The User ID (_id) if successful, otherwise -1.
     */
    public long checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        long userId = -1;

        // Define selection criteria
        String selection = USER_COL_USERNAME + " = ? AND " + USER_COL_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        // Query the Users table
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID}, // Columns to return
                selection,
                selectionArgs,
                null,
                null,
                null);

        // If a match is found, move to the first row and get the ID
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        }

        cursor.close();
        db.close();
        return userId;
    }
    /**
     * Adds a new expense record to the database.
     * @return The row ID of the newly inserted row, or -1 if insertion failed.
     */
    public long addExpense(Expense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(EXPENSE_COL_USER_ID, expense.getUserId());
        values.put(EXPENSE_COL_DESCRIPTION, expense.getDescription());
        values.put(EXPENSE_COL_AMOUNT, expense.getAmount());
        values.put(EXPENSE_COL_CATEGORY, expense.getCategory());
        values.put(EXPENSE_COL_DATE, expense.getDate());

        // Inserting Row
        long result = db.insert(TABLE_EXPENSES, null, values);

        return result;
    }

    /**
     * Retrieves a list of all expenses for a specific user.
     */
    public List<Expense> getExpensesByUserId(long userId) {
        List<Expense> expenseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES +
                " WHERE " + EXPENSE_COL_USER_ID + " = " + userId +
                " ORDER BY " + EXPENSE_COL_DATE + " DESC";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DESCRIPTION));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(EXPENSE_COL_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE));

                Expense expense = new Expense(id, userId, description, amount, category, date);
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return expenseList;
    }
    public int updateExpense(Expense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Note: userId is not updated, but include it in the Expense object if needed
        values.put(EXPENSE_COL_DESCRIPTION, expense.getDescription());
        values.put(EXPENSE_COL_AMOUNT, expense.getAmount());
        values.put(EXPENSE_COL_CATEGORY, expense.getCategory());
        values.put(EXPENSE_COL_DATE, expense.getDate());

        // Updating row where COLUMN_ID matches the expense's ID
        int rowsAffected = db.update(TABLE_EXPENSES, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(expense.getId())});
        db.close();
        return rowsAffected;
    }
    public String getUsernameById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String username = null;

        // Cột cần lấy: USER_COL_USERNAME (giả định đây là cột tên người dùng)
        // Bảng: TABLE_USERS
        String selectQuery = "SELECT " + USER_COL_USERNAME + " FROM " + TABLE_USERS +
                " WHERE " + COLUMN_ID + " = ?";

        // Thực thi truy vấn với tham số userId
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            // Lấy giá trị từ cột USER_COL_USERNAME
            username = cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_USERNAME));
        }

        cursor.close();
        db.close();
        return username;
    }
// Inside DatabaseHelper.java

    // Inserts or updates a budget
    public long setBudget(Budget budget) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(BUDGET_COL_USER_ID, budget.getUserId());
        values.put(BUDGET_COL_CATEGORY, budget.getCategory());
        values.put(BUDGET_COL_AMOUNT, budget.getAmount());
        values.put(BUDGET_COL_MONTH, budget.getMonth());

        // Use CONFLICT_REPLACE to update if the budget already exists for this user/category/month
        long result = db.insertWithOnConflict(TABLE_BUDGETS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return result;
    }

    // Retrieves the budget amount for a specific user, category, and month.
    public double getBudgetAmount(long userId, String category, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        double budgetAmount = 0.0;

        // ... (query logic as provided in previous Vietnamese instruction)
        String selection = BUDGET_COL_USER_ID + " = ? AND " +
                BUDGET_COL_CATEGORY + " = ? AND " +
                BUDGET_COL_MONTH + " = ?";
        String[] selectionArgs = {String.valueOf(userId), category, month};

        Cursor cursor = db.query(TABLE_BUDGETS,
                new String[]{BUDGET_COL_AMOUNT}, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            budgetAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(BUDGET_COL_AMOUNT));
        }

        cursor.close();
        db.close();
        return budgetAmount;
    }

    // Calculates the total spending for a specific user, category, and month.
    public double getTotalSpendingForCategory(long userId, String category, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalSpending = 0.0;

        // Use LIKE to match the month (e.g., '2025-11%')
        String selectQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = " + userId
                + " AND " + EXPENSE_COL_CATEGORY + " = '" + category + "'"
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + month + "%'";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            totalSpending = cursor.getDouble(0);
        }

        cursor.close();
        db.close();
        return totalSpending;
    }

    public double getTotalMonthlySpending(long userId, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalSpending = 0.0;

        // EXPENSE_COL_DATE is assumed to store date in YYYY-MM-DD format
        String selectQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = " + userId
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + month + "%'";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            totalSpending = cursor.getDouble(0);
        }

        cursor.close();
        db.close();
        return totalSpending;
    }

    /**
     * Calculates the total budget set by the user for the given month across all categories.
     */
    public double getTotalMonthlyBudget(long userId, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalBudget = 0.0;

        String selectQuery = "SELECT SUM(" + BUDGET_COL_AMOUNT + ") FROM " + TABLE_BUDGETS
                + " WHERE " + BUDGET_COL_USER_ID + " = " + userId
                + " AND " + BUDGET_COL_MONTH + " = '" + month + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            totalBudget = cursor.getDouble(0);
        }

        cursor.close();
        db.close();
        return totalBudget;
    }
    public long addCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CATEGORY_COL_USER_ID, category.getUserId());
        values.put(CATEGORY_COL_NAME, category.getName());
        values.put(CATEGORY_COL_MONTH, category.getMonth()); // THÊM CỘT MONTH

        // Sử dụng CONFLICT_REPLACE để hành vi giống như Thêm/Cập nhật (Upsert)
        long id = db.insertWithOnConflict(TABLE_CATEGORIES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return id;
    }

    public List<Category> getAllCategoriesByUserId(long userId, String month) {
        List<Category> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_CATEGORIES
                + " WHERE " + CATEGORY_COL_USER_ID + " = ?"
                + " AND " + CATEGORY_COL_MONTH + " = ?"; // LỌC THEO THÁNG

        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId), month});

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(CATEGORY_COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(CATEGORY_COL_NAME));
                String storedMonth = cursor.getString(cursor.getColumnIndexOrThrow(CATEGORY_COL_MONTH)); // Đọc month

                // SỬ DỤNG CONSTRUCTOR MỚI
                Category category = new Category(id, userId, name, storedMonth);
                categoryList.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return categoryList;
    }

    // Cần sửa lại phương thức này để sử dụng phiên bản mới:
    public List<String> getCategoryNamesByUserId(long userId, String month) {
        List<String> names = new ArrayList<>();
        // Dùng phiên bản mới có tham số month
        List<Category> categories = getAllCategoriesByUserId(userId, month);
        for(Category cat : categories) {
            names.add(cat.getName());
        }
        return names;
    }

    public int updateCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CATEGORY_COL_NAME, category.getName());

        // updating row
        return db.update(TABLE_CATEGORIES, values,
                CATEGORY_COL_ID + " = ?",
                new String[] { String.valueOf(category.getId()) });
    }

    public void deleteCategory(long categoryId, String month) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Xóa theo ID và đảm bảo tháng khớp (để an toàn)
        db.delete(TABLE_CATEGORIES,
                CATEGORY_COL_ID + " = ? AND " + CATEGORY_COL_MONTH + " = ?",
                new String[] { String.valueOf(categoryId), month });
        db.close();
    }

    // Dùng để lấy tên danh mục từ DB, sử dụng cho AddExpenseActivity
/*
    public List<String> getCategoryNamesByUserId(long userId) {
        List<String> names = new ArrayList<>();
        List<Category> categories = getAllCategoriesByUserId(userId);
        for(Category cat : categories) {
            names.add(cat.getName());
        }
        return names;
    }

 */
    public double getTotalSpentAmount(long userId, String categoryName, String monthYYYYMM) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalSpent = 0.0;

        // Truy vấn tổng số tiền chi tiêu (SUM) cho danh mục, user và tháng hiện tại
        // SỬA ĐỔI: Thay thế STRFTIME bằng toán tử LIKE để nhất quán với các hàm tính tổng khác
        String selectQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " AND " + EXPENSE_COL_CATEGORY + " = ?"
                + " AND " + EXPENSE_COL_DATE + " LIKE ?"; // <--- ĐÃ SỬA

        Cursor cursor = db.rawQuery(selectQuery, new String[]{
                String.valueOf(userId),
                categoryName,
                // THAY THẾ: Truyền monthYYYYMM + "%" để khớp với YYYY-MM-DD
                monthYYYYMM + "%" // <--- ĐÃ SỬA
        });

        if (cursor.moveToFirst()) {
            // Giá trị SUM() sẽ ở cột 0
            totalSpent = cursor.getDouble(0);
        }

        cursor.close();
        db.close();
        return totalSpent;
    }
    public Expense getExpenseById(long expenseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Expense expense = null;

        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_ID + " = ?";

        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(expenseId)});

        if (cursor.moveToFirst()) {
            long userId = cursor.getLong(cursor.getColumnIndexOrThrow(EXPENSE_COL_USER_ID));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DESCRIPTION));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(EXPENSE_COL_AMOUNT));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE));

            // Giả định constructor Expense(id, userId, description, amount, category, date)
            expense = new Expense(expenseId, userId, description, amount, category, date);
        }
        cursor.close();
        db.close();
        return expense;
    }
    /**
     * Deletes an expense record from the database.
     * @return The number of rows affected (should be 1 if successful, 0 otherwise).
     */
    public int deleteExpense(long expenseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_EXPENSES,
                EXPENSE_COL_ID + " = ?",
                new String[]{String.valueOf(expenseId)});
        db.close();
        return rowsAffected;
    }
    public List<Expense> getAllExpenses(long userId) {
        List<Expense> expenseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Select all expenses for the user, ordered by date descending (YYYY-MM-DD)
        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = " + userId
                + " ORDER BY " + EXPENSE_COL_DATE + " DESC";

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DESCRIPTION));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(EXPENSE_COL_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE));

                // Assuming Expense model has a constructor with ID
                Expense expense = new Expense(id, userId, description, amount, category, date);
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return expenseList;
    }
    public List<Expense> getExpensesByMonth(long userId, String monthKey) {
        List<Expense> expenseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Lọc theo EXPENSE_COL_DATE bắt đầu bằng monthKey (ví dụ: '2025-10%')
        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = " + userId
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + monthKey + "%'"
                + " ORDER BY " + EXPENSE_COL_DATE + " DESC";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DESCRIPTION));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(EXPENSE_COL_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE));

                Expense expense = new Expense(id, userId, description, amount, category, date);
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return expenseList;
    }
    public long addRecurringExpense(RecurringExpense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(RECURRING_COL_USER_ID, expense.getUserId());
        values.put(RECURRING_COL_AMOUNT, expense.getAmount());
        values.put(RECURRING_COL_CATEGORY, expense.getCategoryName());
        values.put(RECURRING_COL_DESC, expense.getDescription());
        values.put(RECURRING_COL_START_DATE, expense.getStartDate());
        values.put(RECURRING_COL_END_DATE, expense.getEndDate());
        values.put(RECURRING_COL_CYCLE, expense.getRecurrenceCycle());

        // Logic tạo khoản chi tiêu đầu tiên (Initial Deduction Logic)
        String deductionDate = expense.getStartDate();
        String currentMonthYYYYMM = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        String startMonthYYYYMM = deductionDate.substring(0, 7);

        // 1. Khởi tạo LastProcessedDate. Mặc định là null (cho trường hợp StartDate ở quá khứ)
        String lastProcessedDate = null;

        // SỬA LỖI: Chỉ tạo expense "Initial" nếu StartDate nằm trong THÁNG HIỆN TẠI.
        // Nếu StartDate là tháng quá khứ (Aug), KHÔNG tạo Initial Expense và lastProcessedDate vẫn là null.
        // Điều này buộc processRecurringExpenses() phải bắt đầu từ StartDate.
        if (startMonthYYYYMM.equals(currentMonthYYYYMM)) {
            // StartDate là tháng hiện tại (vd: Nov 15th) -> Tạo Initial Expense.
            Expense initialExpense = new Expense(
                    expense.getUserId(),
                    expense.getDescription() + " (Recurring Initial)",
                    expense.getAmount(),
                    expense.getCategoryName(),
                    deductionDate
            );
            addExpense(initialExpense);
            // Cập nhật LastProcessedDate là ngày được xử lý đầu tiên
            lastProcessedDate = deductionDate;
        }

        // 2. Cập nhật LastProcessedDate vào ContentValues
        values.put(RECURRING_COL_LAST_PROCESSED, lastProcessedDate);
        expense.setLastProcessedDate(lastProcessedDate); // Cập nhật model

        // 3. Lưu Recurring Expense vào DB
        long result = -1;
        try {
            result = db.insert(TABLE_RECURRING_EXPENSES, null, values);
            if (result == -1) {
                Log.e("DB_ERROR", "Insertion failed for Recurring Expense.");
            } else {
                Log.d("DB_SUCCESS", "Recurring Expense inserted with ID: " + result);
            }
        } catch (Exception e) {
            Log.e("DB_EXCEPTION", "Error inserting Recurring Expense", e);
        } finally {
            db.close();
        }
        return result;
    }
    public List<RecurringExpense> getAllRecurringExpenses(long userId) {
        List<RecurringExpense> recList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_RECURRING_EXPENSES
                + " WHERE " + RECURRING_COL_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(RECURRING_COL_ID));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(RECURRING_COL_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_CATEGORY));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_DESC));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_START_DATE));

                // FIX 1: THÊM DÒNG ĐỌC END DATE
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_END_DATE));

                String cycle = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_CYCLE));
                // Cần kiểm tra NULL cho lastProcessedDate vì nó có thể là null khi tạo mới
                String lastProcessedDate = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_LAST_PROCESSED));


                // FIX 2: GỌI CONSTRUCTOR 9 THAM SỐ (Bao gồm endDate)
                // Constructor: (id, userId, amount, category, desc, startDate, endDate, cycle, lastProcessedDate)
                RecurringExpense rec = new RecurringExpense(id, userId, amount, category, desc, startDate, endDate, cycle, lastProcessedDate);
                recList.add(rec);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return recList;
    }

    public int updateRecurringExpense(RecurringExpense rec) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(RECURRING_COL_AMOUNT, rec.getAmount());
        values.put(RECURRING_COL_CATEGORY, rec.getCategoryName());
        values.put(RECURRING_COL_DESC, rec.getDescription());
        values.put(RECURRING_COL_START_DATE, rec.getStartDate());
        values.put(RECURRING_COL_END_DATE, rec.getEndDate());
        values.put(RECURRING_COL_CYCLE, rec.getRecurrenceCycle());

        // THÊM DÒNG NÀY ĐỂ CÓ THỂ CẬP NHẬT LAST_PROCESSED_DATE THÀNH NULL
        if (rec.getLastProcessedDate() != null) {
            values.put(RECURRING_COL_LAST_PROCESSED, rec.getLastProcessedDate());
        } else {
            // Sử dụng null để xóa giá trị trong DB
            values.putNull(RECURRING_COL_LAST_PROCESSED);
        }

        int rowsAffected = db.update(TABLE_RECURRING_EXPENSES, values,
                RECURRING_COL_ID + " = ?",
                new String[] { String.valueOf(rec.getId()) });
        db.close();
        return rowsAffected;
    }

    public void updateRecurringExpenseLastProcessedDate(long id, String newDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(RECURRING_COL_LAST_PROCESSED, newDate);

        db.update(TABLE_RECURRING_EXPENSES, values,
                RECURRING_COL_ID + " = ?",
                new String[] { String.valueOf(id) });
        db.close();
    }

    public void deleteRecurringExpense(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RECURRING_EXPENSES,
                RECURRING_COL_ID + " = ?",
                new String[] { String.valueOf(id) });
        db.close();
    }

    public int processRecurringExpenses(long userId, String currentDate) {
        int createdCount = 0;
        SQLiteDatabase db = this.getWritableDatabase();

        List<RecurringExpense> recurringExpenses = getAllRecurringExpenses(userId);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        try {
            Date today = dateFormat.parse(currentDate);

            for (RecurringExpense rec : recurringExpenses) {

                // Xác định ngày bắt đầu xử lý
                Date startDate;
                if (rec.getLastProcessedDate() != null) {
                    startDate = dateFormat.parse(rec.getLastProcessedDate());
                } else {
                    // Nếu LastProcessedDate là null (khởi tạo từ quá khứ), bắt đầu từ StartDate
                    startDate = dateFormat.parse(rec.getStartDate());
                }

                // Thiết lập Calendar để tính toán ngày kế tiếp
                Calendar nextDate = Calendar.getInstance();
                nextDate.setTime(startDate);

                // 🚨 SỬA LỖI THIẾU THÁNG 8: Xác định ngày cần xử lý TIẾP THEO.
                // Nếu LastProcessedDate TỒN TẠI (tức là đã có lần xử lý trước),
                // ta cần chuyển nextDate sang chu kỳ TIẾP THEO để bắt đầu lặp.
                if (rec.getLastProcessedDate() != null) {
                    switch (rec.getRecurrenceCycle()) {
                        case "Daily":
                            nextDate.add(Calendar.DAY_OF_MONTH, 1);
                            break;
                        case "Weekly":
                            nextDate.add(Calendar.WEEK_OF_YEAR, 1);
                            break;
                        case "Monthly":
                            nextDate.add(Calendar.MONTH, 1);
                            break;
                        case "Yearly":
                            nextDate.add(Calendar.YEAR, 1);
                            break;
                    }
                }

                // Lặp và tạo chi tiêu cho đến ngày hôm nay
                while (!nextDate.getTime().after(today) && (rec.getEndDate() == null || nextDate.getTime().before(dateFormat.parse(rec.getEndDate())) || nextDate.getTime().equals(dateFormat.parse(rec.getEndDate())))) {

                    // 1. Tạo chi tiêu mới (Expense)
                    String dateString = dateFormat.format(nextDate.getTime());

                    // Thêm ghi chú (Recurring) vào mô tả
                    String recurringDescription = rec.getDescription() + " (Recurring)";

                    Expense newExpense = new Expense(userId, recurringDescription, rec.getAmount(), rec.getCategoryName(), dateString);
                    addExpense(newExpense);
                    createdCount++;

                    // 2. Chuyển sang chu kỳ tiếp theo
                    switch (rec.getRecurrenceCycle()) {
                        case "Daily":
                            nextDate.add(Calendar.DAY_OF_MONTH, 1);
                            break;
                        case "Weekly":
                            nextDate.add(Calendar.WEEK_OF_YEAR, 1);
                            break;
                        case "Monthly":
                            nextDate.add(Calendar.MONTH, 1);
                            break;
                        case "Yearly":
                            nextDate.add(Calendar.YEAR, 1);
                            break;
                    }
                }

                // 3. Cập nhật LastProcessedDate
                // 🚨 SỬA LỖI NPE: Kiểm tra nếu LastProcessedDate là null HOẶC khác currentDate.
                // Ta dùng currentDate.equals() để đảm bảo không gọi equals() trên một biến null.
                if (rec.getLastProcessedDate() == null || !currentDate.equals(rec.getLastProcessedDate())) {
                    updateRecurringExpenseLastProcessedDate(rec.getId(), currentDate);
                }
            }

        } catch (ParseException e) {
            e.printStackTrace();
        } finally {
            db.close();
        }

        return createdCount;
    }

    /**
     * Kiểm tra xem chi tiêu với thông tin tương tự đã được tạo trong ngày này chưa.
     * Dùng để tránh tạo trùng lặp khi chạy processRecurringExpenses nhiều lần trong 1 ngày.
     */
    private boolean isExpenseAlreadyCreated(long userId, double amount, String category, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT 1 FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " AND " + EXPENSE_COL_AMOUNT + " = ?"
                + " AND " + EXPENSE_COL_CATEGORY + " = ?"
                + " AND " + EXPENSE_COL_DATE + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{
                String.valueOf(userId), String.valueOf(amount), category, date
        });

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }
    public RecurringExpense getRecurringExpenseById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_RECURRING_EXPENSES
                + " WHERE " + RECURRING_COL_ID + " = ?";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(id)});

        RecurringExpense rec = null;
        if (cursor.moveToFirst()) {
            long userId = cursor.getLong(cursor.getColumnIndexOrThrow(RECURRING_COL_USER_ID));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(RECURRING_COL_AMOUNT));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_CATEGORY));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_DESC));
            String startDate = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_START_DATE));

            // FIX: Đọc endDate từ Cursor
            String endDate = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_END_DATE));

            String cycle = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_CYCLE));
            String lastProcessed = cursor.getString(cursor.getColumnIndexOrThrow(RECURRING_COL_LAST_PROCESSED));

            // FIX: Gọi constructor 9 tham số (id, userId, amount, category, desc, startDate, endDate, cycle, lastProcessed)
            rec = new RecurringExpense(id, userId, amount, category, desc, startDate, endDate, cycle, lastProcessed);
        }
        cursor.close();
        // Đảm bảo đóng DB nếu nó được mở trong phương thức này
        db.close();
        return rec;
    }

}
