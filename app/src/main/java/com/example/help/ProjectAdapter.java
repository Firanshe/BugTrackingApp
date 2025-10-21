package com.example.help;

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
import java.util.ArrayList;
import java.util.Locale;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    private final ArrayList<Project> projectList;

    // The constructor correctly takes only the list
    public ProjectAdapter(ArrayList<Project> projectList) {
        this.projectList = projectList;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project currentProject = projectList.get(position);
        Context context = holder.itemView.getContext();

        holder.titleTextView.setText(currentProject.getProjectName());
        holder.descriptionTextView.setText(currentProject.getDescription());
        holder.statusTextView.setText(currentProject.getStatus());

        if (currentProject.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.dateTextView.setText(sdf.format(currentProject.getCreatedAt()));
        } else {
            holder.dateTextView.setText("");
        }

        holder.detailsButton.setOnClickListener(v -> {
            String projectId = currentProject.getId();
            if (projectId != null && !projectId.isEmpty()) {
                Intent intent = new Intent(context, ProjectDetailsActivity.class);
                intent.putExtra("PROJECT_ID", projectId);
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Error: Project ID is missing.", Toast.LENGTH_SHORT).show();
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                String projectId = projectList.get(currentPosition).getId();
                FirebaseFirestore.getInstance().collection("projects").document(projectId)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            projectList.remove(currentPosition);
                            notifyItemRemoved(currentPosition);
                            notifyItemRangeChanged(currentPosition, projectList.size());
                            Toast.makeText(context, "Project deleted successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Failed to delete project", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public int getItemCount() {
        return projectList.size();
    }

    public static class ProjectViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, descriptionTextView, statusTextView, dateTextView;
        Button detailsButton, deleteButton;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.project_name);
            descriptionTextView = itemView.findViewById(R.id.project_description);
            statusTextView = itemView.findViewById(R.id.project_status);
            dateTextView = itemView.findViewById(R.id.project_date);
            detailsButton = itemView.findViewById(R.id.details_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}
