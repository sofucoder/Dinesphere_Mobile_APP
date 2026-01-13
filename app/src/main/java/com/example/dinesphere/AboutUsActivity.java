package com.example.dinesphere;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class AboutUsActivity extends AppCompatActivity {

    private RecyclerView galleryRecyclerView;
    private GalleryAdapter galleryAdapter;
    private List<GalleryImage> galleryList = new ArrayList<>();
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private Timer galleryTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);

        Toolbar toolbar = findViewById(R.id.toolbar_about);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_about);
        NestedScrollView scrollView = findViewById(R.id.about_us_scrollview);

        // --- TRANSPARENT TOOLBAR EFFECT ---
        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            else appBarLayout.setBackgroundColor(Color.TRANSPARENT);
        });

        // --- CIRCULAR GALLERY SETUP ---
        galleryRecyclerView = findViewById(R.id.galleryRecyclerView_about);
        SlowScrollLinearLayoutManager layoutManager = new SlowScrollLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        galleryRecyclerView.setLayoutManager(layoutManager);
        
        galleryAdapter = new GalleryAdapter(galleryList);
        galleryRecyclerView.setAdapter(galleryAdapter);

        // Snap helper for centering exactly one image
        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(galleryRecyclerView);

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
                    if (img != null) galleryList.add(img);
                }
                galleryAdapter.notifyDataSetChanged();
                
                // Start circular logic
                if (galleryList.size() > 0) {
                    // Set starting position to middle for circular effect
                    galleryRecyclerView.scrollToPosition(Integer.MAX_VALUE / 2 - ((Integer.MAX_VALUE / 2) % galleryList.size()));
                    startAutoSlide();
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void startAutoSlide() {
        if (galleryTimer != null) galleryTimer.cancel();
        
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable runnable = () -> {
            LinearLayoutManager layoutManager = (LinearLayoutManager) galleryRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                int current = layoutManager.findFirstCompletelyVisibleItemPosition();
                if (current != RecyclerView.NO_POSITION) {
                    galleryRecyclerView.smoothScrollToPosition(current + 1);
                }
            }
        };

        galleryTimer = new Timer();
        galleryTimer.schedule(new TimerTask() {
            @Override public void run() { handler.post(runnable); }
        }, 3000, 4000); 
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (galleryTimer != null) galleryTimer.cancel();
    }
}
