package models;

public class CategoryDisplayItem {
    public Category category;
    public double budget;
    public double spent;

    public CategoryDisplayItem(Category category, double budget, double spent) {
        this.category = category;
        this.budget = budget;
        this.spent = spent;
    }

    // Thêm getters nếu cần
}