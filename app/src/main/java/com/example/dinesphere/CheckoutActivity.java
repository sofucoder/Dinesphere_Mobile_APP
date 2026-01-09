package com.example.dinesphere;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CheckoutActivity extends AppCompatActivity {

    private AutoCompleteTextView paymentMethodSpinner;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Toolbar toolbar = findViewById(R.id.toolbar_checkout);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_checkout);
        NestedScrollView scrollView = findViewById(R.id.checkoutScrollView);

        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) {
                appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            } else {
                appBarLayout.setBackgroundColor(Color.TRANSPARENT);
            }
        });

        String checkoutType = getIntent().getStringExtra("checkout_type");
        double totalAmount = 0;
        List<CartItem> itemsToPay = new ArrayList<>();

        if (checkoutType != null) {
            switch (checkoutType) {
                case "Pay for Dine-in":
                    totalAmount = Cart.getInstance().getTotalPrice("Dine-in");
                    itemsToPay = Cart.getInstance().getItems().stream().filter(i -> "Dine-in".equals(i.getOrderType())).collect(Collectors.toList());
                    break;
                case "Pay for Delivery":
                    totalAmount = Cart.getInstance().getTotalPrice("Delivery");
                    itemsToPay = Cart.getInstance().getItems().stream().filter(i -> "Delivery".equals(i.getOrderType())).collect(Collectors.toList());
                    break;
            }
        }

        TextView totalAmountTextView = findViewById(R.id.totalAmountTextView);
        totalAmountTextView.setText(String.format("Total Amount: %.2f Birr", totalAmount));

        paymentMethodSpinner = findViewById(R.id.paymentMethodSpinner);
        String[] paymentMethods = new String[]{"Credit Card", "PayPal", "Cash on Delivery"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.dropdown_item, paymentMethods);
        paymentMethodSpinner.setAdapter(adapter);

        final List<CartItem> finalItemsToPay = itemsToPay;
        final double finalTotal = totalAmount;
        
        Button paymentButton = findViewById(R.id.paymentButton);
        paymentButton.setOnClickListener(v -> {
            String selectedPaymentMethod = paymentMethodSpinner.getText().toString();
            if (TextUtils.isEmpty(selectedPaymentMethod)) {
                showPaymentRequiredDialog();
            } else {
                saveOrderToFirebase(finalItemsToPay, finalTotal, selectedPaymentMethod, checkoutType);
            }
        });
    }

    private void saveOrderToFirebase(List<CartItem> items, double total, String method, String type) {
        DatabaseReference db = FirebaseDatabase.getInstance(DB_URL).getReference();
        String orderId = db.child("orders").push().getKey();

        // Get user identifier from preferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String userId = prefs.getString("user_full_name", "GuestUser");
        String name = userId;
        String phone = "N/A";
        String address = "Cafe Table";
        
        if (type.contains("Delivery")) {
            DeliveryDetails details = DeliveryDetails.getInstance();
            name = details.getName();
            phone = details.getPhone();
            address = details.getFullAddress();
            userId = phone; // Use phone as the primary history ID for delivery
        }

        String date = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(new Date());

        Order newOrder = new Order(orderId, userId, name, phone, address, method, total, date, "Not Seen", type, items);

        if (orderId != null) {
            // Save to Admin and User folder simultaneously
            db.child("orders").child(orderId).setValue(newOrder);
            db.child("user_history").child(userId).child(orderId).setValue(newOrder)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order Placed!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, PaymentSummaryActivity.class));
                    Cart.getInstance().clearCart(type);
                    finish();
                });
        }
    }

    private void showPaymentRequiredDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_payment_required, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialogView.findViewById(R.id.btnOkPayment).setOnClickListener(v_ -> dialog.dismiss());
        dialog.show();
    }
}
