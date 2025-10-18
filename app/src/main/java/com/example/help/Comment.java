package com.example.help;

public class Comment {
    String author;
    String text;
    String timestamp; // The timestamp is definitely here
    int authorImageResId;

    // The constructor definitely accepts four arguments here
    public Comment(String author, String text, String timestamp, int authorImageResId) {
        this.author = author;
        this.text = text;
        this.timestamp = timestamp; // It is assigned here
        this.authorImageResId = authorImageResId;
    }
}
