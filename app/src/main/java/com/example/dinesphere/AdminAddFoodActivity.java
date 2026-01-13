package com.example.dinesphere;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class AdminAddFoodActivity extends AppCompatActivity {

    private EditText etFoodName, etFoodPrice, etFoodDescription, etFoodImageUrl, etCookingTime;
    private AutoCompleteTextView etFoodCategory;
    private Button btnSaveFood;
    private ImageView ivSelectedFoodImage;
    private DatabaseReference databaseMenu;
    private AdminFoodAdapter adapter;
    private List<FoodItem> foodList;
    private String editingFoodId = null;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_food);

        Toolbar toolbar = findViewById(R.id.toolbar_addFood);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        databaseMenu = FirebaseDatabase.getInstance(DB_URL).getReference("menu");

        etFoodName = findViewById(R.id.etFoodName);
        etFoodPrice = findViewById(R.id.etFoodPrice);
        etFoodDescription = findViewById(R.id.etFoodDescription);
        etFoodImageUrl = findViewById(R.id.etFoodImageUrl);
        etFoodCategory = findViewById(R.id.etFoodCategory);
        etCookingTime = findViewById(R.id.etCookingTime);
        btnSaveFood = findViewById(R.id.btnSaveFood);
        ivSelectedFoodImage = findViewById(R.id.ivSelectedFoodImage);

        String[] categories = {"Breakfast", "Lunch", "Dinner", "Drinks", "Specials"};
        etFoodCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories));

        etFoodImageUrl.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                String url = s.toString().trim();
                if (!url.isEmpty() && (url.startsWith("http") || url.startsWith("data:image"))) {
                    Glide.with(AdminAddFoodActivity.this).load(url).placeholder(R.drawable.hero_bg).into(ivSelectedFoodImage);
                }
            }
        });

        RecyclerView recyclerView = findViewById(R.id.adminFoodRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        foodList = new ArrayList<>();
        adapter = new AdminFoodAdapter(foodList, food -> {
            editingFoodId = food.id;
            etFoodName.setText(food.name);
            etFoodPrice.setText(String.valueOf(food.price));
            etFoodDescription.setText(food.description);
            etFoodImageUrl.setText(food.imageUrl);
            etFoodCategory.setText(food.category, false);
            etCookingTime.setText(String.valueOf(food.cookingTime));
            btnSaveFood.setText("Update Item");
        });
        recyclerView.setAdapter(adapter);

        btnSaveFood.setOnClickListener(v -> validateAndSave());
        loadMenuFromFirebase();
    }

    private void validateAndSave() {
        String name = etFoodName.getText().toString().trim();
        String priceStr = etFoodPrice.getText().toString().trim();
        String desc = etFoodDescription.getText().toString().trim();
        String url = etFoodImageUrl.getText().toString().trim();
        String cat = etFoodCategory.getText().toString().trim();
        String timeStr = etCookingTime.getText().toString().trim();

        // --- STRONG INPUT VALIDATION ---
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(cat)) {
            Toast.makeText(this, "Fill required fields: Name, Price, Category", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!url.isEmpty() && !url.startsWith("http") && !url.startsWith("data:image")) {
            Toast.makeText(this, "Please enter a valid image link (starting with http)", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            if (price < 0) {
                Toast.makeText(this, "Price cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            int time = TextUtils.isEmpty(timeStr) ? 0 : Integer.parseInt(timeStr);
            String id = (editingFoodId != null) ? editingFoodId : databaseMenu.push().getKey();
            
            FoodItem food = new FoodItem(id, name, price, desc, url, time, cat);
            if (id != null) {
                databaseMenu.child(id).setValue(food).addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Success!", Toast.LENGTH_SHORT).show();
                    clearForm();
                });
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Price must be a number", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadMenuFromFirebase() {
        databaseMenu.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                foodList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    FoodItem food = ds.getValue(FoodItem.class);
                    if (food != null) foodList.add(food);
                }
                adapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void clearForm() {
        editingFoodId = null;
        etFoodName.setText(""); etFoodPrice.setText(""); etFoodDescription.setText("");
        etFoodImageUrl.setText(""); etFoodCategory.setText("", false); etCookingTime.setText("");
        ivSelectedFoodImage.setImageResource(R.drawable.hero_bg);
        btnSaveFood.setText("Save Item");
    }
}
