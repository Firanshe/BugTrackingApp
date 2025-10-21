package com.example.help;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

// --- FIX 1: The adapter now works with a List of the new 'Bug' model class. ---
public class BugAdapter extends RecyclerView.Adapter<BugAdapter.BugViewHolder> {

    private final List<Bug> bugList;
    private final Context context;

    // --- FIX 2: The constructor now accepts a List of 'Bug' objects. ---
    public BugAdapter(List<Bug> bugList, Context context) {
        this.bugList = bugList;
        this.context = context;
    }

    @NonNull
    @Override
    public BugViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // You are using item_project.xml, so we will keep it.
        // For better naming, you might want to create a copy named 'item_bug.xml' later.
        View view = LayoutInflater.from(context).inflate(R.layout.item_project, parent, false);
        return new BugViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BugViewHolder holder, int position) {
        // --- FIX 3: Get a 'Bug' object, not a 'BugItem'. ---
        Bug currentBug = bugList.get(position);

        // --- FIX 4: Populate views with data from the 'Bug' object using its getters. ---
        holder.titleTextView.setText(currentBug.getTitle());
        holder.descriptionTextView.setText("Project: " + currentBug.getProjectName());
        holder.statusTextView.setText(currentBug.getStatus()); // Assumes item_project.xml has a status TextView

        // Format the timestamp for display
        if (currentBug.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.dateTextView.setText(sdf.format(currentBug.getCreatedAt()));
        } else {
            holder.dateTextView.setText("");
        }

        // --- FIX 5: The "Details" button now passes the Firestore Document ID. ---
        holder.detailsButton.setOnClickListener(v -> {
            // No need to find the index anymore, we have the ID!
            String bugId = currentBug.getId();
            if (bugId != null && !bugId.isEmpty()) {
                // This will eventually open a BugDetailsActivity
                Toast.makeText(context, "Open details for bug ID: " + bugId, Toast.LENGTH_SHORT).show();
                // Intent intent = new Intent(context, BugDetailsActivity.class);
                // intent.putExtra("BUG_ID", bugId);
                // context.startActivity(intent);
            } else {
                Toast.makeText(context, "Error: Bug ID is missing.", Toast.LENGTH_SHORT).show();
            }
        });

        // --- FIX 6: The "Delete" button now deletes from Firestore. ---
        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                String bugId = bugList.get(currentPosition).getId();

                // Delete the document from the 'bugs' collection in Firestore
                FirebaseFirestore.getInstance().collection("bugs").document(bugId)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            // On success, remove the item from the local list and notify the adapter
                            bugList.remove(currentPosition);
                            notifyItemRemoved(currentPosition);
                            notifyItemRangeChanged(currentPosition, bugList.size());
                            Toast.makeText(context, "Bug deleted successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            // On failure, show an error
                            Toast.makeText(context, "Failed to delete bug", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return bugList.size();
    }

    // --- FIX 7: The ViewHolder now holds the views from your item_project.xml layout. ---
    public static class BugViewHolder extends RecyclerView.ViewHolder {
        // You were using the views from item_project.xml, so we match them.
        TextView titleTextView;
        TextView descriptionTextView;
        TextView statusTextView; // Added for status
        TextView dateTextView;   // Added for date
        Button detailsButton;
        Button deleteButton;

        public BugViewHolder(@NonNull View itemView) {
            super(itemView);
            // These IDs must exist in your 'item_project.xml' file.
            titleTextView = itemView.findViewById(R.id.project_name);
            descriptionTextView = itemView.findViewById(R.id.project_description);
            detailsButton = itemView.findViewById(R.id.details_button);
            deleteButton = itemView.findViewById(R.id.delete_button);

            // NOTE: Your item_project.xml may not have these. You may need to add them.
            statusTextView = itemView.findViewById(R.id.project_status); // Example ID
            dateTextView = itemView.findViewById(R.id.project_date);   // Example ID
        }
    }
}
