package com.example.dinesphere;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyInfoActivity extends AppCompatActivity {

    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_info);

        Toolbar toolbar = findViewById(R.id.toolbar_my_info);
        setSupportActionBar(toolbar);

        // --- Transparent Toolbar Scroll Effect ---
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_my_info);
        NestedScrollView scrollView = findViewById(R.id.myInfoScrollView);
        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) {
                appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            } else {
                appBarLayout.setBackgroundColor(Color.TRANSPARENT);
            }
        });

        // --- Display User Info ---
        TextView userInfoName = findViewById(R.id.userInfoName);
        TextView userInfoEmail = findViewById(R.id.userInfoEmail);
        
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String fullName = prefs.getString("user_full_name", "DineSphere User");
        userEmail = prefs.getString("user_email", "user@dinesphere.com");

        userInfoName.setText(fullName);
        userInfoEmail.setText(userEmail);

        // --- Feedback Form ---
        EditText feedbackEditText = findViewById(R.id.feedbackEditText);
        Button submitFeedbackButton = findViewById(R.id.submitFeedbackButton);

        submitFeedbackButton.setOnClickListener(v -> {
            String message = feedbackEditText.getText().toString().trim();
            if (TextUtils.isEmpty(message)) {
                Toast.makeText(this, "Please write your feedback first", Toast.LENGTH_SHORT).show();
            } else {
                sendFeedbackToCloud(message, feedbackEditText);
            }
        });

        // --- NEW: LOGOUT BUTTON LOGIC ---
        // Assuming there's a button in your layout or we add one programmatically. 
        // I will add a Logout button to the layout now.
        findViewById(R.id.logoutButton).setOnClickListener(v -> {
            // 1. Clear Local Session
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            // 2. Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            // 3. Go back to Login
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MyInfoActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // --- Bottom Navigation ---
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation_my_info);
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

    private void sendFeedbackToCloud(String message, EditText et) {
        DatabaseReference feedbackRef = FirebaseDatabase.getInstance(DB_URL).getReference("feedback");
        String feedbackId = feedbackRef.push().getKey();
        String date = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(new Date());

        Feedback feedback = new Feedback(feedbackId, userEmail, message, date);

        if (feedbackId != null) {
            feedbackRef.child(feedbackId).setValue(feedback).addOnSuccessListener(aVoid -> {
                showFancySuccessDialog();
                et.setText("");
            });
        }
    }

    private void showFancySuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_feedback_success, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialogView.findViewById(R.id.btnOkFeedback).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
