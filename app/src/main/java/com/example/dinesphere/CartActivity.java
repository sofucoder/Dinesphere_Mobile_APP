package com.example.dinesphere;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;

import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemChangeListener {

    private RecyclerView recyclerViewCart;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItems;
    private TextView textViewTotal;
    private Button buttonCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar toolbar = findViewById(R.id.toolbar_cart);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout_cart);

        recyclerViewCart = findViewById(R.id.recyclerViewCart);
        textViewTotal = findViewById(R.id.textViewTotal);
        buttonCheckout = findViewById(R.id.buttonCheckout);

        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));

        recyclerViewCart.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (recyclerView.computeVerticalScrollOffset() > 0) {
                    appBarLayout.setBackgroundColor(getResources().getColor(R.color.brand_gold));
                } else {
                    appBarLayout.setBackgroundColor(Color.TRANSPARENT);
                }
            }
        });

        cartItems = Cart.getInstance().getItems();
        cartAdapter = new CartAdapter(cartItems, this);
        recyclerViewCart.setAdapter(cartAdapter);

        updateTotal();

        buttonCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(CartActivity.this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            showCheckoutOptions();
        });
    }

    private void showCheckoutOptions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_checkout_options, null);
        builder.setView(dialogView);
        
        final AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.btnPayDineIn).setOnClickListener(v -> {
            if (Cart.getInstance().getTotalPrice("Dine-in") > 0) {
                openCheckout("Pay for Dine-in");
                dialog.dismiss();
            } else {
                showNoItemsDialog("Dine-in");
            }
        });
        dialogView.findViewById(R.id.btnPayDelivery).setOnClickListener(v -> {
            if (Cart.getInstance().getTotalPrice("Delivery") > 0) {
                openCheckout("Pay for Delivery");
                dialog.dismiss();
            } else {
                showNoItemsDialog("Delivery");
            }
        });

        dialog.show();
    }

    private void openCheckout(String checkoutType) {
        Intent intent = new Intent(this, CheckoutActivity.class);
        intent.putExtra("checkout_type", checkoutType);
        startActivity(intent);
    }

    private void showNoItemsDialog(String itemType) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_no_items, null);
        builder.setView(dialogView);
        
        final AlertDialog dialog = builder.create();

        TextView message = dialogView.findViewById(R.id.noItemsMessage);
        message.setText("There are no " + itemType.toLowerCase() + " items in your cart.");

        dialogView.findViewById(R.id.btnOkNoItems).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void updateTotal() {
        double total = Cart.getInstance().getTotalPrice();
        textViewTotal.setText(String.format("Total: %.2f Birr", total));
    }

    @Override
    public void onCartItemChanged() {
        updateTotal();
    }
}
