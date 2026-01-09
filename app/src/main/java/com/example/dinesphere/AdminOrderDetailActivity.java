package com.example.dinesphere;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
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

public class AdminOrderDetailActivity extends AppCompatActivity {

    private TextView tvId, tvName, tvPhone, tvAddress, tvPayment, tvTotal;
    private Button btnMarkSeen;
    private RecyclerView rvItems;
    private DatabaseReference orderRef;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private String currentUserId = ""; // To track who the order belongs to

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvId = findViewById(R.id.tvDetailOrderId);
        tvName = findViewById(R.id.tvDetailName);
        tvPhone = findViewById(R.id.tvDetailPhone);
        tvAddress = findViewById(R.id.tvDetailAddress);
        tvPayment = findViewById(R.id.tvDetailPayment);
        tvTotal = findViewById(R.id.tvDetailTotal);
        btnMarkSeen = findViewById(R.id.btnMarkSeen);
        rvItems = findViewById(R.id.rvOrderDetailItems);

        rvItems.setLayoutManager(new LinearLayoutManager(this));

        String orderId = getIntent().getStringExtra("order_id");
        if (orderId != null) {
            orderRef = FirebaseDatabase.getInstance(DB_URL).getReference("orders").child(orderId);
            loadOrderDetail();
        }

        // --- NEW: Synchronized Status Update ---
        btnMarkSeen.setOnClickListener(v -> {
            if (orderRef != null) {
                // 1. Update Admin Node
                orderRef.child("status").setValue("Seen");

                // 2. Update User's History Node
                if (!currentUserId.isEmpty()) {
                    FirebaseDatabase.getInstance(DB_URL).getReference("user_history")
                            .child(currentUserId).child(orderId).child("status").setValue("Seen")
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Order confirmed and User notified!", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                }
            }
        });
    }

    private void loadOrderDetail() {
        orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Order order = snapshot.getValue(Order.class);
                if (order != null) {
                    currentUserId = order.userId; // Save user ID for the status update
                    
                    tvId.setText("Order #" + (order.orderId != null && order.orderId.length() >= 5 ? 
                            order.orderId.substring(order.orderId.length() - 5) : order.orderId));
                    tvName.setText("Name: " + order.name);
                    tvPhone.setText("Phone: " + order.phone);
                    tvAddress.setText("Address: " + order.address);
                    tvPayment.setText("Payment: " + order.paymentMethod);
                    tvTotal.setText(String.format("Total Price: %.2f Birr", order.totalAmount));

                    if ("Seen".equals(order.status)) {
                        btnMarkSeen.setVisibility(View.GONE);
                    }

                    if (order.items != null) {
                        SummaryAdapter adapter = new SummaryAdapter(new ArrayList<>(order.items));
                        rvItems.setAdapter(adapter);
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
