package com.example.help;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// This adapter is designed to work with a List of ActivityItem objects.
public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {

    private final List<ActivityItem> activityList;

    // The constructor takes the list of data.
    public ActivityAdapter(List<ActivityItem> activityList) {
        this.activityList = activityList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for a single row item.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Get the data object for the current row.
        ActivityItem item = activityList.get(position);

        // Populate the views in the ViewHolder with data from the object.
        holder.activityDescription.setText(item.getDescription());
        holder.activityIcon.setImageResource(item.getImageResId());

        // Safely set the timestamp.
        if (item.getTimestamp() != null) {
            long now = System.currentTimeMillis();
            // This creates a relative timestamp (e.g., "5 minutes ago").
            CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(
                    item.getTimestamp().getTime(), now, DateUtils.MINUTE_IN_MILLIS);
            holder.activityTimestamp.setText(relativeTime);
        } else {
            holder.activityTimestamp.setText(""); // Clear text if timestamp is null.
        }
    }

    @Override
    public int getItemCount() {
        return activityList != null ? activityList.size() : 0;
    }

    // The ViewHolder holds references to the views for a single row.
    public static class ViewHolder extends RecyclerView.ViewHolder {
        // These IDs must match the IDs in your 'item_activity.xml' file.
        ImageView activityIcon;
        TextView activityDescription;
        TextView activityTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find the views by their ID.
            activityIcon = itemView.findViewById(R.id.person_image); // Or R.id.activity_icon if you changed it
            activityDescription = itemView.findViewById(R.id.activity_text); // Or R.id.activity_description
            activityTimestamp = itemView.findViewById(R.id.activity_date); // Or R.id.activity_timestamp
        }
    }
}
