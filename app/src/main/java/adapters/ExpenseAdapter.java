package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R; // Đảm bảo đúng package R
import models.Expense; // Đảm bảo đúng package Model
import java.util.List;
import java.util.Locale;
import utils.FormatUtils;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private final Context context;
    private List<Expense> expenseList;
    private OnItemEditListener editListener; // New listener

    // Interface to handle the Edit button click event
    public interface OnItemEditListener {
        void onEditClick(Expense expense);
        void onDeleteClick(Expense expense);
    }
    public ExpenseAdapter(Context context, List<Expense> expenseList, OnItemEditListener listener) { // 🚨 Cập nhật constructor
        this.context = context;
        this.expenseList = expenseList;
        this.editListener = listener; // Assign the listener
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ánh xạ layout item_expense.xml
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);

        // Hiển thị dữ liệu
        holder.tvDescription.setText(expense.getDescription());
        holder.tvCategory.setText(expense.getCategory());

        // Định dạng số tiền: 🚨 ĐÃ TỐI ƯU HÓA CHỈ GỌI MỘT LẦN
        String amountText = utils.FormatUtils.formatVnd(expense.getAmount());
        // holder.tvAmount.setText(FormatUtils.formatVnd(expense.getAmount())); // Dòng này bị loại bỏ

        // Hiển thị ngày (Cần thêm logic định dạng ngày/thời gian thực tế)
        holder.tvDate.setText(expense.getDate());

        // Tùy chỉnh Icon theo Category (Đơn giản, có thể mở rộng sau)
        // Dùng một icon mặc định
        holder.ivIcon.setImageResource(R.drawable.ic_shopping_cart);

        holder.tvDescription.setText(expense.getDescription());
        holder.tvCategory.setText(expense.getCategory());

        holder.tvAmount.setText(amountText); // 🚨 SỬ DỤNG BIẾN ĐÃ ĐỊNH DẠNG
        holder.tvDate.setText(expense.getDate());
        holder.ivIcon.setImageResource(R.drawable.ic_shopping_cart);
        // 🚨 THIẾT LẬP SỰ KIỆN CLICK CHO NÚT EDIT
        holder.ivEdit.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onEditClick(expense);
            }
        });
        // 🚨 MỚI: THIẾT LẬP SỰ KIỆN CLICK CHO NÚT DELETE
        holder.ivDelete.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onDeleteClick(expense);
            }
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    /**
     * Method để cập nhật dữ liệu khi có thay đổi (thêm chi tiêu mới)
     */
    public void updateData(List<Expense> newExpenseList) {
        this.expenseList = newExpenseList;
        notifyDataSetChanged();
    }

    // ViewHolder class
    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvDescription, tvCategory, tvAmount, tvDate;
        // 🚨 THÊM ImageView cho nút Edit (Giả định ID là ivEdit)
        ImageView ivEdit;
        ImageView ivDelete;
        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivExpenseIcon);
            tvDescription = itemView.findViewById(R.id.tvExpenseDescription);
            tvCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvAmount = itemView.findViewById(R.id.tvExpenseAmount);
            tvDate = itemView.findViewById(R.id.tvExpenseDate);
            // 🚨 ÁNH XẠ IV EDIT
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }}

