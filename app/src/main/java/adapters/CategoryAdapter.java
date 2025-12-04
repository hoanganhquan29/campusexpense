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
import android.graphics.PorterDuff; // Cần import này
import android.os.Build;
import utils.FormatUtils;
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final Context context;
    // Sửa kiểu dữ liệu để nhận List<CategoryDisplayItem>
    private final List<CategoryDisplayItem> categoryDisplayList;
    private final OnCategoryActionListener listener;
    // 1. ĐỊNH NGHĨA MẢNG MÀU SẮC ĐỂ LUÂN PHIÊN
    private static final int[] PROGRESS_COLORS = new int[] {
            Color.parseColor("#4CAF50"), // Xanh lá
            Color.parseColor("#2196F3"), // Xanh dương
            Color.parseColor("#F44336"), // Đỏ
            Color.parseColor("#FFC107"), // Vàng
            Color.parseColor("#9C27B0"), // Tím (Thêm màu để luân phiên)
            Color.parseColor("#009688")  // Xanh ngọc (Thêm màu để luân phiên)
    };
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

        // Thay thế bằng FormatUtils.formatVnd để định dạng tiền tệ (VND)
        String budgetText = FormatUtils.formatVnd(budget);
        String spentText = FormatUtils.formatVnd(spent);

        holder.tvBudgetStatus.setText("Spent: " + spentText + " / Budget: " + budgetText);

        int progressPercentage = 0;
        if (budget > 0) {
            progressPercentage = (int) ((spent / budget) * 100);
        }

        // 2. CHỌN MÀU THEO VỊ TRÍ (MỖI ITEM MỘT MÀU KHÁC NHAU)
        int colorIndex = position % PROGRESS_COLORS.length;
        int selectedColor = PROGRESS_COLORS[colorIndex];

        // 3. Cài đặt màu và tiến trình cho ProgressBar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // API 21+
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(selectedColor));
        } else {
            // API cũ hơn
            holder.progressBar.getProgressDrawable().setColorFilter(selectedColor, PorterDuff.Mode.SRC_IN);
        }

        holder.progressBar.setProgress(Math.min(progressPercentage, 100));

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