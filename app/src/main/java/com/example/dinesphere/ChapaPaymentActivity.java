package com.example.dinesphere;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ChapaPaymentActivity extends AppCompatActivity {

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chapa_payment);

        webView = findViewById(R.id.chapaWebView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true); // Required for modern payment sites

        String paymentUrl = getIntent().getStringExtra("payment_url");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                Log.d("ChapaURL", "Navigating to: " + url);

                // --- SMART SUCCESS DETECTION ---
                // Chapa redirects to these URLs on a successful transaction
                if (url.contains("checkout/test-payment-receipt") || 
                    url.contains("chapa.co/success") || 
                    url.contains("status=success")) {
                    
                    Toast.makeText(ChapaPaymentActivity.this, "Payment Successful!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                    return true;
                }
                return false;
            }
        });

        if (paymentUrl != null) {
            webView.loadUrl(paymentUrl);
        } else {
            Toast.makeText(this, "Invalid Payment URL", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
