package com.example.help;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView usersRecyclerView;
    private TextView userCountText;
    private List<Map<String, Object>> userList = new ArrayList<>();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        usersRecyclerView = findViewById(R.id.users_recycler_view);
        userCountText = findViewById(R.id.user_count_text);

        loadAllUsers();
    }

    private void loadAllUsers() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        userList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Map<String, Object> userData = document.getData();
                            userData.put("id", document.getId()); // Add document ID
                            userList.add(userData);

                            // Log each user
                            Log.d("FirestoreUsers", "User: " + document.getId() + " => " + document.getData());
                        }

                        userCountText.setText("Total Users: " + userList.size());
                        setupRecyclerView();

                    } else {
                        Log.w("FirestoreUsers", "Error getting documents.", task.getException());
                        userCountText.setText("Error loading users");
                    }
                });
    }

    private void setupRecyclerView() {
        UsersAdapter adapter = new UsersAdapter(userList);
        usersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        usersRecyclerView.setAdapter(adapter);
    }
}