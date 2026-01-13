package com.example.dinesphere;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private final String ADMIN_EMAIL = "dinesphere1@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        // Security Check
        if (user == null || !ADMIN_EMAIL.equalsIgnoreCase(user.getEmail())) {
            Toast.makeText(this, "ACCESS DENIED", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Manage Food
        findViewById(R.id.card_manage_food).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminAddFoodActivity.class));
        });

        // View Orders
        findViewById(R.id.card_view_orders).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminOrdersActivity.class));
        });

        // Manage Tables
        findViewById(R.id.card_manage_tables).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminManageTablesActivity.class));
        });

        // NEW: Manage Marketing (Events, Chefs, etc.)
        findViewById(R.id.card_manage_marketing).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminManageMarketingActivity.class));
        });

        // Customer Feedback
        findViewById(R.id.card_customer_feedback).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminFeedbackActivity.class));
        });

        // Exit
        findViewById(R.id.card_admin_logout).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish(); 
        });
    }
}
