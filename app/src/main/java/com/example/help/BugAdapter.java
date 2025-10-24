package com.example.help;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BugAdapter extends RecyclerView.Adapter<BugAdapter.BugViewHolder> {

    private final List<Bug> bugList;
    private final OnBugClickListener onBugClickListener;

    // The constructor now correctly accepts the list and the listener
    public BugAdapter(List<Bug> bugList, OnBugClickListener onBugClickListener) {
        this.bugList = bugList;
        this.onBugClickListener = onBugClickListener;
    }

    @NonNull
    @Override
    public BugViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate your beautiful item_bug.xml layout
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bug, parent, false);
        return new BugViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull BugViewHolder holder, int position) {
        Bug currentBug = bugList.get(position);
        holder.bind(currentBug, onBugClickListener);
    }

    @Override
    public int getItemCount() {
        return bugList.size();
    }

    // Interface defined inside the BugAdapter
    public interface OnBugClickListener {
        void onBugClick(Bug bug);
    }

    // ViewHolder class
    public static class BugViewHolder extends RecyclerView.ViewHolder {
        private final TextView bugTitle;
        private final TextView bugDescription;
        private final TextView bugPriority;
        private final TextView bugProjectName;
        private final TextView bugStatus;

        public BugViewHolder(@NonNull View itemView) {
            super(itemView);
            bugTitle = itemView.findViewById(R.id.bug_title);
            bugDescription = itemView.findViewById(R.id.bug_description);
            bugPriority = itemView.findViewById(R.id.bug_priority);
            bugProjectName = itemView.findViewById(R.id.bug_project_name);
            bugStatus = itemView.findViewById(R.id.bug_status);
        }

        public void bind(final Bug bug, final OnBugClickListener listener) {
            bugTitle.setText(bug.getTitle());
            bugDescription.setText(bug.getDescription());
            bugProjectName.setText(bug.getProjectName());
            bugStatus.setText(bug.getStatus());

            // You can add logic for priority here if you have it in your Bug model
            // For now, we'll hide it if the field is null or empty.
            // bugPriority.setText(bug.getPriority());

            // Set the click listener on the entire item view
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBugClick(bug);
                }
            });
        }
    }
}
