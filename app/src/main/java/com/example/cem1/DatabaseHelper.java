package com.example.cem1;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.util.Log;
import models.CategoryReport;
import models.Notification;
import models.RecurringExpense;
import models.Category;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import models.Budget;
import models.Expense;
import models.User;
import models.CategoryBudgetStatus;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import  utils.FormatUtils;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "ExpenseManager.db";
    private static final int DATABASE_VERSION = 14;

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
    public static final String USER_COL_ROLE = "role";
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_USER = "user";
    public static final String USER_COL_IS_DELETED = "is_deleted";
    public static final String USER_COL_DELETED_AT = "deleted_at";
    // Default Admin Credentials
    private static final String DEFAULT_ADMIN_USERNAME = "admin@expense.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin@123"; // Change this in production!
    // Thêm 2 hằng số mới
    public static final String USER_COL_FIRST_NAME = "first_name"; // <-- Hằng số MỚI
    public static final String USER_COL_LAST_NAME = "last_name";   // <-- Hằng số MỚI
    // Expenses Table Columns
    public static final String EXPENSE_COL_ID = "_id";
    public static final String EXPENSE_COL_USER_ID = "user_id"; // Foreign Key
    public static final String EXPENSE_COL_DESCRIPTION = "description";
    public static final String EXPENSE_COL_AMOUNT = "amount";
    public static final String EXPENSE_COL_CATEGORY = "category";
    public static final String EXPENSE_COL_DATE = "date"; // Stored as text (YYYY-MM-DD)
    public static final String EXPENSE_COL_RECURRING_ID = "recurring_id"; // <-- CỘT MỚI

    // Budgets Table Constants
    public static final String BUDGET_COL_USER_ID = "user_id";
    public static final String BUDGET_COL_CATEGORY = "category";
    public static final String BUDGET_COL_AMOUNT = "budget_amount";
    public static final String BUDGET_COL_MONTH = "budget_month";
    // BỔ SUNG CÁC HẰNG SỐ CỦA BẢNG BUDGET TẠI ĐÂY:
    public static final String BUDGET_COL_ID = "_id";

    public static final String BUDGET_COL_CATEGORY_NAME = "category_name";

    public static final String BUDGET_COL_PERIOD_KEY = "period_key";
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
    // Notifications Table Constants
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String NOTIFICATION_COL_ID = "_id";
    public static final String NOTIFICATION_COL_USER_ID = "user_id";
    public static final String NOTIFICATION_COL_TYPE = "type"; // Budget, Recurring
    public static final String NOTIFICATION_COL_SHORT_TITLE = "short_title";
    public static final String NOTIFICATION_COL_DESCRIPTION = "description";
    public static final String NOTIFICATION_COL_TIMESTAMP = "timestamp"; // YYYY-MM-DD HH:MM:SS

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
    // Update CREATE_TABLE_USERS to include role column:
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + USER_COL_USERNAME + " TEXT UNIQUE,"
            + USER_COL_FIRST_NAME + " TEXT,"
            + USER_COL_LAST_NAME + " TEXT,"
            + USER_COL_PASSWORD + " TEXT,"
            + USER_COL_ROLE + " TEXT DEFAULT 'user',"
            + "is_deleted INTEGER DEFAULT 0,"
            + "deleted_at TEXT)";

    // SQL statement to create the Expenses table
    private static final String CREATE_TABLE_EXPENSES = "CREATE TABLE " + TABLE_EXPENSES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + EXPENSE_COL_USER_ID + " INTEGER,"
            + EXPENSE_COL_DESCRIPTION + " TEXT,"
            + EXPENSE_COL_AMOUNT + " REAL,"
            + EXPENSE_COL_CATEGORY + " TEXT,"
            + EXPENSE_COL_DATE + " TEXT,"
            + EXPENSE_COL_RECURRING_ID + " INTEGER,"
            + "FOREIGN KEY(" + EXPENSE_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")" + ")";

    //create budget table
    private static final String CREATE_TABLE_BUDGETS = "CREATE TABLE " + TABLE_BUDGETS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + BUDGET_COL_USER_ID + " INTEGER,"
            + BUDGET_COL_CATEGORY + " TEXT,"
            + BUDGET_COL_AMOUNT + " REAL,"
            + BUDGET_COL_MONTH + " TEXT,"
            + "UNIQUE (" + BUDGET_COL_USER_ID + ", " + BUDGET_COL_CATEGORY + ", " + BUDGET_COL_MONTH + ") ON CONFLICT REPLACE,"
            + "FOREIGN KEY(" + BUDGET_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")" + ")";


    // SQL statement to create categories table
    private static final String CREATE_TABLE_CATEGORIES = "CREATE TABLE " + TABLE_CATEGORIES + "("
            + CATEGORY_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + CATEGORY_COL_USER_ID + " INTEGER NOT NULL,"
            + CATEGORY_COL_NAME + " TEXT NOT NULL,"
            + CATEGORY_COL_MONTH + " TEXT NOT NULL,"
            + "UNIQUE (" + CATEGORY_COL_USER_ID + ", " + CATEGORY_COL_NAME + ", " + CATEGORY_COL_MONTH + ") ON CONFLICT REPLACE,"
            + "FOREIGN KEY(" + CATEGORY_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
            + ")";

    private static final String CREATE_TABLE_NOTIFICATIONS = "CREATE TABLE " + TABLE_NOTIFICATIONS + "("
            + NOTIFICATION_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + NOTIFICATION_COL_USER_ID + " INTEGER NOT NULL,"
            + NOTIFICATION_COL_TYPE + " TEXT NOT NULL,"
            + NOTIFICATION_COL_SHORT_TITLE + " TEXT NOT NULL,"
            + NOTIFICATION_COL_DESCRIPTION + " TEXT,"
            + NOTIFICATION_COL_TIMESTAMP + " TEXT NOT NULL,"
            + "FOREIGN KEY(" + NOTIFICATION_COL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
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
        db.execSQL(CREATE_TABLE_NOTIFICATIONS);
        // Create default admin account
        createDefaultAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if they exist and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGETS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECURRING_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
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
    // Update addUser method to include role (default: user)
    public boolean addUser(String username, String password, String firstName, String lastName) {
        return addUser(username, password, firstName, lastName, ROLE_USER);
    }

    public boolean addUser(String username, String password, String firstName, String lastName, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        String hashedPassword = PasswordHasher.hashPassword(password);

        values.put(USER_COL_USERNAME, username);
        values.put(USER_COL_PASSWORD, hashedPassword);
        values.put(USER_COL_FIRST_NAME, firstName);
        values.put(USER_COL_LAST_NAME, lastName);
        values.put(USER_COL_ROLE, role);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }
    /**
     * Checks if user credentials are valid.
     * @return The User ID (_id) if successful, otherwise -1.
     */
    public long checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        long userId = -1;
        String hashedPassword = null;

        // 1. TRUY VẤN: Lấy ID và Mật khẩu băm (hashed password) theo tên người dùng
        // ✅ THÊM ĐIỀU KIỆN: is_deleted = 0
        String selection = USER_COL_USERNAME + " = ? AND " + USER_COL_IS_DELETED + " = 0";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID, USER_COL_PASSWORD},
                selection,
                selectionArgs,
                null,
                null,
                null);

        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
            hashedPassword = cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_PASSWORD));
        }
        cursor.close();

        // 2. SO SÁNH: Chỉ thực hiện so sánh băm nếu tìm thấy người dùng
        if (userId != -1 && hashedPassword != null) {
            if (password.equals(hashedPassword)) {
                return userId;
            }
        }

        return -1;
    }
    /**
     * Adds a new expense record to the database.
     * @return The row ID of the newly inserted row, or -1 if insertion failed.
     */
    public long addExpense(Expense expense, Long recurringId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(EXPENSE_COL_USER_ID, expense.getUserId());
        values.put(EXPENSE_COL_DESCRIPTION, expense.getDescription());
        values.put(EXPENSE_COL_AMOUNT, expense.getAmount());
        values.put(EXPENSE_COL_CATEGORY, expense.getCategory());
        values.put(EXPENSE_COL_DATE, expense.getDate());
        // LƯU CỘT MỚI
        if (recurringId != null && recurringId > 0) {
            values.put(EXPENSE_COL_RECURRING_ID, recurringId);
        } else {
            values.putNull(EXPENSE_COL_RECURRING_ID);
        }

        long result = db.insert(TABLE_EXPENSES, null, values);

        // ⭐ LOGIC TẠO THÔNG BÁO BUDGET
        if (result != -1) {
            String monthKey = expense.getDate().substring(0, 7); // Lấy YYYY-MM
            checkAndCreateBudgetNotifications(expense.getUserId(), expense.getCategory(), monthKey);
        }
        return result;

    }

    // Giữ lại phương thức cũ cho các khoản chi tiêu thủ công (sẽ gọi phương thức mới)
    public long addExpense(Expense expense) {
        return addExpense(expense, null);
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

                // THÊM: Đọc EXPENSE_COL_RECURRING_ID
                Long recurringId = null;
                int recurringIdIndex = cursor.getColumnIndex(EXPENSE_COL_RECURRING_ID);
                if (recurringIdIndex != -1 && !cursor.isNull(recurringIdIndex)) {
                    recurringId = cursor.getLong(recurringIdIndex);
                }

                // SỬ DỤNG CONSTRUCTOR MỚI
                Expense expense = new Expense(id, userId, description, amount, category, date, recurringId); // <-- ĐÃ SỬA
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }

        cursor.close();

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

        return rowsAffected;
    }
    public User getUserById(long userId) {
        User user = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        // ✅ THÊM ĐIỀU KIỆN: AND is_deleted = 0
        String selectQuery = "SELECT * FROM " + TABLE_USERS +
                " WHERE " + COLUMN_ID + " = ? AND " + USER_COL_IS_DELETED + " = 0";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                user = new User();
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int usernameIndex = cursor.getColumnIndex(USER_COL_USERNAME);
                int passwordIndex = cursor.getColumnIndex(USER_COL_PASSWORD);
                int firstNameIndex = cursor.getColumnIndex(USER_COL_FIRST_NAME);
                int lastNameIndex = cursor.getColumnIndex(USER_COL_LAST_NAME);

                user.setId(cursor.getLong(idIndex));
                user.setUsername(cursor.getString(usernameIndex));
                user.setPassword(cursor.getString(passwordIndex));
                user.setFirstName(cursor.getString(firstNameIndex));
                user.setLastName(cursor.getString(lastNameIndex));
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting user by ID: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return user;
    }
    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USER_COL_FIRST_NAME, user.getFirstName());
        values.put(USER_COL_LAST_NAME, user.getLastName());

        // Chỉ cập nhật mật khẩu nếu nó không rỗng (giả định người dùng chỉ đặt mật khẩu mới nếu họ nhập vào)
        if (user.getPassword() != null && !user.getPassword().isEmpty() && user.getPassword().length() > 0) {
            // LƯU Ý: TRONG ỨNG DỤNG THỰC TẾ CẦN PHẢI HASH MẬT KHẨU Ở ĐÂY
            values.put(USER_COL_PASSWORD, user.getPassword());
        }

        int rowsAffected = 0;
        try {
            rowsAffected = db.update(TABLE_USERS, values, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(user.getId())});
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating user: " + e.getMessage());
        }
        // db.close(); // SQLiteOpenHelper tự quản lý việc đóng
        return rowsAffected > 0;
    }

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

        return result;
    }

    // Retrieves the budget amount for a specific user, category, and month.
    public double getBudgetAmount(long userId, String category, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        double budgetAmount = 0.0;

        String selection = BUDGET_COL_USER_ID + " = ? AND " +
                BUDGET_COL_CATEGORY + " = ? AND " +
                BUDGET_COL_MONTH + " = ?";
        String[] selectionArgs = {String.valueOf(userId), category, month};

        Cursor cursor = db.query(TABLE_BUDGETS,
                new String[]{BUDGET_COL_AMOUNT},
                selection,
                selectionArgs,
                null,
                null,
                null);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            // Đảm bảo lấy đúng cột BUDGET_COL_AMOUNT
            budgetAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(BUDGET_COL_AMOUNT));
        }

        cursor.close();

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
                Long recurringId = null;
                int recurringIdIndex = cursor.getColumnIndex(EXPENSE_COL_RECURRING_ID);
                if (recurringIdIndex != -1 && !cursor.isNull(recurringIdIndex)) {
                    recurringId = cursor.getLong(recurringIdIndex);
                }

                Expense expense = new Expense(id, userId, description, amount, category, date,recurringId);
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();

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

        // 1. Khởi tạo LastProcessedDate và Insert trước để lấy ID
        String lastProcessedDate = null;
        values.put(RECURRING_COL_LAST_PROCESSED, (String) null); // Tạm thời để null

        // THỰC HIỆN INSERT ĐẦU TIÊN ĐỂ LẤY ID
        long recurringId = -1;
        try {
            recurringId = db.insert(TABLE_RECURRING_EXPENSES, null, values);
            if (recurringId == -1) {
                Log.e("DB_ERROR", "Insertion failed for Recurring Expense.");
                return -1;
            } else {
                expense.setId(recurringId); // Cập nhật ID cho đối tượng model
                Log.d("DB_SUCCESS", "Recurring Expense inserted with ID: " + recurringId);
                // ⭐ LOGIC TẠO THÔNG BÁO RECURRING ADDED
                String recName = expense.getDescription();
                String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
                Notification recNotification = new Notification(
                        expense.getUserId(),
                        Notification.TYPE_RECURRING,
                        "Recurring Expense Added: " + recName, // Tiêu đề có tên khoản chi
                        "A new recurring expense for '" + recName + "' (" + expense.getRecurrenceCycle() + ") has been set up.", // Mô tả có tên khoản chi
                        currentTime
                );
                // Dùng db đã mở để thêm thông báo
                addNotification(recNotification); // Cần tạo phiên bản phương thức này không tự đóng db
            }
        } catch (Exception e) {
            Log.e("DB_EXCEPTION", "Error inserting Recurring Expense", e);
            return -1;
        }

        // ---

        // 2. Logic tạo khoản chi tiêu đầu tiên (Initial Deduction Logic)
        String deductionDate = expense.getStartDate();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        long expenseResult = -1; // Biến để lưu kết quả thêm expense

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date startDate = sdf.parse(expense.getStartDate());
            Date today = sdf.parse(currentDate);

            // CHỈ tạo expense và update last_processed_date nếu start date <= hôm nay
            if (!startDate.after(today)) {
                // Start date đã qua hoặc là hôm nay -> Tạo Initial Expense
                Expense initialExpense = new Expense(
                        expense.getUserId(),
                        expense.getDescription() + " (Recurring Initial)",
                        expense.getAmount(),
                        expense.getCategoryName(),
                        expense.getStartDate() // Dùng start date, không phải current date
                );

                // LƯU KẾT QUẢ ADD EXPENSE
                expenseResult = addExpense(initialExpense, recurringId);

                if (expenseResult != -1) {
                    // Thành công: Cập nhật LastProcessedDate là start date
                    lastProcessedDate = expense.getStartDate();

                    // ⭐ BỔ SUNG LOGIC TẠO THÔNG BÁO "RECURRING EXPENSE PROCESSED"
                    String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
                    String recName = expense.getDescription(); // Sử dụng mô tả của Recurring Expense
                    String title = String.format("Recurring Expense Processed: %s", recName);
                    // Giả sử có lớp tiện ích FormatUtils hoặc thay bằng giá trị chuỗi cố định
                    String amountString = String.valueOf(expense.getAmount());
                    String description = String.format(Locale.US, "The recurring expense '%s' for %s on %s has been automatically added.",
                            recName, amountString, expense.getStartDate());

                    Notification processedNotification = new Notification(
                            expense.getUserId(), // Lấy User ID từ expense
                            Notification.TYPE_RECURRING,
                            title,
                            description,
                            currentTime
                    );
                    addNotification(processedNotification); // Tạo thông báo

                    Log.d("DB_RECURRING", "Created initial expense AND Processed Notification with last_processed: " + lastProcessedDate);
                } else {
                    // Thêm expense thất bại (có thể log thêm lỗi)
                    lastProcessedDate = null;
                }
            } else {
                // Start date trong tương lai -> KHÔNG tạo expense, để last_processed = NULL
                lastProcessedDate = null;
                Log.d("DB_RECURRING", "Start date is in future, last_processed set to NULL");
            }
        } catch (ParseException e) {
            Log.e("DB_ERROR", "Error parsing dates in addRecurringExpense", e);
            lastProcessedDate = null;
        }

        // ---

        // 3. Cập nhật lại LastProcessedDate vào bản ghi Recurring Expense (sử dụng UPDATE)
        values.clear(); // Xóa ContentValues cũ
        values.put(RECURRING_COL_LAST_PROCESSED, lastProcessedDate);
        expense.setLastProcessedDate(lastProcessedDate); // Cập nhật model

        // Update bản ghi vừa tạo
        db.update(TABLE_RECURRING_EXPENSES, values,
                RECURRING_COL_ID + " = ?",
                new String[]{String.valueOf(recurringId)});


        return recurringId;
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

        return recList;
    }

    // Trong DatabaseHelper.java

    public int updateRecurringExpense(RecurringExpense rec) {
        RecurringExpense oldRec = getRecurringExpenseById(rec.getId());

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
// 2. [CODE MỚI] Tạo thông báo nếu ngày bắt đầu hoặc ngày kết thúc thay đổi
        if (rowsAffected > 0 && oldRec != null) {
            String title = null;
            String description = null;
            String currentTime = getCurrentTimestamp();

            // Kiểm tra thay đổi Start Date
            if (!oldRec.getStartDate().equals(rec.getStartDate())) {
                title = "Recurring Start Date Changed";
                description = String.format(Locale.US,
                        "Start date for '%s' was updated from %s to %s.",
                        oldRec.getDescription(), oldRec.getStartDate(), rec.getStartDate());
            }

            // Kiểm tra thay đổi End Date (bao gồm chuyển từ NULL sang giá trị hoặc ngược lại)
            String oldEndDate = oldRec.getEndDate() == null ? "None" : oldRec.getEndDate();
            String newEndDate = rec.getEndDate() == null ? "None" : rec.getEndDate();

            if (!oldEndDate.equals(newEndDate)) {
                if (title == null) {
                    title = "Recurring End Date Changed";
                    description = String.format(Locale.US,
                            "End date for '%s' was updated from %s to %s.",
                            oldRec.getDescription(), oldEndDate, newEndDate);
                } else {
                    // Nếu cả hai đều thay đổi, nối thông báo.
                    title = "Recurring Dates Updated";
                    description += String.format(Locale.US,
                            " Also, the end date was changed from %s to %s.",
                            oldEndDate, newEndDate);
                }
            }

            if (title != null) {
                Notification notification = new Notification(
                        rec.getUserId(),
                        Notification.TYPE_RECURRING,
                        title,
                        description,
                        currentTime
                );
                addNotification(notification);
            }
        }
        return rowsAffected;
    }

    public void updateRecurringExpenseLastProcessedDate(long id, String newDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(RECURRING_COL_LAST_PROCESSED, newDate);

        db.update(TABLE_RECURRING_EXPENSES, values,
                RECURRING_COL_ID + " = ?",
                new String[] { String.valueOf(id) });

    }

    public int deleteRecurringExpense(long recurringId) {
        RecurringExpense rec = getRecurringExpenseById(recurringId);
        if (rec == null) return 0;

        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = 0;
        db.beginTransaction();
        try {
            String currentTime = getCurrentTimestamp();
            Notification notification = new Notification(
                    rec.getUserId(),
                    Notification.TYPE_RECURRING,
                    "Recurring Expense Deleted",
                    String.format(Locale.US, "The recurring expense for '%s' (%s, %s) has been deleted.",
                            rec.getDescription(), rec.getCategoryName(), formatCurrency(rec.getAmount())),
                    currentTime
            );
            addNotification(notification);

            int expensesDeleted = deleteExpensesByRecurringId(recurringId);

            rowsAffected = db.delete(TABLE_RECURRING_EXPENSES,
                    RECURRING_COL_ID + " = ?",
                    new String[]{String.valueOf(recurringId)});

            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting recurring expense: " + e.getMessage());
        } finally {
            db.endTransaction();
        }
        return rowsAffected;
    }

    // Modified processRecurringExpenses() notification description to use formatCurrency(...)
    public int processRecurringExpenses(long userId, String currentDate) {
        int createdCount = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        List<RecurringExpense> recurringExpenses = getAllRecurringExpenses(userId);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        try {
            Date today = dateFormat.parse(currentDate);
            for (RecurringExpense rec : recurringExpenses) {
                Date startDate;
                if (rec.getLastProcessedDate() != null) {
                    startDate = dateFormat.parse(rec.getLastProcessedDate());
                } else {
                    startDate = dateFormat.parse(rec.getStartDate());
                }
                Calendar nextDate = Calendar.getInstance();
                nextDate.setTime(startDate);
                if (rec.getLastProcessedDate() != null) {
                    switch (rec.getRecurrenceCycle()) {
                        case "Daily": nextDate.add(Calendar.DAY_OF_MONTH, 1); break;
                        case "Weekly": nextDate.add(Calendar.WEEK_OF_YEAR, 1); break;
                        case "Monthly": nextDate.add(Calendar.MONTH, 1); break;
                        case "Yearly": nextDate.add(Calendar.YEAR, 1); break;
                    }
                }

                while (!nextDate.getTime().after(today) &&
                        (rec.getEndDate() == null || !nextDate.getTime().after(dateFormat.parse(rec.getEndDate())))) {

                    String dateString = dateFormat.format(nextDate.getTime());
                    String recurringDescription = rec.getDescription() + " (Recurring)";

                    if (!isExpenseAlreadyCreated(userId, rec.getAmount(), rec.getCategoryName(), dateString)) {
                        Expense newExpense = new Expense(userId, recurringDescription, rec.getAmount(), rec.getCategoryName(), dateString);
                        long newExpenseId = addExpense(newExpense, rec.getId());

                        if (newExpenseId != -1) {
                            createdCount++;
                            String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
                            String recName = rec.getDescription();
                            String title = String.format("Recurring Expense Processed: %s", recName);
                            String description = String.format(Locale.US,
                                    "The recurring expense '%s' for %s on %s has been automatically added.",
                                    recName, formatCurrency(rec.getAmount()), dateString);

                            Notification processedNotification = new Notification(
                                    userId,
                                    Notification.TYPE_RECURRING,
                                    title,
                                    description,
                                    currentTime
                            );
                            addNotification(processedNotification);
                        }
                    }

                    switch (rec.getRecurrenceCycle()) {
                        case "Daily": nextDate.add(Calendar.DAY_OF_MONTH, 1); break;
                        case "Weekly": nextDate.add(Calendar.WEEK_OF_YEAR, 1); break;
                        case "Monthly": nextDate.add(Calendar.MONTH, 1); break;
                        case "Yearly": nextDate.add(Calendar.YEAR, 1); break;
                    }
                }

                ContentValues values = new ContentValues();
                String newLastProcessedDate = dateFormat.format(today);
                values.put(RECURRING_COL_LAST_PROCESSED, newLastProcessedDate);
                db.update(TABLE_RECURRING_EXPENSES, values, RECURRING_COL_ID + " = ?", new String[]{String.valueOf(rec.getId())});
            }
        } catch (ParseException e) {
            Log.e("DB_ERROR", "Date parsing error in processRecurringExpenses: " + e.getMessage());
        }
        return createdCount;
    }
    public int deleteExpensesByRecurringId(long recurringId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Xóa tất cả các chi tiêu có EXPENSE_COL_RECURRING_ID khớp với recurringId
        int rowsAffected = db.delete(TABLE_EXPENSES,
                EXPENSE_COL_RECURRING_ID + " = ?",
                new String[]{String.valueOf(recurringId)});

        return rowsAffected;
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

        return rec;
    }
    public List<Expense> getExpensesByMonthAndCategory(long userId, String monthKey, String categoryName) {
        List<Expense> expenseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?";

        List<String> selectionArgs = new ArrayList<>();
        selectionArgs.add(String.valueOf(userId));

        // Lọc theo Tháng (YYYY-MM)
        if (monthKey != null && !monthKey.isEmpty()) {
            selectQuery += " AND " + EXPENSE_COL_DATE + " LIKE ?";
            selectionArgs.add(monthKey + "%");
        }

        // Lọc theo Danh mục
        if (categoryName != null && !categoryName.isEmpty()) {
            selectQuery += " AND " + EXPENSE_COL_CATEGORY + " = ?";
            selectionArgs.add(categoryName);
        }

        selectQuery += " ORDER BY " + EXPENSE_COL_DATE + " DESC";

        // --- THÊM LOG TRƯỚC KHI CHẠY rawQuery ---
        Log.d("DB", "getExpensesByMonthAndCategory(): userId=" + userId +
                ", month=" + monthKey + ", category=" + categoryName);
        Log.d("DB", "Query = " + selectQuery);
        Log.d("DB", "Args = " + selectionArgs.toString());
        // ---------------------------------------

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(EXPENSE_COL_ID));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DESCRIPTION));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(EXPENSE_COL_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE));


                Long recurringId = null;


                String RECURRING_ID_COL_NAME = "recurring_id";

                int recurringIdIndex = cursor.getColumnIndex(RECURRING_ID_COL_NAME);

                // Kiểm tra cột có tồn tại (index != -1) và không phải NULL không
                if (recurringIdIndex != -1 && !cursor.isNull(recurringIdIndex)) {
                    recurringId = cursor.getLong(recurringIdIndex);
                }


                // --- THÊM LOG ĐẦY ĐỦ HƠN ĐỂ KIỂM TRA ---
                Log.d("DB", "Expense loaded: id=" + id + ", amount=" + amount +
                        ", date=" + date + ", category=" + category + ", recurringId=" + recurringId);
                // ---------------------------------------

                // SỬA LỖI: SỬ DỤNG CONSTRUCTOR 7 THAM SỐ
                // Expense constructor: (id, userId, description, amount, category, date, recurringId)
                Expense expense = new Expense(id, userId, description, amount, category, date, recurringId); // <--- ĐÃ SỬA
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return expenseList;
    }
    public List<Integer> getExpenseYears(long userId) {
        List<Integer> years = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // SQL function SUBSTR extracts the first 4 characters (the year) from the date string.
        String selectQuery = "SELECT DISTINCT SUBSTR(" + EXPENSE_COL_DATE + ", 1, 4) AS ExpenseYear " +
                "FROM " + TABLE_EXPENSES +
                " WHERE " + EXPENSE_COL_USER_ID + " = ? " +
                " ORDER BY ExpenseYear DESC";

        String[] selectionArgs = new String[]{String.valueOf(userId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                try {
                    String yearStr = cursor.getString(cursor.getColumnIndexOrThrow("ExpenseYear"));
                    years.add(Integer.parseInt(yearStr));
                } catch (NumberFormatException e) {
                    // Log error if date format is unexpected
                    Log.e("DatabaseHelper", "Error parsing year from database: " + e.getMessage());
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return years;
    }
    public List<CategoryReport> generateCategoryReport(long userId, String startDate, String endDate) {
        List<CategoryReport> reportList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // SQL Query: SUM for total amount, COUNT for number of transactions, grouped by category
        String selectQuery = "SELECT " + EXPENSE_COL_CATEGORY + ", " +
                "SUM(" + EXPENSE_COL_AMOUNT + ") AS TotalAmount, " +
                "COUNT(" + COLUMN_ID + ") AS ExpenseCount " +
                "FROM " + TABLE_EXPENSES +
                " WHERE " + EXPENSE_COL_USER_ID + " = ? " +
                " AND " + EXPENSE_COL_DATE + " >= ? " +
                " AND " + EXPENSE_COL_DATE + " <= ? " +
                " GROUP BY " + EXPENSE_COL_CATEGORY +
                " ORDER BY TotalAmount DESC";

        String[] selectionArgs = new String[]{
                String.valueOf(userId),
                startDate,
                endDate
        };

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                String categoryName = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                // Note: Getting columns by alias defined in the query
                double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("TotalAmount"));
                int expenseCount = cursor.getInt(cursor.getColumnIndexOrThrow("ExpenseCount"));

                CategoryReport report = new CategoryReport(categoryName, totalAmount, expenseCount);
                reportList.add(report);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return reportList;
    }
    public List<CategoryReport> getCategoryReport(long userId, String periodKey, String periodType) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<CategoryReport> reportList = new ArrayList<>();

        // Giữ nguyên logic truy vấn SQL của bạn, chỉ cần đảm bảo nó khớp với 3 tham số mới
        String selectQuery = "SELECT " + EXPENSE_COL_CATEGORY + ", "
                + "SUM(" + EXPENSE_COL_AMOUNT + ") AS TotalAmount, "
                + "COUNT(" + EXPENSE_COL_ID + ") AS ExpenseCount"
                + " FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = " + userId
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + periodKey + "%'"
                + " GROUP BY " + EXPENSE_COL_CATEGORY
                + " ORDER BY TotalAmount DESC";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                String categoryName = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("TotalAmount"));
                int expenseCount = cursor.getInt(cursor.getColumnIndexOrThrow("ExpenseCount"));

                CategoryReport report = new CategoryReport(categoryName, totalAmount, expenseCount);
                reportList.add(report);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return reportList;
    }
    public double getBudgetForCategory(long userId, String categoryName, String periodKey) {
        // Chỉ lấy budget cho báo cáo theo tháng (YYYY-MM), nếu là báo cáo năm thì trả về 0
        if (periodKey.length() == 7 && periodKey.contains("-")) { // Kiểm tra định dạng YYYY-MM
            return getBudgetAmount(userId, categoryName, periodKey);
        }
        return 0.0;
    }
    public double getTotalSpendingForMonth(long userId, String monthKey) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalSpending = 0.0;

        // EXPENSE_COL_DATE is assumed to store date in YYYY-MM-DD format
        String selectQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = " + userId
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + monthKey + "%'";

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            totalSpending = cursor.getDouble(0);
        }

        cursor.close();

        return totalSpending;
    }
    public double getTotalSpendingForCategoryInMonth(long userId, String categoryName, String monthKey) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalSpending = 0.0;

        // Truy vấn: SUM(amount) FROM expenses WHERE user_id = ? AND category = ? AND date LIKE 'YYYY-MM%'
        String selectQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " AND " + EXPENSE_COL_CATEGORY + " = ?"
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + monthKey + "%'";

        String[] selectionArgs = new String[]{String.valueOf(userId), categoryName};
        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            totalSpending = cursor.getDouble(0);
        }
        cursor.close();
        return totalSpending;
    }
    public Map<String, Double> getDailySpendingForMonth(long userId, String monthKey) {
        SQLiteDatabase db = this.getReadableDatabase();
        Map<String, Double> dailySpending = new HashMap<>();

        // Truy vấn: GROUP BY EXPENSE_COL_DATE để lấy tổng theo ngày
        String selectQuery = "SELECT " + EXPENSE_COL_DATE + ", SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + monthKey + "%'" // Lọc theo YYYY-MM
                + " GROUP BY " + EXPENSE_COL_DATE
                + " ORDER BY " + EXPENSE_COL_DATE + " ASC";

        String[] selectionArgs = new String[]{String.valueOf(userId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            int dateIndex = cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE);

            // Cột SUM() luôn là index 1 nếu chỉ có 2 cột được SELECT
            do {
                String date = cursor.getString(dateIndex);
                double total = cursor.getDouble(1);
                dailySpending.put(date, total);
            } while (cursor.moveToNext());
        }

        cursor.close();

        return dailySpending;
    }
    public double getTotalSpendingForYear(long userId, String yearKey) {
        SQLiteDatabase db = this.getReadableDatabase();
        double totalSpending = 0;

        // Truy vấn: SUM(EXPENSE_COL_AMOUNT) cho năm YYYY
        String selectQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + yearKey + "%'"; // Lọc theo YYYY

        String[] selectionArgs = new String[]{String.valueOf(userId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            totalSpending = cursor.getDouble(0);
        }
        cursor.close();
        return totalSpending;
    }
    public double getTotalSpendingForLastYear(long userId, String currentYearKey) {
        int currentYear;
        try {
            currentYear = Integer.parseInt(currentYearKey);
        } catch (NumberFormatException e) {
            Log.e("DatabaseHelper", "Invalid yearKey format: " + currentYearKey);
            return 0;
        }
        int lastYear = currentYear - 1;
        String lastYearKey = String.valueOf(lastYear);

        return getTotalSpendingForYear(userId, lastYearKey);
    }
    public Map<String, Double> getMonthlySpendingForYear(long userId, String yearKey) {
        Map<String, Double> monthlySpending = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Khởi tạo tất cả 12 tháng với chi tiêu bằng 0
        for (int i = 1; i <= 12; i++) {
            monthlySpending.put(String.format(Locale.getDefault(), "%02d", i), 0.0);
        }

        // Truy vấn: SUM(amount) GROUP BY strftime('%m', date)
        String selectQuery = "SELECT SUBSTR(" + EXPENSE_COL_DATE + ", 6, 2) AS month, SUM(" + EXPENSE_COL_AMOUNT + ") "
                + "FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " AND " + EXPENSE_COL_DATE + " LIKE '" + yearKey + "%'"
                + " GROUP BY month";

        String[] selectionArgs = new String[]{String.valueOf(userId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                String month = cursor.getString(0); // Cột 'month'
                double total = cursor.getDouble(1); // Cột SUM(amount)
                monthlySpending.put(month, total);
            } while (cursor.moveToNext());
        }

        cursor.close();
        // Không đóng db ở đây nếu bạn muốn sử dụng nó lại ngay sau đó,
        // nhưng nếu đây là phương thức cuối cùng, bạn có thể đóng:
        // db.close();
        return monthlySpending;
    }
    public Map<String, Double> getYearlySpending(long userId) {
        Map<String, Double> yearlySpending = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Truy vấn: SUM(amount) GROUP BY strftime('%Y', date)
        String selectQuery = "SELECT strftime('%Y', " + EXPENSE_COL_DATE + ") AS year, SUM(" + EXPENSE_COL_AMOUNT + ") "
                + "FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?"
                + " GROUP BY year "
                + " ORDER BY year DESC";

        String[] selectionArgs = new String[]{String.valueOf(userId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                String year = cursor.getString(0); // Cột 'year'
                double total = cursor.getDouble(1); // Cột SUM(amount)
                yearlySpending.put(year, total);
                Log.d("DBHelper", "Yearly Data - Year: " + year + ", Total: " + total);
            } while (cursor.moveToNext());
        }

        cursor.close();
        // db.close();
        return yearlySpending;
    }
    public long addNotification(Notification notification) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(NOTIFICATION_COL_USER_ID, notification.getUserId());
        values.put(NOTIFICATION_COL_TYPE, notification.getType());
        values.put(NOTIFICATION_COL_SHORT_TITLE, notification.getShortTitle());
        values.put(NOTIFICATION_COL_DESCRIPTION, notification.getDescription());
        values.put(NOTIFICATION_COL_TIMESTAMP, notification.getTimestamp());

        long id = db.insert(TABLE_NOTIFICATIONS, null, values);

        return id;
    }
    public List<Notification> getNotificationsByUserId(long userId, String notificationType) {
        List<Notification> notificationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_NOTIFICATIONS
                + " WHERE " + NOTIFICATION_COL_USER_ID + " = ?";

        List<String> selectionArgs = new ArrayList<>();
        selectionArgs.add(String.valueOf(userId));

        if (notificationType != null && !notificationType.isEmpty()) {
            selectQuery += " AND " + NOTIFICATION_COL_TYPE + " = ?";
            selectionArgs.add(notificationType);
        }

        selectQuery += " ORDER BY " + NOTIFICATION_COL_TIMESTAMP + " DESC";

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(NOTIFICATION_COL_ID));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(NOTIFICATION_COL_TYPE));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(NOTIFICATION_COL_SHORT_TITLE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(NOTIFICATION_COL_DESCRIPTION));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(NOTIFICATION_COL_TIMESTAMP));

                Notification notification = new Notification(id, userId, type, title, desc, time);
                notificationList.add(notification);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return notificationList;
    }
    public List<Notification> getAllNotifications(long userId) {
        return getNotificationsByUserId(userId, null);
    }
    public int deleteAllNotifications(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // The DELETE statement: DELETE FROM notifications WHERE user_id = ?
        int rowsAffected = db.delete(TABLE_NOTIFICATIONS,
                NOTIFICATION_COL_USER_ID + " = ?", // WHERE clause
                new String[]{String.valueOf(userId)}); // WHERE arguments

        return rowsAffected;
    }
    /**
     * Kiểm tra và tạo thông báo ngân sách (50%, 80%, Over)
     */
    // Modified checkAndCreateBudgetNotifications() descriptions to use formatCurrency(...)
    public void checkAndCreateBudgetNotifications(long userId, String categoryName, String monthKey) {
        double budgetAmount = getBudgetAmount(userId, categoryName, monthKey);
        if (budgetAmount <= 0) return;

        double totalSpending = getTotalSpendingForCategory(userId, categoryName, monthKey);
        double percentage = (totalSpending / budgetAmount) * 100;
        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

        String title = null;
        String description = null;
        int checkPoint = 0;

        if (percentage > 100) {
            title = "Budget Overrun Alert!";
            description = String.format(Locale.US,
                    "You have **exceeded** your budget for '%s' in %s. Spent: %s / Budget: %s",
                    categoryName, monthKey, formatCurrency(totalSpending), formatCurrency(budgetAmount));
            checkPoint = 101;
        } else if (percentage == 100) {
            title = "Budget Fully Used!";
            description = String.format(Locale.US,
                    "You have **fully used** 100%% of your budget for '%s' in %s. Spent: %s / Budget: %s",
                    categoryName, monthKey, formatCurrency(totalSpending), formatCurrency(budgetAmount));
            checkPoint = 100;
        } else if (percentage >= 80) {
            title = "Budget High Warning!";
            description = String.format(Locale.US,
                    "You have used 80%% of your budget for '%s' in %s. Spent: %s / Budget: %s",
                    categoryName, monthKey, formatCurrency(totalSpending), formatCurrency(budgetAmount));
            checkPoint = 80;
        } else if (percentage >= 50) {
            title = "Budget Usage Update";
            description = String.format(Locale.US,
                    "You have used 50%% of your budget for '%s' in %s. Spent: %s / Budget: %s",
                    categoryName, monthKey, formatCurrency(totalSpending), formatCurrency(budgetAmount));
            checkPoint = 50;
        }

        if (title != null && !isBudgetNotificationCreated(userId, categoryName, monthKey, checkPoint)) {
            Notification notification = new Notification(userId, Notification.TYPE_BUDGET, title, description, currentTime);
            addNotification(notification);
        }
    }

    /**
     * Phương thức hỗ trợ: Kiểm tra xem thông báo ngân sách cho mốc đã cho đã được tạo chưa.
     */
    private boolean isBudgetNotificationCreated(long userId, String categoryName, String monthKey, int checkPoint) {
        SQLiteDatabase db = this.getReadableDatabase();
        String checkpointStr = String.valueOf(checkPoint) + "%"; // Ví dụ: "50%"

        // Tận dụng NOTIFICATION_COL_DESCRIPTION để lọc thông báo
        String query = "SELECT 1 FROM " + TABLE_NOTIFICATIONS
                + " WHERE " + NOTIFICATION_COL_USER_ID + " = ?"
                + " AND " + NOTIFICATION_COL_TYPE + " = ?"
                + " AND " + NOTIFICATION_COL_DESCRIPTION + " LIKE ?"
                + " AND " + NOTIFICATION_COL_TIMESTAMP + " LIKE ?"; // Lọc theo tháng hiện tại

        Cursor cursor = db.rawQuery(query, new String[]{
                String.valueOf(userId),
                Notification.TYPE_BUDGET,
                "%" + checkpointStr + "%" + categoryName + "%", // Kiểm tra có % và tên category trong mô tả không
                monthKey + "%" // Lọc theo tháng (YYYY-MM%)
        });

        boolean exists = cursor.getCount() > 0;
        cursor.close();

        return exists;
    }
    public String getUserFullName(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String fullName = "User"; // Giá trị mặc định
        Cursor cursor = null;

        String selectQuery = "SELECT " + USER_COL_USERNAME + ", "
                + USER_COL_FIRST_NAME + ", "
                + USER_COL_LAST_NAME
                + " FROM " + TABLE_USERS + " WHERE " + COLUMN_ID + " = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                int firstNameIndex = cursor.getColumnIndex(USER_COL_FIRST_NAME);
                int lastNameIndex = cursor.getColumnIndex(USER_COL_LAST_NAME);
                int usernameIndex = cursor.getColumnIndex(USER_COL_USERNAME);

                String firstName = (firstNameIndex != -1) ? cursor.getString(firstNameIndex) : null;
                String lastName = (lastNameIndex != -1) ? cursor.getString(lastNameIndex) : null;
                String username = (usernameIndex != -1) ? cursor.getString(usernameIndex) : null;

                if (firstName != null && !firstName.isEmpty() && lastName != null && !lastName.isEmpty()) {
                    fullName = firstName + " " + lastName;
                } else if (firstName != null && !firstName.isEmpty()) {
                    fullName = firstName;
                } else if (username != null && !username.isEmpty()) {
                    // Fallback to username if names are empty/null
                    fullName = username;
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting user full name: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return fullName;
    }
    public String getUserHashedPassword(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        String hashedPassword = null;

        // Sử dụng hằng số đã định nghĩa
        String selectQuery = "SELECT " + USER_COL_PASSWORD + " FROM " + TABLE_USERS + " WHERE " + COLUMN_ID + " = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                int passwordIndex = cursor.getColumnIndex(USER_COL_PASSWORD);
                if (passwordIndex != -1) {
                    hashedPassword = cursor.getString(passwordIndex);
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting user password: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return hashedPassword;
    }
    public Map<String, String> getUserDataForLogin(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        Map<String, String> userData = null;

        // Đảm bảo các hằng số này chính xác
        final String USER_COL_PASSWORD = "password"; // Tên cột mật khẩu đã băm

        String selectQuery = "SELECT " + COLUMN_ID + ", " + USER_COL_PASSWORD +
                " FROM " + TABLE_USERS + " WHERE " + USER_COL_USERNAME + " = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{email});

            if (cursor.moveToFirst()) {
                userData = new HashMap<>();

                // Lấy ID
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                if (idIndex != -1) {
                    userData.put("id", String.valueOf(cursor.getLong(idIndex)));
                }

                // Lấy Mật khẩu đã băm
                int passwordIndex = cursor.getColumnIndex(USER_COL_PASSWORD);
                if (passwordIndex != -1) {
                    userData.put("password_hash", cursor.getString(passwordIndex));
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting user data for login: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return userData;
    }
    private String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()); //
    }
    public Map<String, Double> getMonthlyBudgetAndUsedAmount(long userId, String monthYear) {
        SQLiteDatabase db = this.getReadableDatabase();
        Map<String, Double> results = new HashMap<>();
        double totalBudget = 0.0;
        double totalUsed = 0.0;

        // 1. Get Total Budget for the month
        String budgetQuery = "SELECT SUM(" + BUDGET_COL_AMOUNT + ") FROM " + TABLE_BUDGETS +
                " WHERE " + BUDGET_COL_USER_ID + " = ? AND " + BUDGET_COL_MONTH + " = ?";

        // Assuming BUDGET_COL_USER_ID is defined elsewhere, like CATEGORY_COL_USER_ID is in the snippet.
        final String USER_ID_COL = "user_id"; // Use the actual user ID column name if different

        Cursor budgetCursor = db.rawQuery(budgetQuery, new String[]{String.valueOf(userId), monthYear});
        if (budgetCursor.moveToFirst() && !budgetCursor.isNull(0)) {
            totalBudget = budgetCursor.getDouble(0);
        }
        budgetCursor.close();

        // 2. Get Total Used (Expenses) for the month
        // Use STRFTIME to compare YYYY-MM from the expense date
        String expenseQuery = "SELECT SUM(" + EXPENSE_COL_AMOUNT + ") FROM " + TABLE_EXPENSES +
                " WHERE " + USER_ID_COL + " = ? AND STRFTIME('%Y-%m', " + EXPENSE_COL_DATE + ") = ?";

        Cursor expenseCursor = db.rawQuery(expenseQuery, new String[]{String.valueOf(userId), monthYear});
        if (expenseCursor.moveToFirst() && !expenseCursor.isNull(0)) {
            totalUsed = expenseCursor.getDouble(0);
        }
        expenseCursor.close();

        results.put("totalBudget", totalBudget);
        results.put("totalUsed", totalUsed);

        return results;
    }
    public int getMonthlyTransactionCount(long userId, String monthYear) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;

        // Assuming 'user_id' is the column name in TABLE_EXPENSES and EXPENSE_COL_DATE is the date column
        final String USER_ID_COL = "user_id";

        // Use STRFTIME to compare YYYY-MM from the expense date
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_EXPENSES +
                " WHERE " + USER_ID_COL + " = ? AND STRFTIME('%Y-%m', " + EXPENSE_COL_DATE + ") = ?";

        Cursor cursor = db.rawQuery(countQuery, new String[]{String.valueOf(userId), monthYear});

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    public List<CategoryBudgetStatus> getMonthlyCategoryBudgetStatus(long userId, String monthYear) {
        List<CategoryBudgetStatus> statusList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                // ĐÃ SỬA LỖI: Thay C._id bằng C.CategoryId
                "  COALESCE(MAX(C.CategoryId), 0) AS CategoryId, " + // Lấy ID nếu có
                "  AllCats.CatName, " +
                "  COALESCE(T.TotalSpent, 0) AS TotalSpent, " +
                "  COALESCE(B.BudgetAmount, 0) AS BudgetAmount " +
                "FROM (" +
                // Subquery 1: Lấy tất cả Category Name từ Expenses trong tháng
                "   SELECT " + EXPENSE_COL_CATEGORY + " AS CatName FROM " + TABLE_EXPENSES +
                "   WHERE " + EXPENSE_COL_USER_ID + " = ? AND " + EXPENSE_COL_DATE + " LIKE ? " +
                "   UNION " +
                // Subquery 2: Lấy tất cả Category Name từ Budgets trong tháng
                "   SELECT " + BUDGET_COL_CATEGORY + " AS CatName FROM " + TABLE_BUDGETS +
                "   WHERE " + BUDGET_COL_USER_ID + " = ? AND " + BUDGET_COL_MONTH + " = ? " +
                ") AS AllCats " +
                // LEFT JOIN Expenses (T)
                "LEFT JOIN (" +
                "   SELECT " + EXPENSE_COL_CATEGORY + " AS CatName, SUM(" + EXPENSE_COL_AMOUNT + ") AS TotalSpent " +
                "   FROM " + TABLE_EXPENSES +
                "   WHERE " + EXPENSE_COL_USER_ID + " = ? AND " + EXPENSE_COL_DATE + " LIKE ? " +
                "   GROUP BY " + EXPENSE_COL_CATEGORY +
                ") T ON AllCats.CatName = T.CatName " +
                // LEFT JOIN Budgets (B)
                "LEFT JOIN (" +
                "   SELECT " + BUDGET_COL_CATEGORY + " AS CatName, SUM(" + BUDGET_COL_AMOUNT + ") AS BudgetAmount " +
                "   FROM " + TABLE_BUDGETS +
                "   WHERE " + BUDGET_COL_USER_ID + " = ? AND " + BUDGET_COL_MONTH + " = ? " +
                "   GROUP BY " + BUDGET_COL_CATEGORY +
                ") B ON AllCats.CatName = B.CatName " +
                // LEFT JOIN Categories (C) - Để lấy Category ID nếu nó đã được tạo
                "LEFT JOIN (" +
                "   SELECT " + CATEGORY_COL_ID + " AS CategoryId, " + CATEGORY_COL_NAME + " AS CatName " +
                "   FROM " + TABLE_CATEGORIES +
                "   WHERE " + CATEGORY_COL_USER_ID + " = ? AND " + CATEGORY_COL_MONTH + " = ? " +
                // Cột CATEGORY_COL_ID (_id) đã được đổi tên thành CategoryId trong subquery C
                ") C ON AllCats.CatName = C.CatName " +
                "GROUP BY AllCats.CatName " +
                "ORDER BY TotalSpent DESC";

        String monthYearWithPercent = monthYear + "%";
        String userIdStr = String.valueOf(userId);

        // 10 tham số
        String[] selectionArgs = new String[]{
                userIdStr, monthYearWithPercent, // AllCats Expense
                userIdStr, monthYear,            // AllCats Budget
                userIdStr, monthYearWithPercent, // T (TotalSpent)
                userIdStr, monthYear,            // B (BudgetAmount)
                userIdStr, monthYear             // C (CategoryId)
        };

        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                long categoryId = 0;
                int categoryIdIndex = cursor.getColumnIndex("CategoryId");
                // COALESCE(MAX(C.CategoryId), 0) đảm bảo giá trị không NULL
                if (categoryIdIndex != -1) {
                    categoryId = cursor.getLong(categoryIdIndex);
                }

                // ... (Phần còn lại giữ nguyên)

                String categoryName = cursor.getString(cursor.getColumnIndexOrThrow("CatName"));
                double totalSpent = cursor.getDouble(cursor.getColumnIndexOrThrow("TotalSpent"));
                double budgetAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("BudgetAmount"));

                statusList.add(new CategoryBudgetStatus(categoryId, categoryName, totalSpent, budgetAmount));
            } while (cursor.moveToNext());
        }
        cursor.close();

        Log.d("DASHBOARD_CHECK", "Category list size: " + statusList.size());
        return statusList;
    }
    // NEW: Method to create default admin
    private void createDefaultAdmin(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        String hashedPassword = PasswordHasher.hashPassword(DEFAULT_ADMIN_PASSWORD);

        values.put(USER_COL_USERNAME, DEFAULT_ADMIN_USERNAME);
        values.put(USER_COL_PASSWORD, hashedPassword);
        values.put(USER_COL_FIRST_NAME, "System");
        values.put(USER_COL_LAST_NAME, "Administrator");
        values.put(USER_COL_ROLE, ROLE_ADMIN);

        try {
            long result = db.insert(TABLE_USERS, null, values);
            if (result != -1) {
                Log.d("DatabaseHelper", "Default admin account created successfully");
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error creating default admin: " + e.getMessage());
        }
    }
    // NEW: Check if user is admin
    public boolean isUserAdmin(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean isAdmin = false;

        // ✅ THÊM ĐIỀU KIỆN: AND is_deleted = 0
        String selectQuery = "SELECT " + USER_COL_ROLE + " FROM " + TABLE_USERS
                + " WHERE " + COLUMN_ID + " = ? AND " + USER_COL_IS_DELETED + " = 0";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                int roleIndex = cursor.getColumnIndex(USER_COL_ROLE);
                if (roleIndex != -1) {
                    String role = cursor.getString(roleIndex);
                    isAdmin = ROLE_ADMIN.equals(role);
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error checking admin status: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return isAdmin;
    }
    // NEW: Get all users (for admin management)
    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // ✅ THÊM ĐIỀU KIỆN: WHERE is_deleted = 0 để chỉ lấy user chưa bị xóa
        String selectQuery = "SELECT * FROM " + TABLE_USERS +
                " WHERE " + USER_COL_IS_DELETED + " = 0" +
                " ORDER BY " + COLUMN_ID + " ASC";
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_USERNAME)));
                user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_FIRST_NAME)));
                user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_LAST_NAME)));

                int roleIndex = cursor.getColumnIndex(USER_COL_ROLE);
                if (roleIndex != -1) {
                    user.setRole(cursor.getString(roleIndex));
                }

                userList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return userList;
    }
    // NEW: Update user role (admin only)
    public boolean updateUserRole(long userId, String newRole) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USER_COL_ROLE, newRole);

        int rowsAffected = db.update(TABLE_USERS, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)});

        return rowsAffected > 0;
    }
    // NEW: Delete user account (admin only) - CASCADE delete all related data
    public boolean deleteUserAccount(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if user is the last admin
        if (isUserAdmin(userId)) {
            int adminCount = getAdminCount();
            if (adminCount <= 1) {
                Log.e("DatabaseHelper", "Cannot delete the last admin account");
                return false;
            }
        }

        try {
            // ✅ SOFT DELETE: Chỉ cập nhật cột is_deleted và deleted_at
            ContentValues values = new ContentValues();
            values.put(USER_COL_IS_DELETED, 1);  // Đánh dấu là đã xóa
            values.put(USER_COL_DELETED_AT, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));

            int rowsAffected = db.update(TABLE_USERS, values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(userId)});

            if (rowsAffected > 0) {
                Log.d("DatabaseHelper", "User " + userId + " soft deleted successfully");
                return true;
            }
            return false;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error soft deleting user account: " + e.getMessage());
            return false;
        }
    }


    // NEW: Get admin count
    private int getAdminCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        // ✅ THÊM ĐIỀU KIỆN: AND is_deleted = 0
        String query = "SELECT COUNT(*) FROM " + TABLE_USERS
                + " WHERE " + USER_COL_ROLE + " = ? AND " + USER_COL_IS_DELETED + " = 0";
        Cursor cursor = db.rawQuery(query, new String[]{ROLE_ADMIN});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        return count;
    }

    // NEW: Get user statistics (for admin dashboard)
    public Map<String, Integer> getUserStatistics(long userId) {
        Map<String, Integer> stats = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Count expenses
        String expenseQuery = "SELECT COUNT(*) FROM " + TABLE_EXPENSES
                + " WHERE " + EXPENSE_COL_USER_ID + " = ?";
        Cursor expenseCursor = db.rawQuery(expenseQuery, new String[]{String.valueOf(userId)});
        if (expenseCursor.moveToFirst()) {
            stats.put("expenseCount", expenseCursor.getInt(0));
        }
        expenseCursor.close();

        // Count budgets
        String budgetQuery = "SELECT COUNT(*) FROM " + TABLE_BUDGETS
                + " WHERE " + BUDGET_COL_USER_ID + " = ?";
        Cursor budgetCursor = db.rawQuery(budgetQuery, new String[]{String.valueOf(userId)});
        if (budgetCursor.moveToFirst()) {
            stats.put("budgetCount", budgetCursor.getInt(0));
        }
        budgetCursor.close();

        // Count recurring expenses
        String recurringQuery = "SELECT COUNT(*) FROM " + TABLE_RECURRING_EXPENSES
                + " WHERE " + RECURRING_COL_USER_ID + " = ?";
        Cursor recurringCursor = db.rawQuery(recurringQuery, new String[]{String.valueOf(userId)});
        if (recurringCursor.moveToFirst()) {
            stats.put("recurringCount", recurringCursor.getInt(0));
        }
        recurringCursor.close();

        return stats;
    }
    private String formatCurrency(double amount) {
        try {
            // Use your project FormatUtil; adjust import if needed
            return FormatUtils.formatVnd(amount);
        } catch (Exception e) {
            // Fallback to a safe formatting
            return String.format(Locale.US, "%.2f", amount);
        }
    }
    public List<Expense> getRecentExpenses(long userId, int limit) {
        List<Expense> expenseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Thêm mệnh đề LIMIT vào cuối câu truy vấn
        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES +
                " WHERE " + EXPENSE_COL_USER_ID + " = " + userId +
                " ORDER BY " + EXPENSE_COL_DATE + " DESC" +
                " LIMIT " + limit; // <--- THÊM DÒNG NÀY

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DESCRIPTION));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(EXPENSE_COL_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(EXPENSE_COL_DATE));

                // Đọc EXPENSE_COL_RECURRING_ID
                Long recurringId = null;
                int recurringIdIndex = cursor.getColumnIndex(EXPENSE_COL_RECURRING_ID);
                if (recurringIdIndex != -1 && !cursor.isNull(recurringIdIndex)) {
                    recurringId = cursor.getLong(recurringIdIndex);
                }

                Expense expense = new Expense(id, userId, description, amount, category, date, recurringId);
                expenseList.add(expense);
            } while (cursor.moveToNext());
        }

        cursor.close();

        return expenseList;
    }
    // Sửa lại phương thức getMonthlyRecurringExpenseTotal với logging
    // Đặt hàm helper này trong class DatabaseHelper
    // Đặt hàm helper này trong class DatabaseHelper
// Hàm này giúp di chuyển ngày lặp lại dựa trên loại chu kỳ và khoảng thời gian (ở đây là 1)
    private void addRecurrenceInterval(Calendar calendar, String type, int interval) {
        if (type == null) return;
        switch (type.toUpperCase(Locale.US)) {
            case "DAILY":
                calendar.add(Calendar.DAY_OF_MONTH, interval); // interval = 1
                break;
            case "WEEKLY":
                calendar.add(Calendar.WEEK_OF_YEAR, interval); // interval = 1
                break;
            case "MONTHLY":
                calendar.add(Calendar.MONTH, interval); // interval = 1
                break;
            case "YEARLY":
                calendar.add(Calendar.YEAR, interval); // interval = 1
                break;
        }
    }

    /**
     * Calculates the total projected recurring expense amount for the current calendar month.
     * This is done by simulating the recurrence pattern for each active expense
     * and summing the amounts for all occurrences that fall within the current month.
     * @param userId The ID of the user.
     * @return The total projected recurring expense amount for the current month.
     */
    public double getMonthlyRecurringExpenseTotal(long userId) {
        double monthlyTotal = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        // SỬA LỖI: Chỉ sử dụng RECURRING_COL_CYCLE
        String selectQuery = "SELECT " + RECURRING_COL_AMOUNT + ", " + RECURRING_COL_END_DATE +
                ", " + RECURRING_COL_START_DATE + ", " + RECURRING_COL_CYCLE +
                " FROM " + TABLE_RECURRING_EXPENSES +
                " WHERE " + RECURRING_COL_USER_ID + " = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            // Thiết lập ngày bắt đầu và ngày kết thúc của THÁNG HIỆN TẠI
            Calendar currentMonthStartCal = Calendar.getInstance();
            currentMonthStartCal.set(Calendar.DAY_OF_MONTH, 1);
            currentMonthStartCal.set(Calendar.HOUR_OF_DAY, 0);
            currentMonthStartCal.set(Calendar.MINUTE, 0);
            currentMonthStartCal.set(Calendar.SECOND, 0);
            currentMonthStartCal.set(Calendar.MILLISECOND, 0);
            Date currentMonthStart = currentMonthStartCal.getTime();

            Calendar currentMonthEndCal = (Calendar) currentMonthStartCal.clone();
            currentMonthEndCal.add(Calendar.MONTH, 1);
            currentMonthEndCal.add(Calendar.MILLISECOND, -1); // Kết thúc vào 23:59:59.999 của ngày cuối tháng
            Date currentMonthEnd = currentMonthEndCal.getTime();

            if (cursor.moveToFirst()) {
                do {
                    double amount = cursor.getDouble(0);
                    String endDateStr = cursor.getString(1);
                    String startDateStr = cursor.getString(2);
                    String recurrenceType = cursor.getString(3); // Cột RECURRING_COL_CYCLE

                    int interval = 1; // KHÔNG CÓ CỘT INTERVAL, MẶC ĐỊNH LÀ 1

                    Date startDate = null;
                    Date endDate = null;

                    try {
                        if (startDateStr != null) startDate = dateFormat.parse(startDateStr);
                        if (endDateStr != null && !endDateStr.isEmpty()) endDate = dateFormat.parse(endDateStr);
                    } catch (ParseException e) {
                        Log.e("DBHelper", "Error parsing date: " + e.getMessage());
                        continue;
                    }

                    // --- 1. Kiểm tra điều kiện Hoạt động (trong tháng này) ---

                    // Nếu khoản chi chưa bắt đầu trong tháng này
                    if (startDate == null || startDate.after(currentMonthEnd)) {
                        continue;
                    }
                    // Nếu khoản chi đã kết thúc trước tháng này
                    if (endDate != null && endDate.before(currentMonthStart)) {
                        continue;
                    }

                    // --- 2. Tìm ngày thanh toán đầu tiên trong THÁNG HIỆN TẠI ---

                    Calendar nextPaymentCal = Calendar.getInstance();
                    nextPaymentCal.setTime(startDate); // Bắt đầu từ ngày bắt đầu

                    // Nếu ngày bắt đầu đã qua, ta cần lặp để tìm lần lặp tiếp theo
                    if (nextPaymentCal.getTime().before(currentMonthStart)) {
                        // Giới hạn lặp an toàn (10 năm)
                        int maxIterations = 365 * 10;
                        while (nextPaymentCal.getTime().before(currentMonthStart) && maxIterations > 0) {
                            addRecurrenceInterval(nextPaymentCal, recurrenceType, interval);
                            maxIterations--;
                        }
                    }

                    // --- 3. Cộng tiền cho các lần thanh toán trong tháng ---
                    int iterationLimit = 365; // Giới hạn lặp an toàn cho các khoản chi hàng ngày trong 1 tháng

                    // Lặp qua các ngày lặp lại cho đến khi vượt quá cuối tháng hiện tại
                    while (nextPaymentCal.getTime().before(currentMonthEnd) ||
                            nextPaymentCal.getTime().equals(currentMonthEnd)) {

                        // Kiểm tra EndDate cuối cùng (nếu có EndDate và đã vượt qua)
                        if (endDate != null && nextPaymentCal.getTime().after(endDate)) {
                            break;
                        }

                        // Đã tìm thấy một lần thanh toán trong tháng này!
                        monthlyTotal += amount;

                        // Chuyển sang ngày thanh toán tiếp theo
                        addRecurrenceInterval(nextPaymentCal, recurrenceType, interval);

                        if (iterationLimit-- <= 0) break; // Thoát nếu vượt giới hạn lặp an toàn
                    }

                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting monthly recurring total: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            // Lưu ý: Không đóng db ở đây nếu bạn muốn sử dụng lại nó trong các hàm khác
        }

        return monthlyTotal;
    }

    // Sửa lại phương thức getNextRecurringPaymentDate với logging chi tiết
    public String getNextRecurringPaymentDate(long userId) {
        String nextPaymentDate = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Date today = new Date(); // Current date and time

        try {
            // Reset today's time components to 00:00:00 for accurate date comparison
            Calendar todayCal = Calendar.getInstance();
            todayCal.setTime(today);
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);
            today = todayCal.getTime();

            Log.d("NextPayment", "=== Calculating Next Payment Date ===");
            Log.d("NextPayment", "User ID: " + userId);
            Log.d("NextPayment", "Today: " + dateFormat.format(today));

            List<RecurringExpense> recurringExpenses = getAllRecurringExpenses(userId);
            Log.d("NextPayment", "Found " + recurringExpenses.size() + " recurring expenses");

            Date earliestDate = null;

            for (RecurringExpense rec : recurringExpenses) {
                Log.d("NextPayment", "--- Processing Recurring ID: " + rec.getId() + " ---");
                Log.d("NextPayment", "Description: " + rec.getDescription());
                Log.d("NextPayment", "Start Date: " + rec.getStartDate());
                Log.d("NextPayment", "End Date: " + rec.getEndDate());
                Log.d("NextPayment", "Last Processed: " + rec.getLastProcessedDate());
                Log.d("NextPayment", "Cycle: " + rec.getRecurrenceCycle());

                Date startDate = dateFormat.parse(rec.getStartDate());
                Date endDate = (rec.getEndDate() != null && !rec.getEndDate().isEmpty())
                        ? dateFormat.parse(rec.getEndDate())
                        : null;

                Calendar calculatedDate = Calendar.getInstance();
                calculatedDate.setTime(startDate); // LUÔN BẮT ĐẦU TỪ START DATE

                // Reset thời gian của calculatedDate để so sánh đúng ngày
                calculatedDate.set(Calendar.HOUR_OF_DAY, 0);
                calculatedDate.set(Calendar.MINUTE, 0);
                calculatedDate.set(Calendar.SECOND, 0);
                calculatedDate.set(Calendar.MILLISECOND, 0);

                Log.d("NextPayment", "Initial calculation date (Start Date): " + dateFormat.format(calculatedDate.getTime()));

                int iterations = 0;
                Date nextPaymentCandidate = null;

                // Vòng lặp này sẽ tăng calculatedDate lên cho đến khi nó lớn hơn ngày hôm nay (today)
                while (calculatedDate.getTime().before(today)) {

                    if (rec.getRecurrenceCycle().equalsIgnoreCase("Monthly")) {
                        calculatedDate.add(Calendar.MONTH, 1);
                    } else if (rec.getRecurrenceCycle().equalsIgnoreCase("Weekly")) {
                        calculatedDate.add(Calendar.WEEK_OF_YEAR, 1);
                    } else if (rec.getRecurrenceCycle().equalsIgnoreCase("Yearly")) {
                        calculatedDate.add(Calendar.YEAR, 1);
                    } else if (rec.getRecurrenceCycle().equalsIgnoreCase("Daily")) {
                        calculatedDate.add(Calendar.DAY_OF_YEAR, 1);
                    } else {
                        Log.e("NextPayment", "Unknown recurrence cycle: " + rec.getRecurrenceCycle());
                        break;
                    }

                    iterations++;

                    if (iterations > 365 * 10) { // Tăng giới hạn lặp cho các khoản chi dài hạn
                        Log.e("NextPayment", "Exceeded max iterations (3650)");
                        calculatedDate = null;
                        break;
                    }
                }

                if (calculatedDate != null) {
                    nextPaymentCandidate = calculatedDate.getTime();

                    // --- KỸ THUẬT SỬA LỖI QUAN TRỌNG NHẤT ---
                    // Nếu Start Date là 23/10, Today là 24/11.
                    // Vòng lặp sẽ tạo ra 23/11.
                    // Vì 23/11 < 24/11 (before(today) là TRUE), vòng lặp chạy lần nữa:
                    // Nó tạo ra 23/12.
                    // 23/12 before 24/11 là FALSE. Vòng lặp dừng.
                    // nextPaymentCandidate = 23/12.

                    Log.d("NextPayment", "Final calculated date: " + dateFormat.format(nextPaymentCandidate));
                    Log.d("NextPayment", "Iterations: " + iterations);

                    // Kiểm tra xem ngày thanh toán tiếp theo (nextPaymentCandidate) có vượt quá End Date không
                    if (endDate != null && nextPaymentCandidate.after(endDate)) {
                        Log.d("NextPayment", "SKIPPED - Next date (" + dateFormat.format(nextPaymentCandidate) +
                                ") exceeds end date (" + rec.getEndDate() + ")");
                        continue;
                    }

                    // So sánh để tìm ngày sớm nhất giữa các khoản chi định kỳ
                    if (earliestDate == null || nextPaymentCandidate.before(earliestDate)) {
                        earliestDate = nextPaymentCandidate;
                        Log.d("NextPayment", "NEW EARLIEST: " + dateFormat.format(earliestDate));
                    }
                } else {
                    Log.d("NextPayment", "SKIPPED - Calculation failed or exceeded iterations.");
                }
            }

            if (earliestDate != null) {
                nextPaymentDate = dateFormat.format(earliestDate);
                Log.d("NextPayment", "=== FINAL RESULT: " + nextPaymentDate + " ===");
            } else {
                Log.d("NextPayment", "=== NO NEXT PAYMENT FOUND ===");
            }

        } catch (Exception e) {
            Log.e("NextPayment", "Error calculating next payment date: " + e.getMessage());
            e.printStackTrace();
        }

        return nextPaymentDate;
    }
    public List<String> getAllUniqueCategoryNamesForUser(long userId) {
        List<String> categoryNames = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get distinct category names from the CATEGORIES table for the user
        String selectQuery = "SELECT DISTINCT " + CATEGORY_COL_NAME + " FROM " + TABLE_CATEGORIES
                + " WHERE " + CATEGORY_COL_USER_ID + " = ?"
                + " ORDER BY " + CATEGORY_COL_NAME + " ASC";

        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                // CATEGORY_COL_NAME là hằng số 'name' đã được định nghĩa
                String name = cursor.getString(cursor.getColumnIndexOrThrow(CATEGORY_COL_NAME));
                categoryNames.add(name);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return categoryNames;
    }
    public int deleteCategoryFully(long categoryId, long userId, String categoryName, String month) {
        SQLiteDatabase db = this.getWritableDatabase();
        int categoryRowsAffected = 0;

        // 1. Xóa Budget liên quan (trong bảng BUDGETS)
        // Ngân sách được xác định bằng USER_ID, CATEGORY_NAME, MONTH
        int budgetRowsAffected = db.delete(TABLE_BUDGETS,
                BUDGET_COL_USER_ID + " = ? AND " + BUDGET_COL_CATEGORY + " = ? AND " + BUDGET_COL_MONTH + " = ?",
                new String[]{String.valueOf(userId), categoryName, month});

        Log.d("DatabaseHelper", "Deleted " + budgetRowsAffected + " budgets for category: " + categoryName);

        // 2. Xóa Category (danh mục) khỏi bảng CATEGORIES
        // Danh mục được xác định bằng CATEGORY_COL_ID (ID)
        categoryRowsAffected = db.delete(TABLE_CATEGORIES,
                CATEGORY_COL_ID + " = ? AND " + CATEGORY_COL_USER_ID + " = ?",
                new String[]{String.valueOf(categoryId), String.valueOf(userId)});

        Log.d("DatabaseHelper", "Deleted " + categoryRowsAffected + " category records for category ID: " + categoryId);

        return categoryRowsAffected;
    }
    public boolean restoreUserAccount(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            ContentValues values = new ContentValues();
            values.put(USER_COL_IS_DELETED, 0);  // Đánh dấu là chưa xóa
            values.putNull(USER_COL_DELETED_AT);  // Xóa thời gian xóa

            int rowsAffected = db.update(TABLE_USERS, values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(userId)});

            if (rowsAffected > 0) {
                Log.d("DatabaseHelper", "User " + userId + " restored successfully");
                return true;
            }
            return false;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error restoring user account: " + e.getMessage());
            return false;
        }
    }
    public List<User> getDeletedUsers() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // ✅ LẤY CHỈ USER CÓ is_deleted = 1
        String selectQuery = "SELECT * FROM " + TABLE_USERS +
                " WHERE " + USER_COL_IS_DELETED + " = 1" +
                " ORDER BY " + USER_COL_DELETED_AT + " DESC";
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_USERNAME)));
                user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_FIRST_NAME)));
                user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow(USER_COL_LAST_NAME)));

                int roleIndex = cursor.getColumnIndex(USER_COL_ROLE);
                if (roleIndex != -1) {
                    user.setRole(cursor.getString(roleIndex));
                }

                userList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return userList;
    }
    public int getUserDeletionStatus(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int status = -1; // -1: Not Found

        // Truy vấn để lấy trạng thái is_deleted
        String selectQuery = "SELECT " + USER_COL_IS_DELETED + " FROM " + TABLE_USERS +
                " WHERE " + USER_COL_USERNAME + " = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{username});

            if (cursor.moveToFirst()) {
                int isDeletedIndex = cursor.getColumnIndex(USER_COL_IS_DELETED);
                if (isDeletedIndex != -1) {
                    // 1 nghĩa là đã bị xóa, 0 nghĩa là đang hoạt động
                    status = cursor.getInt(isDeletedIndex);
                } else {
                    // Trường hợp không tìm thấy cột (không nên xảy ra)
                    status = 0;
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error checking user deletion status: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return status;
    }
}