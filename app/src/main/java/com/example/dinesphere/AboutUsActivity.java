package com.example.dinesphere;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.AppBarLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class AboutUsActivity extends AppCompatActivity {

    private Timer galleryTimer;
    private RecyclerView galleryRecyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);

        Toolbar toolbar = findViewById(R.id.toolbar_about);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // --- FANCY: Transparent Toolbar ---
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_about);
        appBarLayout.setBackgroundColor(Color.TRANSPARENT);

        NestedScrollView scrollView = findViewById(R.id.about_us_scrollview);
        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) {
                appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            } else {
                appBarLayout.setBackgroundColor(Color.TRANSPARENT);
            }
        });

        // --- Setup Gallery RecyclerView with SLOW SCROLL ---
        galleryRecyclerView = findViewById(R.id.galleryRecyclerView_about);
        
        // NEW: Using the custom SlowScroll manager to match the home page style
        SlowScrollLinearLayoutManager layoutManager = new SlowScrollLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        galleryRecyclerView.setLayoutManager(layoutManager);

        List<Integer> galleryImages = new ArrayList<>();
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);

        GalleryAdapter galleryAdapter = new GalleryAdapter(galleryImages);
        galleryRecyclerView.setAdapter(galleryAdapter);
        
        // Start in the middle for infinite feel
        galleryRecyclerView.scrollToPosition(Integer.MAX_VALUE / 2);

        // Add Perfect Snapping
        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(galleryRecyclerView);

        // Start Auto-Scrolling Carousel
        startGalleryAutoScroll();
    }

    private void startGalleryAutoScroll() {
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable runnable = () -> {
            LinearLayoutManager layoutManager = (LinearLayoutManager) galleryRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                int currentPosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    galleryRecyclerView.smoothScrollToPosition(currentPosition + 1);
                }
            }
        };

        galleryTimer = new Timer();
        galleryTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                handler.post(runnable);
            }
        }, 3000, 3500); 
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (galleryTimer != null) {
            galleryTimer.cancel();
        }
    }
}
