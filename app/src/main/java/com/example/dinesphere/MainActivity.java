package com.example.dinesphere;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;
import com.google.firebase.FirebaseApp;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    private Timer eventsTimer, reviewsTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_main);

        // --- CRITICAL: Initialize Cloud-Synced Cart ---
        Cart.getInstance().initCloudCart(this);

        // --- Center Button Listeners ---
        findViewById(R.id.card_our_menu).setOnClickListener(v -> startActivity(new Intent(this, OurMenuActivity.class)));
        findViewById(R.id.card_specials).setOnClickListener(v -> startActivity(new Intent(this, SpecialsActivity.class)));
        findViewById(R.id.card_about_us).setOnClickListener(v -> startActivity(new Intent(this, AboutUsActivity.class)));
        findViewById(R.id.card_reserve_table).setOnClickListener(v -> startActivity(new Intent(this, ReserveTableActivity.class)));

        // --- Setup RecyclerViews ---
        setupScrollingRecyclerView(findViewById(R.id.eventsRecyclerView), createEventList(), "events");
        setupScrollingRecyclerView(findViewById(R.id.reviewsRecyclerView), createReviewList(), "reviews");

        // --- Bottom Navigation ---
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            if (itemId == R.id.nav_cart) { startActivity(new Intent(this, CartActivity.class)); return true; }
            if (itemId == R.id.nav_delivery) { startActivity(new Intent(this, DeliveryActivity.class)); return true; }
            if (itemId == R.id.nav_summary) { startActivity(new Intent(this, PaymentSummaryActivity.class)); return true; }
            if (itemId == R.id.nav_info) { startActivity(new Intent(this, MyInfoActivity.class)); return true; }
            return false;
        });
    }

    private <T> void setupScrollingRecyclerView(RecyclerView recyclerView, List<T> list, String type) {
        SlowScrollLinearLayoutManager layoutManager = new SlowScrollLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        RecyclerView.Adapter<?> adapter;
        int initialPosition = Integer.MAX_VALUE / 2;
        if (type.equals("events")) adapter = new EventAdapter((List<Event>) list);
        else adapter = new ReviewAdapter((List<Review>) list);
        recyclerView.setAdapter(adapter);
        recyclerView.scrollToPosition(initialPosition);
        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(recyclerView);
        startCarouselScroll(recyclerView, type);
    }

    private void startCarouselScroll(RecyclerView recyclerView, String type) {
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable runnable = () -> {
            int currentPosition = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                recyclerView.smoothScrollToPosition(currentPosition + 1);
            }
        };
        Timer timer;
        if (type.equals("events")) { eventsTimer = new Timer(); timer = eventsTimer; }
        else { reviewsTimer = new Timer(); timer = reviewsTimer; }
        timer.schedule(new TimerTask() { @Override public void run() { handler.post(runnable); } }, 3000, 3500);
    }

    private List<Event> createEventList() {
        List<Event> eventList = new ArrayList<>();
        eventList.add(new Event("Birthday Party", R.drawable.hero_bg));
        eventList.add(new Event("Private Party", R.drawable.hero_bg));
        eventList.add(new Event("Custom Party", R.drawable.hero_bg));
        return eventList;
    }

    private List<Review> createReviewList() {
        List<Review> reviewList = new ArrayList<>();
        reviewList.add(new Review("The food was amazing!", "Sofonyas", R.drawable.ic_launcher_background));
        reviewList.add(new Review("A fantastic dining experience!", "Abrham", R.drawable.ic_launcher_background));
        reviewList.add(new Review("I had a wonderful time.", "Kalid", R.drawable.ic_launcher_background));
        return reviewList;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (eventsTimer != null) eventsTimer.cancel();
        if (reviewsTimer != null) reviewsTimer.cancel();
    }
}
