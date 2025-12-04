package adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R;
import models.CategoryBudgetStatus;
import java.util.List;
import java.util.Locale;
import utils.FormatUtils;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Build;

public class CategoryBudgetStatusAdapter extends RecyclerView.Adapter<CategoryBudgetStatusAdapter.ViewHolder> {

    private List<CategoryBudgetStatus> categoryList;
    private final Locale locale = Locale.getDefault();
    // 1. ĐỊNH NGHĨA MẢNG MÀU SẮC ĐỂ LUÂN PHIÊN
    private static final int[] PROGRESS_COLORS = new int[] {
            0xFF4CAF50, // Xanh lá
            0xFF2196F3, // Xanh dương
            0xFFF44336, // Đỏ
            0xFFFFC107, // Vàng
            0xFF9C27B0, // Tím
            0xFF009688  // Xanh ngọc
    };

    public CategoryBudgetStatusAdapter(List<CategoryBudgetStatus> categoryList) {
        this.categoryList = categoryList;
    }

    public void updateList(List<CategoryBudgetStatus> newList) {
        this.categoryList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_category_budget_status, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryBudgetStatus item = categoryList.get(position);

        // Update Category Name
        holder.tvCategoryName.setText(item.getCategoryName());

        // Update Spent vs Budget (formatted as currency)
        String formattedSpent = utils.FormatUtils.formatVnd(item.getTotalSpent());
        String formattedBudget = utils.FormatUtils.formatVnd(item.getBudgetAmount());
        String spentVsBudgetText = String.format("Spent: %s / Budget: %s", formattedSpent, formattedBudget);
        holder.tvSpentVsBudget.setText(spentVsBudgetText);

        // Update Percentage Used
        int percentUsed = item.getPercentUsed();
        String percentText = String.format("%d%% used", percentUsed);
        holder.tvPercentUsed.setText(percentText);

        // 2. CHỌN MÀU THEO VỊ TRÍ (MỖI ITEM MỘT MÀU KHÁC NHAU)
        int colorIndex = position % PROGRESS_COLORS.length;
        int selectedColor = PROGRESS_COLORS[colorIndex];

        // Update Progress Bar
        holder.progressBarCategory.setProgress(percentUsed);

        // 3. Cài đặt màu cho ProgressBar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // API 21+
            holder.progressBarCategory.setProgressTintList(ColorStateList.valueOf(selectedColor));
        } else {
            // API cũ hơn
            holder.progressBarCategory.getProgressDrawable().setColorFilter(selectedColor, PorterDuff.Mode.SRC_IN);
        }
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        TextView tvSpentVsBudget;
        TextView tvPercentUsed;
        ProgressBar progressBarCategory;

        public ViewHolder(View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvSpentVsBudget = itemView.findViewById(R.id.tvSpentVsBudget);
            tvPercentUsed = itemView.findViewById(R.id.tvPercentUsed);
            progressBarCategory = itemView.findViewById(R.id.progressBarCategory);
        }
    }
}