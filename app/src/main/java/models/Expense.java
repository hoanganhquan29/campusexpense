package models;

import java.util.Date;

public class Expense {
    private long id;
    private long userId; // Foreign key
    private String description;
    private double amount;
    private String category;
    private String date;

    // Constructor
    public Expense(long userId, String description, double amount, String category, String date) {
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // Constructor with ID
    public Expense(long id, long userId, String description, double amount, String category, String date) {
        this.id = id;
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // Getters and Setters
    public long getId() { return id; }
    public long getUserId() { return userId; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDate() { return date; }


    public void setId(long id) { this.id = id; }

}
