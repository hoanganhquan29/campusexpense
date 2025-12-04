package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R;
import models.RecurringExpense;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;

public class RecurringExpenseAdapter extends RecyclerView.Adapter<RecurringExpenseAdapter.RecurringViewHolder> {

    private final Context context;
    private List<RecurringExpense> recurringList;
    private final OnRecurringActionListener listener;
    private final DecimalFormat currencyFormat = new DecimalFormat("#,###");

    public interface OnRecurringActionListener {
        void onEditClick(RecurringExpense expense);
        void onDeleteClick(RecurringExpense expense);
    }

    public RecurringExpenseAdapter(Context context, List<RecurringExpense> recurringList, OnRecurringActionListener listener) {
        this.context = context;
        this.recurringList = recurringList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecurringViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recurring_expense, parent, false);
        return new RecurringViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecurringViewHolder holder, int position) {
        RecurringExpense expense = recurringList.get(position);

        // 1. Amount
        String amountText = String.format(Locale.US, " %s VND", currencyFormat.format(expense.getAmount()));
        holder.tvAmount.setText(amountText);

        // 2. Description
        holder.tvDescription.setText(expense.getDescription());

        // 3. Category & Cycle
        String categoryAndCycle = String.format("%s | %s", expense.getCategoryName(), expense.getRecurrenceCycle());
        holder.tvCategory.setText(categoryAndCycle);

        // 4. Start Date
        // Hiển thị ngày bắt đầu
        String startDateText = "Start: " + expense.getStartDate();
        holder.tvStartDate.setText(startDateText);

        // 5. End Date
        // Kiểm tra EndDate có tồn tại không để hiển thị
        String endDate = expense.getEndDate();
        String endDateText = endDate != null
                ? "End: " + endDate
                : "End: N/A"; // Hoặc một chuỗi khác nếu End Date là tùy chọn
        holder.tvEndDate.setText(endDateText);

        // 6. Buttons
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(expense));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(expense));
    }

    @Override
    public int getItemCount() {
        return recurringList.size();
    }

    public void updateData(List<RecurringExpense> newRecurringList) {
        this.recurringList = newRecurringList;
        notifyDataSetChanged();
    }

    public static class RecurringViewHolder extends RecyclerView.ViewHolder {
        // Đổi tên biến tvLastProcessed thành tvStartDate
        TextView tvAmount, tvDescription, tvCategory, tvStartDate, tvEndDate;
        ImageButton btnEdit, btnDelete;

        public RecurringViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvRecurringAmount);
            tvDescription = itemView.findViewById(R.id.tvRecurringDescription);
            tvCategory = itemView.findViewById(R.id.tvRecurringCategory);
            // Cập nhật ID
            tvStartDate = itemView.findViewById(R.id.tvRecurringStartDate);
            tvEndDate = itemView.findViewById(R.id.tvRecurringEndDate);
            btnEdit = itemView.findViewById(R.id.btnEditRecurring);
            btnDelete = itemView.findViewById(R.id.btnDeleteRecurring);
        }
    }
}