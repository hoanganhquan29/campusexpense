package adapters;
public class MonthHeaderItem implements DisplayItem {
    private final String monthYear; // e.g., "October 2025"
    private final double totalAmount;

    public MonthHeaderItem(String monthYear, double totalAmount) {
        this.monthYear = monthYear;
        this.totalAmount = totalAmount;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public int getItemType() {
        return TYPE_HEADER;
    }
}