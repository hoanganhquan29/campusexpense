package adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R;
import models.BudgetSummary;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;

public class BudgetSummaryAdapter extends RecyclerView.Adapter<BudgetSummaryAdapter.SummaryViewHolder> {

    private final Context context;
    private List<BudgetSummary> summaryList;
    private final DecimalFormat currencyFormat = new DecimalFormat("#,###");

    public BudgetSummaryAdapter(Context context, List<BudgetSummary> summaryList) {
        this.context = context;
        this.summaryList = summaryList;
    }

    @NonNull
    @Override
    public SummaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget_summary, parent, false);
        return new SummaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SummaryViewHolder holder, int position) {
        BudgetSummary summary = summaryList.get(position);

        holder.tvCategoryName.setText(summary.getCategory());

        double budget = summary.getBudgetAmount();
        double spent = summary.getSpentAmount();
        double remaining = budget - spent;

        // 1. Spent vs Budget Text
        String spentVsBudgetText = String.format(Locale.US, "%s / %s VND",
                currencyFormat.format(spent), currencyFormat.format(budget));
        holder.tvSpentVsBudget.setText(spentVsBudgetText);

        // 2. Remaining Text and Color
        holder.tvRemaining.setText(String.format(Locale.US, "Remaining: %s VND",
                currencyFormat.format(Math.abs(remaining))));

        int progressColor;
        if (remaining >= 0) {
            // Within budget (Green)
            holder.tvRemaining.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            // Over budget (Red)
            holder.tvRemaining.setTextColor(Color.parseColor("#F44336"));
            holder.tvRemaining.setText(String.format(Locale.US, "Overspent: %s VND",
                    currencyFormat.format(Math.abs(remaining))));
        }

        // 3. Progress Bar
        int progress = (budget > 0) ? (int) ((spent / budget) * 100) : 0;
        holder.progressBar.setMax(100);
        holder.progressBar.setProgress(Math.min(progress, 100));

        // Change progress bar color based on spending percentage
        if (progress >= 100) {
            progressColor = Color.parseColor("#F44336"); // Red
        } else if (progress >= 75) {
            progressColor = Color.parseColor("#FFC107"); // Yellow
        } else {
            progressColor = Color.parseColor("#2196F3"); // Blue
        }
        holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(progressColor));
    }

    @Override
    public int getItemCount() {
        return summaryList.size();
    }

    public void updateData(List<BudgetSummary> newSummaryList) {
        this.summaryList = newSummaryList;
        notifyDataSetChanged();
    }

    public static class SummaryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        TextView tvSpentVsBudget;
        TextView tvRemaining;
        ProgressBar progressBar;

        public SummaryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvSummaryCategoryName);
            tvSpentVsBudget = itemView.findViewById(R.id.tvSummarySpentVsBudget);
            tvRemaining = itemView.findViewById(R.id.tvSummaryRemaining);
            progressBar = itemView.findViewById(R.id.budgetProgressBar);
        }
    }
}