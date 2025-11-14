package adapters;

import android.content.Context;
import android.content.res.ColorStateList; // Cần import này
import android.graphics.Color; // Cần import này cho Color.RED, Color.GREEN, v.v.
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar; // Cần import này
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R;
import models.Category;
import models.CategoryDisplayItem; // Cần import này
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final Context context;
    // Sửa kiểu dữ liệu để nhận List<CategoryDisplayItem>
    private final List<CategoryDisplayItem> categoryDisplayList;
    private final OnCategoryActionListener listener;

    // Interface để xử lý các hành động click từ Activity
    public interface OnCategoryActionListener {
        void onEditClick(Category category);
        void onDeleteClick(Category category);
    }

    // Sửa Constructor để nhận List<CategoryDisplayItem>
    public CategoryAdapter(Context context, List<CategoryDisplayItem> categoryDisplayList, OnCategoryActionListener listener) {
        this.context = context;
        this.categoryDisplayList = categoryDisplayList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryDisplayItem item = categoryDisplayList.get(position);
        final Category category = item.category;

        holder.tvCategoryName.setText(category.getName());

        // --- LOGIC HIỂN THỊ BUDGET VÀ SPENT ---
        double budget = item.budget;
        double spent = item.spent;

        // Định dạng tiền tệ (Sử dụng Locale Việt Nam)
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        String budgetText = nf.format(budget);
        String spentText = nf.format(spent);

        holder.tvBudgetStatus.setText("Spent: " + spentText + " / Budget: " + budgetText);

        int progressPercentage = 0;
        int progressBarColor = Color.parseColor("#4CAF50"); // Màu xanh lá cây (Màu mặc định)

        if (budget > 0) {
            progressPercentage = (int) ((spent / budget) * 100);

            if (spent > budget) {
                progressBarColor = Color.RED; // Vượt ngân sách thì màu đỏ
            } else if (progressPercentage >= 80) {
                progressBarColor = Color.parseColor("#FFC107"); // Gần hết ngân sách (Màu vàng)
            }
            // Nếu progress < 80% thì giữ nguyên màu xanh lá cây mặc định
        }

        // Cài đặt màu và tiến trình cho ProgressBar
        // Khắc phục lỗi 'Cannot resolve method 'setProgressTintList'' bằng cách sử dụng ColorStateList.valueOf
        holder.progressBar.setProgressTintList(ColorStateList.valueOf(progressBarColor));

        // Khắc phục lỗi 'Cannot resolve method 'setProgress'' và giới hạn progress hiển thị
        holder.progressBar.setProgress(Math.min(progressPercentage, 100));
        // ------------------------------------------

        // Handle Edit button click
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(category);
            }
        });

        // Handle Delete button click
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryDisplayList.size();
    }

    // Sửa updateData để nhận List<CategoryDisplayItem>
    public void updateData(List<CategoryDisplayItem> newCategoryDisplayList) {
        this.categoryDisplayList.clear();
        this.categoryDisplayList.addAll(newCategoryDisplayList);
        notifyDataSetChanged();
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        ImageButton btnEdit;
        ImageButton btnDelete;
        TextView tvBudgetStatus;
        ProgressBar progressBar; // Đã sửa lỗi 'Cannot resolve symbol 'ProgressBar''

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            btnEdit = itemView.findViewById(R.id.btnEditCategory);
            btnDelete = itemView.findViewById(R.id.btnDeleteCategory);
            // THÀNH PHẦN MỚI
            tvBudgetStatus = itemView.findViewById(R.id.tvBudgetStatus);
            progressBar = itemView.findViewById(R.id.budgetProgressBar);
        }
    }
}