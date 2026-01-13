package com.example.dinesphere;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    private Timer eventsTimer, reviewsTimer;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private static final int REQUEST_NOTIFICATION_PERMISSION = 101;

    private List<Event> eventList = new ArrayList<>();
    private List<Review> reviewList = new ArrayList<>();
    private EventAdapter eventAdapter;
    private ReviewAdapter reviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        checkNotificationPermission();

        // --- GHOST STYLE NAVIGATION ---
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setItemActiveIndicatorEnabled(true);
        bottomNav.setItemActiveIndicatorColor(ColorStateList.valueOf(getResources().getColor(R.color.brand_gold)));
        bottomNav.setItemIconTintList(getResources().getColorStateList(R.color.bottom_nav_item_color)); 
        bottomNav.setItemTextColor(getResources().getColorStateList(R.color.bottom_nav_text_color));
        bottomNav.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);

        Cart.getInstance().initCloudCart(this);

        // --- DYNAMIC RECYCLERVIEWS SETUP ---
        setupScrollingRecyclerView(findViewById(R.id.eventsRecyclerView), "events");
        setupScrollingRecyclerView(findViewById(R.id.reviewsRecyclerView), "reviews");

        // --- FETCH CLOUD DATA ---
        loadMarketingData();

        // Card Listeners
        findViewById(R.id.card_our_menu).setOnClickListener(v -> startActivity(new Intent(this, OurMenuActivity.class)));
        findViewById(R.id.card_specials).setOnClickListener(v -> startActivity(new Intent(this, SpecialsActivity.class)));
        findViewById(R.id.card_about_us).setOnClickListener(v -> startActivity(new Intent(this, AboutUsActivity.class)));
        findViewById(R.id.card_reserve_table).setOnClickListener(v -> startActivity(new Intent(this, ReserveTableActivity.class)));

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            if (itemId == R.id.nav_cart) { startActivity(new Intent(this, CartActivity.class)); return true; }
            if (itemId == R.id.nav_delivery) { startActivity(new Intent(this, DeliveryActivity.class)); return true; }
            if (itemId == R.id.nav_summary) { startActivity(new Intent(this, PaymentSummaryActivity.class)); return true; }
            if (itemId == R.id.nav_info) { startActivity(new Intent(this, MyInfoActivity.class)); return true; }
            return false;
        });
    }

    private void loadMarketingData() {
        DatabaseReference db = FirebaseDatabase.getInstance(DB_URL).getReference();

        // 1. Fetch Events
        db.child("events").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                eventList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Event event = ds.getValue(Event.class);
                    if (event != null) eventList.add(event);
                }
                if (eventAdapter != null) eventAdapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 2. Fetch Reviews
        db.child("reviews").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Review review = ds.getValue(Review.class);
                    if (review != null) reviewList.add(review);
                }
                if (reviewAdapter != null) reviewAdapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupScrollingRecyclerView(RecyclerView recyclerView, String type) {
        SlowScrollLinearLayoutManager layoutManager = new SlowScrollLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        
        if (type.equals("events")) {
            eventAdapter = new EventAdapter(eventList);
            recyclerView.setAdapter(eventAdapter);
        } else {
            reviewAdapter = new ReviewAdapter(reviewList);
            recyclerView.setAdapter(reviewAdapter);
        }

        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(recyclerView);
        startCarouselScroll(recyclerView, type);
    }

    private void startCarouselScroll(RecyclerView recyclerView, String type) {
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable runnable = () -> {
            int current = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
            if (current != RecyclerView.NO_POSITION) {
                recyclerView.smoothScrollToPosition(current + 1);
            }
        };
        Timer timer = new Timer();
        if (type.equals("events")) eventsTimer = timer; else reviewsTimer = timer;
        timer.schedule(new TimerTask() { @Override public void run() { handler.post(runnable); } }, 3000, 3500);
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (eventsTimer != null) eventsTimer.cancel();
        if (reviewsTimer != null) reviewsTimer.cancel();
    }
}
