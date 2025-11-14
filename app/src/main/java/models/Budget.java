package models;

public class Budget {
    private long id;
    private long userId;
    private String category;
    private double amount;
    private String month; // Format: YYYY-MM

    // Constructor for creating a new budget
    public Budget(long userId, String category, double amount, String month) {
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.month = month;
    }

    // Getters (and setters if you need editing later)
    public long getId() { return id; }
    public long getUserId() { return userId; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getMonth() { return month; }
}