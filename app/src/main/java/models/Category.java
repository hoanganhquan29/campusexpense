package models;

public class Category {
    private long id;
    private long userId;
    private String name;
    private String month;
    // Constructor for creating a new category
    public Category(long userId, String name, String month) {
        this.userId = userId;
        this.name = name;
        this.month = month;
    }

    // Constructor for retrieving from DB
    public Category(long id, long userId, String name) {
        this.id = id;
        this.userId = userId;
        this.name = name;
    }
    public Category(long id, long userId, String name, String month) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.month = month;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
}