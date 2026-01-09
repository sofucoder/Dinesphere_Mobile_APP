package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartItems;
    private OnCartItemChangeListener onCartItemChangeListener;

    public interface OnCartItemChangeListener {
        void onCartItemChanged();
    }

    public CartAdapter(List<CartItem> cartItems, OnCartItemChangeListener onCartItemChangeListener) {
        this.cartItems = cartItems;
        this.onCartItemChangeListener = onCartItemChangeListener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cart_item_layout, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        final CartItem cartItem = cartItems.get(position);
        holder.foodName.setText(cartItem.getFood().getName());
        holder.foodPrice.setText(String.format("%.2f Birr", cartItem.getFood().getPrice()));
        holder.quantity.setText(String.valueOf(cartItem.getQuantity()));
        holder.totalPrice.setText(String.format("%.2f Birr", cartItem.getFood().getPrice() * cartItem.getQuantity()));
        holder.orderType.setText(cartItem.getOrderType());

        holder.updateButton.setOnClickListener(v -> {
            int newQuantity = Integer.parseInt(holder.quantity.getText().toString());
            cartItem.setQuantity(newQuantity);
            notifyItemChanged(position);
            if (onCartItemChangeListener != null) {
                onCartItemChangeListener.onCartItemChanged();
            }
        });

        holder.removeButton.setOnClickListener(v -> {
            cartItems.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
            if (onCartItemChangeListener != null) {
                onCartItemChangeListener.onCartItemChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView foodName, foodPrice, totalPrice, orderType;
        EditText quantity;
        Button updateButton, removeButton;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            foodName = itemView.findViewById(R.id.foodNameTextView);
            foodPrice = itemView.findViewById(R.id.foodPriceTextView);
            quantity = itemView.findViewById(R.id.quantityEditText);
            totalPrice = itemView.findViewById(R.id.totalPriceTextView);
            orderType = itemView.findViewById(R.id.orderTypeTextView);
            updateButton = itemView.findViewById(R.id.updateButton);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }
}
