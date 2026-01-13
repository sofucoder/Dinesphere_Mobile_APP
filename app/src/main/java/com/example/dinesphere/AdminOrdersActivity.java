package com.example.dinesphere;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminOrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminOrderAdapter adapter;
    private List<Order> orderList;
    private DatabaseReference databaseOrders;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        Toolbar toolbar = findViewById(R.id.toolbar_orders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Firebase
        databaseOrders = FirebaseDatabase.getInstance(DB_URL).getReference("orders");

        recyclerView = findViewById(R.id.rvAdminOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        orderList = new ArrayList<>();
        adapter = new AdminOrderAdapter(orderList);
        recyclerView.setAdapter(adapter);

        loadOrdersFromFirebase();
    }

    private void loadOrdersFromFirebase() {
        databaseOrders.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                orderList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Order order = postSnapshot.getValue(Order.class);
                    if (order != null) {
                        orderList.add(order);
                    }
                }
                Collections.reverse(orderList);
                adapter.notifyDataSetChanged();
                
                if (orderList.isEmpty()) {
                    Toast.makeText(AdminOrdersActivity.this, "No orders found in database", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // This is where your error is coming from. 
                // Log the exact error code to see why (Permission Denied, etc.)
                Log.e("FirebaseOrders", "Error: " + error.getMessage());
                Toast.makeText(AdminOrdersActivity.this, "Permission Denied: Make sure you are logged in as admin", Toast.LENGTH_LONG).show();
            }
        });
    }
}
