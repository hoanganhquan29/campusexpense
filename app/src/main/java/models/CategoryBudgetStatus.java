package models;

public class CategoryBudgetStatus {
    private String categoryName;
    private double totalSpent;
    private double budgetAmount;
    private long categoryId;

    public CategoryBudgetStatus(long categoryId, String categoryName, double totalSpent, double budgetAmount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalSpent = totalSpent;
        this.budgetAmount = budgetAmount;
    }

    // Getters
    public long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public double getBudgetAmount() {
        return budgetAmount;
    }

    /**
     * Calculates the percentage used (spent/budget) * 100.
     * Returns 0 if budget is 0.
     */
    public int getPercentUsed() {
        if (budgetAmount <= 0) {
            return 0;
        }
        return (int) Math.min(100, Math.round((totalSpent / budgetAmount) * 100));
    }
}