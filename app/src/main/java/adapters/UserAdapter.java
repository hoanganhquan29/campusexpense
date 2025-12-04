package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;


import com.example.cem1.R;

import java.util.List;

import models.User;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> userList;
    private long currentAdminId;
    private OnUserActionListener listener;
    private boolean isViewingDeletedUsers = false;

    public interface OnUserActionListener {
        void onChangeRole(User user);
        void onDeleteUser(User user);
        void onViewDetails(User user);
        void restoreUserAccount(User user);
    }

    public UserAdapter(Context context, List<User> userList, long currentAdminId, OnUserActionListener listener, boolean isViewingDeletedUsers) {
        this.context = context;
        this.userList = userList;
        this.currentAdminId = currentAdminId;
        this.listener = listener;
        this.isViewingDeletedUsers = isViewingDeletedUsers;
    }
    public void setUserList(List<User> userList) {
        this.userList = userList;
    }
    public void setIsViewingDeletedUsers(boolean isViewingDeletedUsers) {
        this.isViewingDeletedUsers = isViewingDeletedUsers;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvUserName.setText(user.getFullName());
        holder.tvUserEmail.setText(user.getUsername());

        // Display role with styling
        String roleText = user.getRole().toUpperCase();
        holder.tvUserRole.setText(roleText);

        if (user.isAdmin()) {
            holder.tvUserRole.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvUserRole.setTextColor(context.getResources().getColor(android.R.color.holo_blue_dark));
        }

        // Highlight current admin
        if (user.getId() == currentAdminId) {
            holder.cardView.setCardBackgroundColor(context.getResources().getColor(android.R.color.holo_blue_light));
            holder.tvUserName.setText(user.getFullName() + " (You)");
        } else {
            holder.cardView.setCardBackgroundColor(context.getResources().getColor(android.R.color.white));
        }
// LOGIC MỚI: Xử lý hiển thị dựa trên trạng thái xem
        if (isViewingDeletedUsers) {
            // Chế độ xem người dùng đã xóa: Hiển thị nút "Restore"
            holder.btnChangeRole.setVisibility(View.GONE);
            holder.btnDeleteUser.setText("Restore"); // Đổi nút "Delete" thành "Restore"
            holder.btnDeleteUser.setBackgroundColor(context.getResources().getColor(android.R.color.holo_green_dark));
            holder.btnDeleteUser.setEnabled(true); // Luôn bật nút Restore
            holder.btnDeleteUser.setAlpha(1.0f);

            // GÁN LISTENER CHO RESTORE
            holder.btnDeleteUser.setOnClickListener(v -> {
                if (listener != null) {
                    listener.restoreUserAccount(user); // GỌI PHƯƠNG THỨC RESTORE ĐÃ CÓ TRONG INTERFACE
                }
            });

        } else {
            // Chế độ xem người dùng đang hoạt động: Hiển thị nút "Delete"
            holder.btnChangeRole.setVisibility(View.VISIBLE);
            holder.btnDeleteUser.setText("Delete");
            // Reset màu nền nếu cần, ở đây tôi bỏ qua việc reset vì màu nền được xử lý khác ở trên.

            // GÁN LISTENER CHO DELETE
            holder.btnDeleteUser.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteUser(user); // GỌI PHƯƠNG THỨC DELETE
                }
            });

            // Logic Vô hiệu hóa/Kích hoạt nút Delete
            if (user.getId() == currentAdminId) {
                holder.btnDeleteUser.setEnabled(false); // Vô hiệu hóa nút Delete cho chính Admin
                holder.btnDeleteUser.setAlpha(0.5f);
            } else {
                holder.btnDeleteUser.setEnabled(true);
                holder.btnDeleteUser.setAlpha(1.0f);
            }
        }

        // Button listeners cho ChangeRole và ViewDetails
        // Chỉ thêm listener cho ChangeRole nếu không ở chế độ xem đã xóa
        if (!isViewingDeletedUsers) {
            holder.btnChangeRole.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onChangeRole(user);
                }
            });
        }

        // Listener cho ViewDetails (giữ nguyên)
        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDetails(user);
            }
        });

        // *** LOẠI BỎ PHẦN CODE LẶP LẠI (Dòng 129-133 trong code gốc) ***
        // Đã được xử lý trong khối 'else' (Active Users) ở trên.
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvUserName, tvUserEmail, tvUserRole;
        Button btnChangeRole, btnDeleteUser, btnViewDetails;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewUser);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            btnChangeRole = itemView.findViewById(R.id.btnChangeRole);
            btnDeleteUser = itemView.findViewById(R.id.btnDeleteUser);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}