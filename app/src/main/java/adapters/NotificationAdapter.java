// File: adapters/NotificationAdapter.java
package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cem1.R; // Đảm bảo đúng package của bạn
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import models.Notification; // Đảm bảo đường dẫn đến model class

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private final Context context;
    private List<Notification> notificationList;
    private final SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US);

    public NotificationAdapter(Context context, List<Notification> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    // Cập nhật danh sách mới
    public void setNotificationList(List<Notification> newNotificationList) {
        this.notificationList = newNotificationList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notificationList.get(position);

        // 1. Type - Short Title
        holder.titleTextView.setText(String.format(
                Locale.getDefault(),
                "%s - %s",
                notification.getType(),
                notification.getShortTitle()
        ));

        // 2. Description
        holder.descriptionTextView.setText(notification.getDescription());

        // 3. Time (Định dạng lại)
        try {
            Date date = dbFormat.parse(notification.getTimestamp());
            if (date != null) {
                holder.timeTextView.setText(displayFormat.format(date));
            }
        } catch (ParseException e) {
            holder.timeTextView.setText(notification.getTimestamp()); // Giữ nguyên nếu có lỗi
        }

        // 4. Icon và Màu sắc dựa trên Type
        if (Notification.TYPE_BUDGET.equals(notification.getType())) {
            holder.iconImageView.setImageResource(R.drawable.ic_budget_alert);
            holder.iconImageView.setColorFilter(ContextCompat.getColor(context, R.color.red));
        } else if (Notification.TYPE_RECURRING.equals(notification.getType())) {
            holder.iconImageView.setImageResource(R.drawable.ic_recurring_expense);
            holder.iconImageView.setColorFilter(ContextCompat.getColor(context, R.color.blue));
        } else {
            holder.iconImageView.setImageResource(R.drawable.ic_notification_default);
            holder.iconImageView.setColorFilter(ContextCompat.getColor(context, R.color.gray));
        }
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        final ImageView iconImageView;
        final TextView titleTextView;
        final TextView descriptionTextView;
        final TextView timeTextView;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            iconImageView = itemView.findViewById(R.id.notification_icon);
            titleTextView = itemView.findViewById(R.id.notification_title);
            descriptionTextView = itemView.findViewById(R.id.notification_description);
            timeTextView = itemView.findViewById(R.id.notification_time);
        }
    }
}