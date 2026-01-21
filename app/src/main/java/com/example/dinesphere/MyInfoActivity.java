package com.example.dinesphere;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyInfoActivity extends AppCompatActivity {

    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private final String ADMIN_EMAIL = "dinesphere1@gmail.com";
    private String userEmail, userId;
    private String cloudAdminPin = "";
    private TextView tvLoginHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_info);

        Toolbar toolbar = findViewById(R.id.toolbar_my_info);
        setSupportActionBar(toolbar);

        userId = FirebaseAuth.getInstance().getUid();
        fetchAdminPin();

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_my_info);
        NestedScrollView scrollView = findViewById(R.id.myInfoScrollView);
        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            else appBarLayout.setBackgroundColor(Color.TRANSPARENT);
        });

        TextView userInfoName = findViewById(R.id.userInfoName);
        TextView userInfoEmail = findViewById(R.id.userInfoEmail);
        tvLoginHistory = findViewById(R.id.tvLoginHistory);
        
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String fullName = prefs.getString("user_full_name", "DineSphere User");
        userEmail = prefs.getString("user_email", "user@dinesphere.com");

        userInfoName.setText(fullName);
        userInfoEmail.setText(userEmail);

        // --- FETCH SECURITY LOGS ---
        loadSecurityLogs();

        Button btnAdminShortcut = findViewById(R.id.btnAdminShortcut);
        if (ADMIN_EMAIL.equalsIgnoreCase(userEmail)) {
            btnAdminShortcut.setVisibility(View.VISIBLE);
            btnAdminShortcut.setOnClickListener(v -> showAdminPinDialog());
        }

        EditText feedbackEditText = findViewById(R.id.feedbackEditText);
        findViewById(R.id.submitFeedbackButton).setOnClickListener(v -> {
            String message = feedbackEditText.getText().toString().trim();
            if (!TextUtils.isEmpty(message)) sendFeedbackToCloud(message, feedbackEditText);
        });

        findViewById(R.id.logoutButton).setOnClickListener(v -> {
            getSharedPreferences("user_prefs", MODE_PRIVATE).edit().clear().apply();
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // --- UNIFIED BOTTOM NAV ---
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation_my_info);
        bottomNav.setItemActiveIndicatorEnabled(true);
        bottomNav.setItemActiveIndicatorColor(ColorStateList.valueOf(getResources().getColor(R.color.brand_gold)));
        bottomNav.setItemIconTintList(getResources().getColorStateList(R.color.bottom_nav_item_color)); 
        bottomNav.setItemTextColor(getResources().getColorStateList(R.color.bottom_nav_text_color));
        bottomNav.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);
        bottomNav.setSelectedItemId(R.id.nav_info);

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_info) return true;
            if (itemId == R.id.nav_home) { startActivity(new Intent(this, MainActivity.class)); return true; }
            if (itemId == R.id.nav_cart) { startActivity(new Intent(this, CartActivity.class)); return true; }
            if (itemId == R.id.nav_delivery) { startActivity(new Intent(this, DeliveryActivity.class)); return true; }
            if (itemId == R.id.nav_summary) { startActivity(new Intent(this, PaymentSummaryActivity.class)); return true; }
            return false;
        });
    }

    private void loadSecurityLogs() {
        if (userId == null) return;
        DatabaseReference logRef = FirebaseDatabase.getInstance(DB_URL).getReference("security_logs").child(userId);
        
        // Fetch last 5 login attempts
        logRef.limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder history = new StringBuilder();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String device = ds.child("device").getValue(String.class);
                    Long time = ds.child("time").getValue(Long.class);
                    if (device != null && time != null) {
                        String dateStr = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(new Date(time));
                        history.insert(0, "• " + device + "\n  " + dateStr + "\n\n");
                    }
                }
                if (history.length() == 0) tvLoginHistory.setText("No recent activity recorded.");
                else tvLoginHistory.setText(history.toString());
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchAdminPin() {
        FirebaseDatabase.getInstance(DB_URL).getReference("admin_pin").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) { if (snapshot.exists()) cloudAdminPin = snapshot.getValue().toString(); }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showAdminPinDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_admin_login, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialogView.findViewById(R.id.btnVerifyPin).setOnClickListener(v -> {
            if (cloudAdminPin.equals(((EditText)dialogView.findViewById(R.id.adminPinEditText)).getText().toString())) {
                dialog.dismiss();
                startActivity(new Intent(this, AdminDashboardActivity.class));
            } else Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
        });
        dialog.show();
    }

    private void sendFeedbackToCloud(String message, EditText et) {
        DatabaseReference feedbackRef = FirebaseDatabase.getInstance(DB_URL).getReference("feedback");
        String id = feedbackRef.push().getKey();
        String date = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(new Date());
        if (id != null) feedbackRef.child(id).setValue(new Feedback(id, userEmail, message, date)).addOnSuccessListener(aVoid -> { showFancySuccessDialog(); et.setText(""); });
    }

    private void showFancySuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_feedback_success, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialogView.findViewById(R.id.btnOkFeedback).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
