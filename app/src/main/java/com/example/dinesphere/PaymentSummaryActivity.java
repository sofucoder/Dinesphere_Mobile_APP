package com.example.dinesphere;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PaymentSummaryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserOrderAdapter adapter;
    private List<Order> orderHistory;
    private DatabaseReference historyRef;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_summary);

        Toolbar toolbar = findViewById(R.id.toolbar_summary);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.rvOrderHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        orderHistory = new ArrayList<>();
        adapter = new UserOrderAdapter(orderHistory);
        recyclerView.setAdapter(adapter);

        // Get unique ID for history (Phone number preferred)
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String userId = prefs.getString("user_full_name", "GuestUser");

        // POINT TO PRIVATE HISTORY
        historyRef = FirebaseDatabase.getInstance(DB_URL).getReference("user_history").child(userId);

        loadOrderHistory();

        // --- Bottom Navigation ---
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation_summary);
        bottomNav.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);
        bottomNav.setSelectedItemId(R.id.nav_summary);
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_summary) return true;
            if (itemId == R.id.nav_home) { startActivity(new Intent(this, MainActivity.class)); return true; }
            if (itemId == R.id.nav_cart) { startActivity(new Intent(this, CartActivity.class)); return true; }
            if (itemId == R.id.nav_delivery) { startActivity(new Intent(this, DeliveryActivity.class)); return true; }
            if (itemId == R.id.nav_info) { startActivity(new Intent(this, MyInfoActivity.class)); return true; }
            return false;
        });
    }

    private void loadOrderHistory() {
        historyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                orderHistory.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Order order = postSnapshot.getValue(Order.class);
                    if (order != null) orderHistory.add(order);
                }
                Collections.reverse(orderHistory);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
