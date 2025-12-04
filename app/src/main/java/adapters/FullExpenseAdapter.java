package adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import utils.FormatUtils;
import com.example.cem1.R;
import models.Expense;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class FullExpenseAdapter extends RecyclerView.Adapter<FullExpenseAdapter.ExpenseViewHolder> {

    private final List<ExpenseDisplayItem> expenseList;
    private final Context context;
    private final OnItemEditListener listener;

    // SỬA: Cập nhật interface để nhận ExpenseDisplayItem
    public interface OnItemEditListener {
        void onExpenseEditClick(ExpenseDisplayItem expenseItem);
        void onExpenseDeleteClick(ExpenseDisplayItem expenseItem);
    }

    public FullExpenseAdapter(Context context, List<ExpenseDisplayItem> expenseList, OnItemEditListener listener) {
        this.context = context;
        this.expenseList = expenseList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        // Lấy ExpenseDisplayItem
        final ExpenseDisplayItem expenseItem = expenseList.get(position);
        // Lấy đối tượng Expense thực tế
        final Expense expense = expenseItem.getExpense();

        // 1. Hiển thị dữ liệu
        holder.tvDescription.setText(expense.getDescription());
        holder.tvAmount.setText(utils.FormatUtils.formatVnd(expense.getAmount()));
        holder.tvCategory.setText(expense.getCategory());
        holder.tvDate.setText(expense.getDate());
        Log.d("FULL_ADAPTER",
                "ID=" + expense.getId()
                        + " | Desc=" + expense.getDescription()
                        + " | Recurring=" + expense.isRecurringExpense());
        // 2. Lấy trạng thái định kỳ
        boolean isRecurring = expense.isRecurringExpense();

        // 3. Xử lý hiển thị/ẩn nút Edit và Delete

        // Khắc phục Lỗi: Ẩn nút Chỉnh sửa/Xóa cho chi phí lặp lại
        if (expense.isRecurringExpense()) {
            // Log để kiểm tra trạng thái Recurring
            Log.d("FULL_ADAPTER", "ID=" + expense.getId() + " | Desc=" + expense.getDescription() + " | Recurring=true (Hidden)");

            // Ẩn nút Edit và Delete
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);

            // Vô hiệu hóa Listener
            holder.btnEdit.setOnClickListener(null);
            holder.btnDelete.setOnClickListener(null);
        } else {
            // Log để kiểm tra trạng thái Recurring
            Log.d("FULL_ADAPTER", "ID=" + expense.getId() + " | Desc=" + expense.getDescription() + " | Recurring=false (Visible)");

            // Hiển thị nút Edit và Delete
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);

            // Thiết lập Click Listener (Chỉ khi hiển thị)
            holder.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onExpenseEditClick(expenseItem);
            });
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onExpenseDeleteClick(expenseItem);
            });

            // Thiết lập click listener cho nút Delete - TRUYỀN expenseItem
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onExpenseDeleteClick(expenseItem);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public void updateData(List<ExpenseDisplayItem> newExpenses) {
        expenseList.clear();
        expenseList.addAll(newExpenses);
        notifyDataSetChanged();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDescription;
        final TextView tvAmount;
        final TextView tvCategory;
        final TextView tvDate;
        final ImageView btnEdit;
        final ImageView btnDelete;

        public ExpenseViewHolder(View itemView) {
            super(itemView);
            // Ánh xạ các thành phần từ item_expense.xml
            tvDescription = itemView.findViewById(R.id.tvExpenseDescription);
            tvAmount = itemView.findViewById(R.id.tvExpenseAmount);
            tvCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvDate = itemView.findViewById(R.id.tvExpenseDate);
            btnEdit = itemView.findViewById(R.id.ivEdit);
            btnDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}