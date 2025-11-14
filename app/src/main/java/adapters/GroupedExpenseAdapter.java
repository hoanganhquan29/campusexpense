package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R; // Ensure this package is correct

import java.util.List;
import java.util.Locale;

public class GroupedExpenseAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Context context;
    private List<DisplayItem> displayItems;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onSeeMoreClick(String monthYear);
        void onExpenseEditClick(ExpenseDisplayItem expenseItem);
        void onExpenseDeleteClick(ExpenseDisplayItem expenseItem);
    }

    public GroupedExpenseAdapter(Context context, List<DisplayItem> displayItems, OnItemClickListener listener) {
        this.context = context;
        this.displayItems = displayItems;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return displayItems.get(position).getItemType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == DisplayItem.TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_month_header, parent, false);
            return new HeaderViewHolder(view);
        } else if (viewType == DisplayItem.TYPE_EXPENSE) {
            // Reusing the existing expense item layout
            View view = inflater.inflate(R.layout.item_expense, parent, false);
            return new ExpenseViewHolder(view);
        } else { // DisplayItem.TYPE_SEE_MORE
            View view = inflater.inflate(R.layout.item_see_more, parent, false);
            return new SeeMoreViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        DisplayItem item = displayItems.get(position);

        if (holder.getItemViewType() == DisplayItem.TYPE_HEADER) {
            MonthHeaderItem header = (MonthHeaderItem) item;
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.tvMonthHeader.setText(header.getMonthYear());
            String formattedAmount = String.format(Locale.US, "$ %.2f", header.getTotalAmount());
            headerHolder.tvMonthlyTotal.setText(formattedAmount);
        } else if (holder.getItemViewType() == DisplayItem.TYPE_EXPENSE) {
            ExpenseDisplayItem expenseItem = (ExpenseDisplayItem) item;
            ExpenseViewHolder expenseHolder = (ExpenseViewHolder) holder;

            // Bind expense data
            expenseHolder.tvDescription.setText(expenseItem.getExpense().getDescription());
            expenseHolder.tvCategory.setText(expenseItem.getExpense().getCategory());
            String formattedAmount = String.format(Locale.US, "$ %.2f", expenseItem.getExpense().getAmount());
            expenseHolder.tvAmount.setText(formattedAmount);
            expenseHolder.tvDate.setText(expenseItem.getExpense().getDate());
            // Implement logic to set ivIcon based on category

            // Set listeners for Edit/Delete
            expenseHolder.ivEdit.setOnClickListener(v -> listener.onExpenseEditClick(expenseItem));
            expenseHolder.ivDelete.setOnClickListener(v -> listener.onExpenseDeleteClick(expenseItem));

        } else { // DisplayItem.TYPE_SEE_MORE
            SeeMoreItem seeMoreItem = (SeeMoreItem) item;
            SeeMoreViewHolder seeMoreHolder = (SeeMoreViewHolder) holder;
            String seeMoreText = "See more expenses for " + seeMoreItem.getMonthYear() + " >";
            seeMoreHolder.tvSeeMoreText.setText(seeMoreText);

            // Set listener for See More click
            seeMoreHolder.itemView.setOnClickListener(v -> listener.onSeeMoreClick(seeMoreItem.getMonthYear()));
        }
    }

    @Override
    public int getItemCount() {
        return displayItems.size();
    }

    public void updateData(List<DisplayItem> newDisplayItems) {
        this.displayItems = newDisplayItems;
        notifyDataSetChanged();
    }

    // 1. ViewHolder for Month Header
    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonthHeader;
        TextView tvMonthlyTotal;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonthHeader = itemView.findViewById(R.id.tvMonthHeader);
            tvMonthlyTotal = itemView.findViewById(R.id.tvMonthlyTotal);
        }
    }

    // 2. ViewHolder for Expense Item
    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvDescription, tvCategory, tvAmount, tvDate;
        ImageView ivEdit;
        ImageView ivDelete;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivExpenseIcon);
            tvDescription = itemView.findViewById(R.id.tvExpenseDescription);
            tvCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvAmount = itemView.findViewById(R.id.tvExpenseAmount);
            tvDate = itemView.findViewById(R.id.tvExpenseDate);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }

    // 3. ViewHolder for See More Button
    static class SeeMoreViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeeMoreText;

        public SeeMoreViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeeMoreText = itemView.findViewById(R.id.tvSeeMoreText);
        }
    }
}