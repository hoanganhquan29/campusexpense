// File: models/Notification.java
package models;

public class Notification {

    public static final String TYPE_BUDGET = "Budget";
    public static final String TYPE_RECURRING = "Recurring";

    private long id;
    private long userId;
    private String type; // TYPE_BUDGET or TYPE_RECURRING
    private String shortTitle;
    private String description;
    private String timestamp; // Stored as TEXT (YYYY-MM-DD HH:MM:SS)

    // Constructor cho việc tạo mới
    public Notification(long userId, String type, String shortTitle, String description, String timestamp) {
        this.userId = userId;
        this.type = type;
        this.shortTitle = shortTitle;
        this.description = description;
        this.timestamp = timestamp;
    }

    // Constructor cho việc lấy từ DB
    public Notification(long id, long userId, String type, String shortTitle, String description, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.shortTitle = shortTitle;
        this.description = description;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public String getType() { return type; }
    public String getShortTitle() { return shortTitle; }
    public String getDescription() { return description; }
    public String getTimestamp() { return timestamp; }

    // ... (Thêm các setter khác nếu cần)
}