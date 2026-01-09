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
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SpecialsActivity extends AppCompatActivity {

    private Timer chefsTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_specials);

        Toolbar toolbar = findViewById(R.id.toolbar_specials);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_specials);
        NestedScrollView nestedScrollView = findViewById(R.id.specials_scrollview);

        // Add scroll listener to change app bar color
        nestedScrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) {
                appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            } else {
                appBarLayout.setBackgroundColor(Color.TRANSPARENT);
            }
        });

        // --- Setup Sections ---
        setupSpecials(findViewById(R.id.tabs_specials), findViewById(R.id.viewpager_specials));
        setupChefs(findViewById(R.id.chefsRecyclerView));
    }

    private void setupSpecials(TabLayout tabLayout, ViewPager2 viewPager) {
        List<SpecialContentFragment> fragments = createSpecialsFragments();
        SpecialsViewPagerAdapter adapter = new SpecialsViewPagerAdapter(this, fragments);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Kitfo Special"); break;
                case 1: tab.setText("Doro Wat Delight"); break;
                case 2: tab.setText("Special Piza"); break;
                case 3: tab.setText("Shekla Tibs"); break;
                case 4: tab.setText("Shiro Stew"); break;
            }
        }).attach();
    }

    private void setupChefs(RecyclerView recyclerView) {
        SlowScrollLinearLayoutManager layoutManager = new SlowScrollLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);

        ChefAdapter adapter = new ChefAdapter(createChefList());
        recyclerView.setAdapter(adapter);
        recyclerView.scrollToPosition(Integer.MAX_VALUE / 2);

        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(recyclerView);

        startCarouselScroll(recyclerView);
    }

    private void startCarouselScroll(RecyclerView recyclerView) {
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable runnable = () -> {
            int currentPosition = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                recyclerView.smoothScrollToPosition(currentPosition + 1);
            }
        };

        chefsTimer = new Timer();
        chefsTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                handler.post(runnable);
            }
        }, 3000, 3500);
    }

    // Data Creation
    private List<SpecialContentFragment> createSpecialsFragments() {
        List<SpecialContentFragment> fragments = new ArrayList<>();
        fragments.add(SpecialContentFragment.newInstance("Kitfo Special", "Description for Kitfo...", R.drawable.hero_bg));
        fragments.add(SpecialContentFragment.newInstance("Doro Wat Delight", "Description for Doro Wat...", R.drawable.hero_bg));
        fragments.add(SpecialContentFragment.newInstance("Special Piza", "Description for Piza...", R.drawable.hero_bg));
        fragments.add(SpecialContentFragment.newInstance("Shekla Tibs", "Description for Shekla Tibs...", R.drawable.hero_bg));
        fragments.add(SpecialContentFragment.newInstance("Shiro Stew", "Description for Shiro Stew...", R.drawable.hero_bg));
        return fragments;
    }

    private List<Chef> createChefList() {
        List<Chef> chefs = new ArrayList<>();
        chefs.add(new Chef("Walter White", "Master Chef", R.drawable.hero_bg));
        chefs.add(new Chef("Sarah Johnson", "Pastry Chef", R.drawable.hero_bg));
        chefs.add(new Chef("William Anderson", "Cook", R.drawable.hero_bg));
        return chefs;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (chefsTimer != null) chefsTimer.cancel();
    }
}
