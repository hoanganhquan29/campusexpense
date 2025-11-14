package adapters;

// Interface to define the type of item in the RecyclerView
public interface DisplayItem {
    int TYPE_HEADER = 0;
    int TYPE_EXPENSE = 1;
    int TYPE_SEE_MORE = 2;

    int getItemType();
}