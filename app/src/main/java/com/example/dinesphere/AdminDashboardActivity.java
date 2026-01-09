package com.example.dinesphere;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Manage Food Card
        findViewById(R.id.card_manage_food).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminAddFoodActivity.class));
        });

        // View Orders Card
        findViewById(R.id.card_view_orders).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminOrdersActivity.class));
        });

        // Manage Tables Card
        findViewById(R.id.card_manage_tables).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminManageTablesActivity.class));
        });

        // Customer Feedback Card
        findViewById(R.id.card_customer_feedback).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminFeedbackActivity.class));
        });

        // --- IMPROVED: Exit directly to Home Screen ---
        findViewById(R.id.card_admin_logout).setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, MainActivity.class);
            // This flag clears the history so you can't click "back" to go into Admin again without the PIN
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); 
        });
    }
}
