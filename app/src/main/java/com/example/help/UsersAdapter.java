package com.example.help;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.Date;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.ViewHolder> {

    private List<Map<String, Object>> userList;

    public UsersAdapter(List<Map<String, Object>> userList) {
        this.userList = userList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> user = userList.get(position);

        holder.userEmail.setText((String) user.get("email"));
        holder.userId.setText("ID: " + user.get("id"));

        // Format timestamp
        Object createdAt = user.get("createdAt");
        if (createdAt != null) {
            if (createdAt instanceof Long) {
                Date date = new Date((Long) createdAt);
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
                holder.userCreated.setText("Created: " + sdf.format(date));
            } else {
                holder.userCreated.setText("Created: " + createdAt.toString());
            }
        } else {
            holder.userCreated.setText("Created: Unknown");
        }
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userEmail, userId, userCreated;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userEmail = itemView.findViewById(R.id.user_email);
            userId = itemView.findViewById(R.id.user_id);
            userCreated = itemView.findViewById(R.id.user_created);
        }
    }
}