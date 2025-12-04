package models;

import java.util.Date;

public class Expense {
    private long id;
    private long userId; // Foreign key
    private String description;
    private double amount;
    private String category;
    private String date;
    private Long recurringId;

    // Constructor
    public Expense(long userId, String description, double amount, String category, String date) {
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.recurringId = null;
    }

    // Constructor with ID
    public Expense(long id, long userId, String description, double amount, String category, String date) {
        this.id = id;
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.recurringId = null;
    }
    public Expense(long id, long userId, String description, double amount, String category, String date, Long recurringId) {
        this.id = id;
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.recurringId = recurringId; // <-- KHỞI TẠO VỚI GIÁ TRỊ TỪ DB
    }

    // Getters and Setters
    public long getId() { return id; }
    public long getUserId() { return userId; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public void setId(long id) { this.id = id; }
    public Long getRecurringId() { return recurringId; }

    // Thêm phương thức kiểm tra cho Adapter
    public boolean isRecurringExpense() {
        return recurringId != null && recurringId > 0;
    }

    // Thêm Setter cho recurringId
    public void setRecurringId(Long recurringId) { this.recurringId = recurringId; }

}
