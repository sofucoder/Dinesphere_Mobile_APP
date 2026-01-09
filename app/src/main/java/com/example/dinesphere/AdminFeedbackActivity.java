package com.example.dinesphere;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminFeedbackActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminFeedbackAdapter adapter;
    private List<Feedback> feedbackList;
    private DatabaseReference databaseFeedback;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_feedback);

        Toolbar toolbar = findViewById(R.id.toolbar_feedback);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Firebase
        databaseFeedback = FirebaseDatabase.getInstance(DB_URL).getReference("feedback");

        recyclerView = findViewById(R.id.rvAdminFeedback);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        feedbackList = new ArrayList<>();
        adapter = new AdminFeedbackAdapter(feedbackList);
        recyclerView.setAdapter(adapter);

        loadFeedbackFromFirebase();
    }

    private void loadFeedbackFromFirebase() {
        databaseFeedback.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                feedbackList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Feedback fb = postSnapshot.getValue(Feedback.class);
                    if (fb != null) {
                        feedbackList.add(fb);
                    }
                }
                // Show newest feedback at the top
                Collections.reverse(feedbackList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminFeedbackActivity.this, "Error loading feedback", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
