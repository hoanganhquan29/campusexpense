package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cem1.R;
import models.CategoryReport;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CategoryReportAdapter extends RecyclerView.Adapter<CategoryReportAdapter.ReportViewHolder> {

    private final List<CategoryReport> reportList;
    private final Context context;
    private final NumberFormat currencyFormatter;
    private final String periodType;
    public CategoryReportAdapter(Context context, List<CategoryReport> reportList,String periodType) {
        this.context = context;
        this.reportList = reportList;
        this.periodType = periodType; // <-- Khởi tạo
        this.currencyFormatter = NumberFormat.getInstance(new Locale("vi", "VN"));
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        CategoryReport report = reportList.get(position);
        NumberFormat nf = this.currencyFormatter; // Sử dụng currencyFormatter đã có trong Adapter

        // 1. Category Name & Total Spend (Giữ nguyên)
        holder.tvCategoryName.setText(report.getCategoryName());
        String formattedAmount = nf.format(report.getTotalAmount());
        holder.tvCategoryTotal.setText(String.format("-%s VNĐ", formattedAmount)); // Giả định là chi tiêu nên có dấu trừ
        holder.tvCategoryCount.setText(String.format("%d transactions", report.getExpenseCount()));


        // =================================================================
        // 2. Ngân sách (Budget) và Trạng thái (Remaining/Over/Under)
        // =================================================================
        double budget = report.getBudget();
        double totalSpend = report.getTotalAmount();

        if (budget > 0) {
            // Có ngân sách được đặt
            String formattedBudget = nf.format(budget);
            holder.tvCategoryBudget.setText(String.format("Budget: %s VNĐ", formattedBudget));

            double remaining = budget - totalSpend;
            String formattedRemaining = nf.format(Math.abs(remaining));

            if (remaining >= 0) {
                // Trong ngân sách hoặc vừa đủ (Màu xanh)
                holder.tvBudgetStatus.setText(String.format("Remaining: %s VNĐ", formattedRemaining));
                holder.tvBudgetStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
            } else {
                // Vượt ngân sách (Màu đỏ)
                holder.tvBudgetStatus.setText(String.format("Over by %s VNĐ", formattedRemaining));
                holder.tvBudgetStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            }

            holder.tvCategoryBudget.setVisibility(View.VISIBLE);
            holder.tvBudgetStatus.setVisibility(View.VISIBLE);
        } else {
            // Không có ngân sách được đặt (hoặc budget = 0.0)
            holder.tvCategoryBudget.setText("No budget set");
            holder.tvCategoryBudget.setVisibility(View.VISIBLE);
            holder.tvBudgetStatus.setVisibility(View.GONE); // Ẩn trạng thái ngân sách
        }


        // =================================================================
        // 3. So sánh với tháng trước (Compare to Last Month)
        // =================================================================
        if ("MONTHLY".equalsIgnoreCase(periodType)) {
            double lastMonthTotal = report.getLastMonthTotal();
            String comparisonText;
            int color;

            if (lastMonthTotal == 0 && totalSpend > 0) {
                // Trường hợp chi tiêu mới
                comparisonText = "Vs Last Month: NEW (+100%)";
                color = context.getResources().getColor(android.R.color.holo_red_dark);
            } else if (lastMonthTotal > 0) {
                double difference = totalSpend - lastMonthTotal;
                double percentage = (difference / lastMonthTotal) * 100;
                String sign = difference >= 0 ? "+" : "";
                String status = difference >= 0 ? "More" : "Less";

                // Màu xanh nếu chi tiêu ít hơn, màu đỏ nếu nhiều hơn
                color = difference <= 0 ? context.getResources().getColor(android.R.color.holo_green_dark) : context.getResources().getColor(android.R.color.holo_red_dark);

                comparisonText = String.format("Vs Last Month: %s%s VNĐ (%s%.1f%%) %s",
                        sign, nf.format(Math.abs(difference)), sign, Math.abs(percentage), status);
            } else { // Cả 2 đều bằng 0 hoặc lastMonthTotal = 0 và totalSpend = 0
                comparisonText = "Vs Last Month: N/A";
                color = context.getResources().getColor(android.R.color.darker_gray);
            }

            holder.tvComparisonToLastMonth.setText(comparisonText);
            holder.tvComparisonToLastMonth.setTextColor(color);
            holder.tvComparisonToLastMonth.setVisibility(View.VISIBLE);
        } else {
            // Ẩn đi nếu không phải báo cáo tháng
            holder.tvComparisonToLastMonth.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public void updateData(List<CategoryReport> newReportList) {
        reportList.clear();
        reportList.addAll(newReportList);
        notifyDataSetChanged();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategoryName;
        final TextView tvCategoryTotal;
        final TextView tvCategoryCount;
        final TextView tvCategoryBudget;
        final TextView tvBudgetStatus;
        final TextView tvComparisonToLastMonth;
        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvCategoryTotal = itemView.findViewById(R.id.tvCategoryTotal);
            tvCategoryCount = itemView.findViewById(R.id.tvCategoryCount);
            tvCategoryBudget = itemView.findViewById(R.id.tvCategoryBudget);
            tvBudgetStatus = itemView.findViewById(R.id.tvBudgetStatus);
            tvComparisonToLastMonth = itemView.findViewById(R.id.tvComparisonToLastMonth);
        }
    }
}