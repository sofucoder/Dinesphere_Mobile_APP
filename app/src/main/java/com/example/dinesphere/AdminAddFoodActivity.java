package com.example.dinesphere;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class AdminAddFoodActivity extends AppCompatActivity {

    private EditText etFoodName, etFoodPrice, etFoodDescription, etFoodImageUrl, etCookingTime;
    private Button btnSaveFood;
    private ImageView ivSelectedFoodImage;
    private DatabaseReference databaseMenu;
    private RecyclerView recyclerView;
    private AdminFoodAdapter adapter;
    private List<FoodItem> foodList;
    private String editingFoodId = null;

    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // --- CRITICAL FIX: Ensure Firebase is started ---
        FirebaseApp.initializeApp(this);
        
        setContentView(R.layout.activity_admin_add_food);

        Toolbar toolbar = findViewById(R.id.toolbar_addFood);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Firebase
        databaseMenu = FirebaseDatabase.getInstance(DB_URL).getReference("menu");

        etFoodName = findViewById(R.id.etFoodName);
        etFoodPrice = findViewById(R.id.etFoodPrice);
        etFoodDescription = findViewById(R.id.etFoodDescription);
        etFoodImageUrl = findViewById(R.id.etFoodImageUrl);
        etCookingTime = findViewById(R.id.etCookingTime);
        btnSaveFood = findViewById(R.id.btnSaveFood);
        ivSelectedFoodImage = findViewById(R.id.ivSelectedFoodImage);

        etFoodImageUrl.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String url = s.toString().trim();
                if (!url.isEmpty()) {
                    Glide.with(AdminAddFoodActivity.this)
                            .load(url)
                            .placeholder(R.drawable.hero_bg)
                            .error(R.drawable.hero_bg)
                            .into(ivSelectedFoodImage);
                }
            }
        });

        recyclerView = findViewById(R.id.adminFoodRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setNestedScrollingEnabled(false);
        foodList = new ArrayList<>();
        adapter = new AdminFoodAdapter(foodList, food -> {
            editingFoodId = food.id;
            etFoodName.setText(food.name);
            etFoodPrice.setText(String.valueOf(food.price));
            etFoodDescription.setText(food.description);
            etFoodImageUrl.setText(food.imageUrl);
            etCookingTime.setText(String.valueOf(food.cookingTime));
            btnSaveFood.setText("Update Item");
            findViewById(R.id.adminScrollView).scrollTo(0, 0);
        });
        recyclerView.setAdapter(adapter);

        btnSaveFood.setOnClickListener(v -> saveFoodToCloud());

        loadMenuFromFirebase();
    }

    private void loadMenuFromFirebase() {
        databaseMenu.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                foodList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    FoodItem food = postSnapshot.getValue(FoodItem.class);
                    if (food != null) foodList.add(food);
                }
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void saveFoodToCloud() {
        String name = etFoodName.getText().toString().trim();
        String priceStr = etFoodPrice.getText().toString().trim();
        String description = etFoodDescription.getText().toString().trim();
        String url = etFoodImageUrl.getText().toString().trim();
        String timeStr = etCookingTime.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(description) || TextUtils.isEmpty(url)) {
            Toast.makeText(this, "Fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int cookingTime = TextUtils.isEmpty(timeStr) ? 0 : Integer.parseInt(timeStr);

            String id = (editingFoodId != null) ? editingFoodId : databaseMenu.push().getKey();
            FoodItem food = new FoodItem(id, name, price, description, url, cookingTime);

            if (id != null) {
                databaseMenu.child(id).setValue(food).addOnSuccessListener(aVoid -> {
                    Toast.makeText(AdminAddFoodActivity.this, "SUCCESS!", Toast.LENGTH_SHORT).show();
                    clearForm();
                }).addOnFailureListener(e -> Toast.makeText(AdminAddFoodActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Format error", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editingFoodId = null;
        etFoodName.setText("");
        etFoodPrice.setText("");
        etFoodDescription.setText("");
        etFoodImageUrl.setText("");
        etCookingTime.setText("");
        ivSelectedFoodImage.setImageResource(R.drawable.hero_bg);
        btnSaveFood.setText("Save Item");
    }
}
