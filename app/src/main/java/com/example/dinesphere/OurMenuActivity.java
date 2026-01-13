package com.example.dinesphere;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.chip.Chip;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class OurMenuActivity extends AppCompatActivity {

    private RecyclerView menuRecyclerView;
    private FoodAdapter foodAdapter;
    private List<FoodItem> fullFoodList = new ArrayList<>();
    private List<FoodItem> filteredList = new ArrayList<>();
    private DatabaseReference databaseMenu;
    private EditText etSearch;
    private LinearLayout categoryContainer; 
    private String currentCategory = "All";
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_our_menu);

        Toolbar toolbar = findViewById(R.id.toolbar_menu);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_menu);
        appBarLayout.setBackgroundColor(Color.TRANSPARENT);

        databaseMenu = FirebaseDatabase.getInstance(DB_URL).getReference("menu");

        etSearch = findViewById(R.id.etMenuSearch);
        categoryContainer = findViewById(R.id.categoryContainer); // FIXED: Corrected ID lookup
        menuRecyclerView = findViewById(R.id.menuRecyclerView);
        menuRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        foodAdapter = new FoodAdapter(filteredList, "Dine-in", null);
        menuRecyclerView.setAdapter(foodAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { filterData(); }
        });

        setupCategoryClick(findViewById(R.id.chipAll), "All");
        setupCategoryClick(findViewById(R.id.chipBreakfast), "Breakfast");
        setupCategoryClick(findViewById(R.id.chipLunch), "Lunch");
        setupCategoryClick(findViewById(R.id.chipDinner), "Dinner");
        setupCategoryClick(findViewById(R.id.chipDrinks), "Drinks");

        loadMenuFromCloud();
    }

    private void setupCategoryClick(View v, String category) {
        if (v instanceof Chip) {
            Chip chip = (Chip) v;
            chip.setOnClickListener(view -> {
                currentCategory = category;
                updateChipStyles(chip.getId());
                filterData();
            });
        }
    }

    private void updateChipStyles(int selectedId) {
        if (categoryContainer == null) return;
        for (int i = 0; i < categoryContainer.getChildCount(); i++) {
            View v = categoryContainer.getChildAt(i);
            if (v instanceof Chip) {
                Chip chip = (Chip) v;
                if (chip.getId() == selectedId) {
                    chip.setChipBackgroundColorResource(R.color.brand_gold);
                    chip.setTextColor(Color.BLACK);
                    chip.setTypeface(null, Typeface.BOLD);
                } else {
                    chip.setChipBackgroundColorResource(android.R.color.transparent);
                    chip.setTextColor(Color.WHITE);
                    chip.setTypeface(null, Typeface.NORMAL);
                }
            }
        }
    }

    private void filterData() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        filteredList.clear();

        for (FoodItem item : fullFoodList) {
            boolean matchesCategory = currentCategory.equals("All") || 
                                      (item.category != null && item.category.equalsIgnoreCase(currentCategory));
            boolean matchesSearch = query.isEmpty() || 
                                    (item.name != null && item.name.toLowerCase().contains(query));

            if (matchesCategory && matchesSearch) {
                filteredList.add(item);
            }
        }
        foodAdapter.notifyDataSetChanged();
    }

    private void loadMenuFromCloud() {
        databaseMenu.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                fullFoodList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    FoodItem food = ds.getValue(FoodItem.class);
                    if (food != null) fullFoodList.add(food);
                }
                updateChipStyles(R.id.chipAll);
                filterData();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(this, CartActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
