package com.example.dinesphere;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CheckoutActivity extends AppCompatActivity {

    private AutoCompleteTextView paymentMethodSpinner;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;
    private static final int CHAPA_REQUEST_CODE = 1001;
    
    // --- UPDATED: Using your provided Chapa Test Secret Key ---
    private final String CHAPA_SECRET_KEY = "CHASECK_TEST-jOuQAatdlr93SctyoNBYaUlA04xnxGgw"; 

    private List<CartItem> pendingItems;
    private double pendingTotal;
    private String pendingMethod, pendingType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        mAuth = FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Initializing Transaction...");
        progressDialog.setCancelable(false);

        Toolbar toolbar = findViewById(R.id.toolbar_checkout);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_checkout);
        NestedScrollView scrollView = findViewById(R.id.checkoutScrollView);

        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > 0) appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
            else appBarLayout.setBackgroundColor(Color.TRANSPARENT);
        });

        String checkoutType = getIntent().getStringExtra("checkout_type");
        double totalAmount = 0;
        List<CartItem> itemsToPay = new ArrayList<>();

        if (checkoutType != null) {
            if (checkoutType.equals("Pay for Dine-in")) {
                totalAmount = Cart.getInstance().getTotalPrice("Dine-in");
                itemsToPay = Cart.getInstance().getItems().stream().filter(i -> "Dine-in".equals(i.getOrderType())).collect(Collectors.toList());
            } else {
                totalAmount = Cart.getInstance().getTotalPrice("Delivery");
                itemsToPay = Cart.getInstance().getItems().stream().filter(i -> "Delivery".equals(i.getOrderType())).collect(Collectors.toList());
            }
        }

        TextView totalAmountTextView = findViewById(R.id.totalAmountTextView);
        totalAmountTextView.setText(String.format("Total Amount: %.2f Birr", totalAmount));

        paymentMethodSpinner = findViewById(R.id.paymentMethodSpinner);
        String[] paymentMethods = new String[]{"Digital Payment (Chapa)", "Cash on Delivery"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.dropdown_item, paymentMethods);
        paymentMethodSpinner.setAdapter(adapter);

        pendingItems = itemsToPay;
        pendingTotal = totalAmount;
        pendingType = checkoutType;
        
        Button paymentButton = findViewById(R.id.paymentButton);
        paymentButton.setOnClickListener(v -> {
            pendingMethod = paymentMethodSpinner.getText().toString();
            if (TextUtils.isEmpty(pendingMethod)) {
                showPaymentRequiredDialog();
            } else if (pendingMethod.contains("Chapa")) {
                initiateChapaPayment(pendingTotal);
            } else {
                saveOrderToFirebase(pendingItems, pendingTotal, pendingMethod, pendingType);
            }
        });
    }

    private void initiateChapaPayment(double amount) {
        progressDialog.show();
        OkHttpClient client = new OkHttpClient();
        String txRef = "DINE-" + UUID.randomUUID().toString().substring(0, 8);

        JSONObject json = new JSONObject();
        try {
            json.put("amount", String.valueOf(amount));
            json.put("currency", "ETB");
            json.put("email", mAuth.getCurrentUser().getEmail());
            json.put("tx_ref", txRef);
            json.put("callback_url", "https://chapa.co");
            json.put("return_url", "https://chapa.co/success");
        } catch (Exception e) { e.printStackTrace(); }

        RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url("https://api.chapa.co/v1/transaction/initialize")
                .addHeader("Authorization", "Bearer " + CHAPA_SECRET_KEY)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(CheckoutActivity.this, "Network Error: Check internet", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                runOnUiThread(() -> progressDialog.dismiss());
                String responseData = response.body().string();
                Log.d("ChapaResponse", responseData);

                if (response.isSuccessful()) {
                    try {
                        JSONObject jsonRes = new JSONObject(responseData);
                        String paymentUrl = jsonRes.getJSONObject("data").getString("checkout_url");
                        
                        Intent intent = new Intent(CheckoutActivity.this, ChapaPaymentActivity.class);
                        intent.putExtra("payment_url", paymentUrl);
                        startActivityForResult(intent, CHAPA_REQUEST_CODE);
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(CheckoutActivity.this, "Data Error", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(CheckoutActivity.this, "Chapa: " + response.message(), Toast.LENGTH_LONG).show());
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CHAPA_REQUEST_CODE && resultCode == RESULT_OK) {
            saveOrderToFirebase(pendingItems, pendingTotal, "Chapa (Paid)", pendingType);
        }
    }

    private void saveOrderToFirebase(List<CartItem> items, double total, String method, String type) {
        DatabaseReference db = FirebaseDatabase.getInstance(DB_URL).getReference();
        String orderId = db.child("orders").push().getKey();
        String firebaseUid = mAuth.getCurrentUser().getUid();
        
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String name = prefs.getString("user_full_name", "Customer");
        String phone = "N/A";
        String address = "Cafe Table";
        
        if (type.contains("Delivery")) {
            DeliveryDetails details = DeliveryDetails.getInstance();
            name = details.getName(); phone = details.getPhone(); address = details.getFullAddress();
        }

        String date = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(new Date());
        Order newOrder = new Order(orderId, firebaseUid, name, phone, address, method, total, date, "Preparing your food...", type, items);

        if (orderId != null) {
            db.child("orders").child(orderId).setValue(newOrder);
            db.child("user_history").child(firebaseUid).child(orderId).setValue(newOrder)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(this, PaymentSummaryActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    Cart.getInstance().clearCart(type);
                    finish();
                });
        }
    }

    private void showPaymentRequiredDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_payment_required, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialogView.findViewById(R.id.btnOkPayment).setOnClickListener(v_ -> dialog.dismiss());
        dialog.show();
    }
}
