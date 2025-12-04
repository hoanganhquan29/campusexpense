package models;

public class CategoryReport {
    private String categoryName;
    private double totalAmount;
    private int expenseCount;
    private double budget;
    private double lastMonthTotal;
    public CategoryReport(String categoryName, double totalAmount, int expenseCount) {
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getExpenseCount() {
        return expenseCount;
    }
    public void setBudget(double budget) { this.budget = budget; }
    public double getBudget() { return budget; }
    public void setLastMonthTotal(double lastMonthTotal) { this.lastMonthTotal = lastMonthTotal; }
    public double getLastMonthTotal() { return lastMonthTotal; }
}