package adapters;
import models.Expense;

public class ExpenseDisplayItem implements DisplayItem {
    private final Expense expense;

    public ExpenseDisplayItem(Expense expense) {
        this.expense = expense;
    }

    public Expense getExpense() {
        return expense;
    }

    @Override
    public int getItemType() {
        return TYPE_EXPENSE;
    }
}