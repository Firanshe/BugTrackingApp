package com.example.help;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BugAdapter extends RecyclerView.Adapter<BugAdapter.BugViewHolder> {

    public interface OnBugDeletedListener {
        void onBugDeleted();
    }

    private final List<BugItem> bugList;
    private final OnBugDeletedListener deleteListener;
    private final Context context; // Store the context passed from the Activity

    private static final int VIEW_BUG_DETAILS_REQUEST = 4;

    public BugAdapter(List<BugItem> bugList, Context context) {
        this.bugList = bugList;
        this.context = context; // Store the activity context
        if (context instanceof OnBugDeletedListener) {
            this.deleteListener = (OnBugDeletedListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnBugDeletedListener");
        }
    }

    @NonNull
    @Override
    public BugViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new BugViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BugViewHolder holder, int position) {
        BugItem currentItem = bugList.get(position);
        holder.titleTextView.setText(currentItem.bugName);
        holder.descriptionTextView.setText("Project: " + currentItem.projectName);
        holder.creatorImageView.setImageResource(currentItem.creatorImageResId);

        // --- THIS IS THE FINAL, CORRECTED LISTENER ---
        holder.detailsButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                BugItem clickedBug = bugList.get(currentPosition);
                int originalIndex = BugManager.getInstance().getBugList().indexOf(clickedBug);

                if (originalIndex != -1) {
                    Intent intent = new Intent(context, BugDetailsActivity.class); // Use the reliable context
                    intent.putExtra("BUG_INDEX", originalIndex);

                    // **THE FIX:** Cast the reliable context, not the view's context.
                    if (context instanceof Activity) {
                        ((Activity) context).startActivityForResult(intent, VIEW_BUG_DETAILS_REQUEST);
                    }
                } else {
                    Toast.makeText(context, "Error: Bug not found.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        // --- END OF CORRECTION ---

        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                BugItem itemToRemove = bugList.get(currentPosition);

                BugManager.getInstance().getBugList().remove(itemToRemove);
                bugList.remove(currentPosition);

                notifyItemRemoved(currentPosition);
                notifyItemRangeChanged(currentPosition, bugList.size());
                Toast.makeText(context, "Bug deleted", Toast.LENGTH_SHORT).show();

                if (deleteListener != null) {
                    deleteListener.onBugDeleted();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return bugList.size();
    }

    class BugViewHolder extends RecyclerView.ViewHolder {
        ImageView creatorImageView;
        TextView titleTextView;
        TextView descriptionTextView;
        Button detailsButton;
        Button deleteButton;

        public BugViewHolder(@NonNull View itemView) {
            super(itemView);
            creatorImageView = itemView.findViewById(R.id.creator_profile_image);
            titleTextView = itemView.findViewById(R.id.project_name);
            descriptionTextView = itemView.findViewById(R.id.project_description);
            detailsButton = itemView.findViewById(R.id.details_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}
