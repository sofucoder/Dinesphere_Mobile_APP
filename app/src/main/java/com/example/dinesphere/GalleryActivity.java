package com.example.dinesphere;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView galleryRecyclerView;
    private GalleryAdapter galleryAdapter;
    private List<GalleryImage> galleryList = new ArrayList<>();
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        Toolbar toolbar = findViewById(R.id.toolbar_gallery);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        galleryRecyclerView = findViewById(R.id.galleryRecyclerView);
        // Display in a professional grid with 2 columns
        galleryRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        galleryAdapter = new GalleryAdapter(galleryList);
        galleryRecyclerView.setAdapter(galleryAdapter);

        // --- FETCH DYNAMIC GALLERY FROM CLOUD ---
        loadCloudGallery();
    }

    private void loadCloudGallery() {
        DatabaseReference galleryRef = FirebaseDatabase.getInstance(DB_URL).getReference("gallery");
        galleryRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                galleryList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    GalleryImage img = ds.getValue(GalleryImage.class);
                    if (img != null) {
                        galleryList.add(img);
                    }
                }
                galleryAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Log error if needed
            }
        });
    }
}
