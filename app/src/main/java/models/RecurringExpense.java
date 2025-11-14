package models;

public class RecurringExpense {
    private long id;
    private long userId;
    private double amount;
    private String categoryName;
    private String description;
    private String startDate; // Ngày bắt đầu (YYYY-MM-DD)
    private String endDate;
    private String recurrenceCycle; // Chu kỳ (Daily, Weekly, Monthly, Yearly)
    private String lastProcessedDate; // Ngày cuối cùng đã tạo chi tiêu (YYYY-MM-DD)

    public RecurringExpense(long userId, double amount, String categoryName, String description,
                            String startDate,String endDate, String recurrenceCycle, String lastProcessedDate) {
        this.userId = userId;
        this.amount = amount;
        this.categoryName = categoryName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.recurrenceCycle = recurrenceCycle;
        this.lastProcessedDate = lastProcessedDate;
    }

    // Constructor khi lấy từ DB
    public RecurringExpense(long id, long userId, double amount, String categoryName,
                            String description, String startDate, String endDate,
                            String recurrenceCycle, String lastProcessedDate) {
        this(userId, amount, categoryName, description, startDate, endDate, recurrenceCycle, lastProcessedDate);
        this.id = id;
    }

    // Getters and Setters (Viết đầy đủ Getters/Setters để dễ dàng truy cập)
    public long getId() { return id; }
    public long getUserId() { return userId; }
    public double getAmount() { return amount; }
    public String getCategoryName() { return categoryName; }
    public String getDescription() { return description; }
    public String getStartDate() { return startDate; }
    public String getRecurrenceCycle() { return recurrenceCycle; }
    public String getLastProcessedDate() { return lastProcessedDate; }

    public void setId(long id) { this.id = id; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setDescription(String description) { this.description = description; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public void setRecurrenceCycle(String recurrenceCycle) { this.recurrenceCycle = recurrenceCycle; }
    public void setLastProcessedDate(String lastProcessedDate) { this.lastProcessedDate = lastProcessedDate; }
    public String getEndDate() { return endDate; } // <-- Getter mới
    public void setEndDate(String endDate) { this.endDate = endDate; }
}