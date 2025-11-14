package models;

public class BudgetSummary {
    private String category;
    private double budgetAmount;
    private double spentAmount;

    public BudgetSummary(String category, double budgetAmount, double spentAmount) {
        this.category = category;
        this.budgetAmount = budgetAmount;
        this.spentAmount = spentAmount;
    }

    // Getters
    public String getCategory() { return category; }
    public double getBudgetAmount() { return budgetAmount; }
    public double getSpentAmount() { return spentAmount; }
}
