package com.example.dinesphere;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DeliveryActivity extends AppCompatActivity implements FoodAdapter.DeliveryInfoValidator {

    private EditText nameEditText, phoneEditText, addressEditText, cityEditText, postalCodeEditText;
    private RecyclerView deliveryMenuRecyclerView;
    private FoodAdapter foodAdapter;
    private List<FoodItem> foodList;
    private DatabaseReference databaseMenu;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery);

        Toolbar toolbar = findViewById(R.id.toolbar_delivery);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // --- FANCY: Transparent Toolbar ---
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_delivery);
        appBarLayout.setBackgroundColor(android.graphics.Color.TRANSPARENT);

        nameEditText = findViewById(R.id.nameEditText_delivery);
        phoneEditText = findViewById(R.id.phoneEditText_delivery);
        addressEditText = findViewById(R.id.addressEditText_delivery);
        cityEditText = findViewById(R.id.cityEditText_delivery);
        postalCodeEditText = findViewById(R.id.postalCodeEditText_delivery);

        databaseMenu = FirebaseDatabase.getInstance(DB_URL).getReference("menu");

        deliveryMenuRecyclerView = findViewById(R.id.deliveryMenuRecyclerView);
        deliveryMenuRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        foodList = new ArrayList<>();
        foodAdapter = new FoodAdapter(foodList, "Delivery", this);
        deliveryMenuRecyclerView.setAdapter(foodAdapter);

        // Scroll listener for transparent effect
        NestedScrollView scrollView = findViewById(R.id.deliveryScrollView);
        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) {
                appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            } else {
                appBarLayout.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            }
        });

        loadMenuFromCloud();
    }

    private void loadMenuFromCloud() {
        databaseMenu.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                foodList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    FoodItem food = postSnapshot.getValue(FoodItem.class);
                    if (food != null) foodList.add(food);
                }
                foodAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DeliveryActivity.this, "Cloud Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean isDeliveryInfoValid() {
        String name = nameEditText.getText().toString();
        String phone = phoneEditText.getText().toString();
        String address = addressEditText.getText().toString();
        String city = cityEditText.getText().toString();
        String postalCode = postalCodeEditText.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(address) || TextUtils.isEmpty(city) || TextUtils.isEmpty(postalCode)) {
            return false;
        }
        
        DeliveryDetails.getInstance().setName(name);
        DeliveryDetails.getInstance().setPhone(phone);
        DeliveryDetails.getInstance().setAddress(address);
        DeliveryDetails.getInstance().setCity(city);
        DeliveryDetails.getInstance().setPostalCode(postalCode);
        
        return true;
    }
}
