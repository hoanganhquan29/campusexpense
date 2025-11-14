package adapters;



import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cem1.R;
import java.util.HashMap;
import java.util.List;

public class BudgetInputAdapter extends RecyclerView.Adapter<BudgetInputAdapter.BudgetViewHolder> {

    private final Context context;
    private final List<String> categories;
    private final HashMap<String, Double> budgetValues; // Stores input data

    public BudgetInputAdapter(Context context, List<String> categories, HashMap<String, Double> initialBudgets) {
        this.context = context;
        this.categories = categories;
        this.budgetValues = initialBudgets;
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget_input, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        String category = categories.get(position);
        holder.tvCategoryName.setText(category);

        // Display current budget amount
        Double currentAmount = budgetValues.get(category);
        holder.etBudgetAmount.setText(currentAmount != null && currentAmount > 0 ? String.valueOf(currentAmount) : "");

        // Detach previous TextWatcher to prevent wrong position updates
        if (holder.textWatcher != null) {
            holder.etBudgetAmount.removeTextChangedListener(holder.textWatcher);
        }

        // Create and attach new TextWatcher
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    double amount = Double.parseDouble(s.toString());
                    budgetValues.put(category, amount);
                } catch (NumberFormatException e) {
                    budgetValues.put(category, 0.0);
                }
            }
        };
        holder.etBudgetAmount.addTextChangedListener(holder.textWatcher);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    /**
     * Retrieves all entered budget values
     */
    public HashMap<String, Double> getBudgetValues() {
        return budgetValues;
    }

    public static class BudgetViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        EditText etBudgetAmount;
        TextWatcher textWatcher;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvBudgetCategoryName);
            etBudgetAmount = itemView.findViewById(R.id.etBudgetAmount);
        }
    }
}
