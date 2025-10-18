package com.example.help;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adapter for the comments RecyclerView.
 * This version is corrected to match your item_comment.xml layout.
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private final List<Comment> commentList;

    public CommentAdapter(List<Comment> commentList) {
        this.commentList = commentList;
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This inflates your item_comment.xml layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment currentComment = commentList.get(position);

        // This now correctly populates the views from your layout
        holder.authorImage.setImageResource(currentComment.authorImageResId);
        holder.authorName.setText(currentComment.author); // Use authorName instead of authorText
        holder.commentText.setText(currentComment.text);
        holder.timestampText.setText(currentComment.timestamp);
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    class CommentViewHolder extends RecyclerView.ViewHolder {
        // These are the views defined in your item_comment.xml
        ImageView authorImage;
        TextView authorName; // Use authorName instead of authorText
        TextView commentText;
        TextView timestampText;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            // This now correctly finds the views by their IDs in your layout
            authorImage = itemView.findViewById(R.id.comment_author_image);
            authorName = itemView.findViewById(R.id.comment_author_name); // Use comment_author_name
            commentText = itemView.findViewById(R.id.comment_text);
            timestampText = itemView.findViewById(R.id.comment_timestamp);
        }
    }
}
