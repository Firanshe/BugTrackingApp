package com.example.help;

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

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    private List<ProjectItem> projectList;

    public ProjectAdapter(List<ProjectItem> projectList) {
        this.projectList = projectList;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        ProjectItem currentItem = projectList.get(position);
        holder.projectName.setText(currentItem.projectName);
        holder.projectDescription.setText(currentItem.projectDescription);
        holder.creatorProfileImage.setImageResource(currentItem.creatorImageResId);

        // --- THIS IS THE FIX ---
        holder.detailsButton.setOnClickListener(v -> {
            // Get the adapter position at the moment of the click
            int currentPosition = holder.getAdapterPosition();
            // Ensure the position is valid
            if (currentPosition != RecyclerView.NO_POSITION) {
                Intent intent = new Intent(v.getContext(), ProjectDetailsActivity.class);
                // Pass the correct integer index with the key "PROJECT_INDEX"
                intent.putExtra("PROJECT_INDEX", currentPosition);
                v.getContext().startActivity(intent);
            }
        });
        // --- END OF FIX ---

        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                // Get the item to remove using the reliable current position
                ProjectItem itemToRemove = projectList.get(currentPosition);

                // Remove from the central manager first
                ProjectManager.getInstance().getProjectList().remove(itemToRemove);

                // Then update the adapter's list
                projectList.remove(currentPosition);

                notifyItemRemoved(currentPosition);
                notifyItemRangeChanged(currentPosition, projectList.size());
                Toast.makeText(v.getContext(), "Project deleted", Toast.LENGTH_SHORT).show();

                // It's good practice to tell the activity to refresh its views
                if (v.getContext() instanceof ProjectsActivity) {
                    ((ProjectsActivity) v.getContext()).updateProjectsView();
                } else if (v.getContext() instanceof MySettingsActivity) {
                    // Handle if used in MySettingsActivity
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return projectList.size();
    }

    class ProjectViewHolder extends RecyclerView.ViewHolder {
        ImageView creatorProfileImage;
        TextView projectName;
        TextView projectDescription;
        Button detailsButton;
        Button deleteButton;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            creatorProfileImage = itemView.findViewById(R.id.creator_profile_image);
            projectName = itemView.findViewById(R.id.project_name);
            projectDescription = itemView.findViewById(R.id.project_description);
            detailsButton = itemView.findViewById(R.id.details_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}


