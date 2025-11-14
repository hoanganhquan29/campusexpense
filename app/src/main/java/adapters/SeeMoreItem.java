package adapters;
public class SeeMoreItem implements DisplayItem {
    private final String monthYear;

    public SeeMoreItem(String monthYear) {
        this.monthYear = monthYear;
    }

    public String getMonthYear() {
        return monthYear;
    }

    @Override
    public int getItemType() {
        return TYPE_SEE_MORE;
    }
}