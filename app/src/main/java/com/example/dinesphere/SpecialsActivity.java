package com.example.dinesphere;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SpecialsActivity extends AppCompatActivity {

    private Timer chefsTimer;
    private List<Chef> chefList = new ArrayList<>();
    private ChefAdapter chefAdapter;
    private List<FoodItem> specialsList = new ArrayList<>();
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_specials);

        Toolbar toolbar = findViewById(R.id.toolbar_specials);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_specials);
        NestedScrollView nestedScrollView = findViewById(R.id.specials_scrollview);

        nestedScrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            else appBarLayout.setBackgroundColor(Color.TRANSPARENT);
        });

        // Setup Chefs
        RecyclerView chefsRv = findViewById(R.id.chefsRecyclerView);
        SlowScrollLinearLayoutManager layoutManager = new SlowScrollLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        chefsRv.setLayoutManager(layoutManager);
        chefAdapter = new ChefAdapter(chefList);
        chefsRv.setAdapter(chefAdapter);
        new LinearSnapHelper().attachToRecyclerView(chefsRv);
        startChefAutoScroll(chefsRv);

        loadCloudContent();
    }

    private void loadCloudContent() {
        DatabaseReference db = FirebaseDatabase.getInstance(DB_URL).getReference();

        // 1. Fetch Dynamic Chefs
        db.child("chefs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                chefList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Chef chef = ds.getValue(Chef.class);
                    if (chef != null) chefList.add(chef);
                }
                chefAdapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 2. Fetch "Today's Specials" from the new dynamic folder
        db.child("marketing_specials").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                specialsList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    FoodItem item = ds.getValue(FoodItem.class);
                    if (item != null) {
                        specialsList.add(item);
                    }
                }
                setupSpecialsViewPager();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupSpecialsViewPager() {
        if (specialsList.isEmpty()) return;

        TabLayout tabLayout = findViewById(R.id.tabs_specials);
        ViewPager2 viewPager = findViewById(R.id.viewpager_specials);

        List<SpecialContentFragment> fragments = new ArrayList<>();
        for (FoodItem item : specialsList) {
            fragments.add(SpecialContentFragment.newInstance(item.name, item.description, item.imageUrl));
        }

        SpecialsViewPagerAdapter adapter = new SpecialsViewPagerAdapter(this, fragments);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position < specialsList.size()) {
                tab.setText(specialsList.get(position).name);
            }
        }).attach();
    }

    private void startChefAutoScroll(RecyclerView rv) {
        if (chefsTimer != null) chefsTimer.cancel();
        chefsTimer = new Timer();
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        chefsTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                handler.post(() -> {
                    int current = ((LinearLayoutManager) rv.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
                    if (current != RecyclerView.NO_POSITION) rv.smoothScrollToPosition(current + 1);
                });
            }
        }, 3000, 4000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (chefsTimer != null) chefsTimer.cancel();
    }
}
