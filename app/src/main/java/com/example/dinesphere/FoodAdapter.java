package com.example.dinesphere;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private final List<FoodItem> foodList;
    private final String orderType;
    private final DeliveryInfoValidator validator;

    public interface DeliveryInfoValidator {
        boolean isDeliveryInfoValid();
    }

    public FoodAdapter(List<FoodItem> foodList, String orderType, DeliveryInfoValidator validator) {
        this.foodList = foodList;
        this.orderType = orderType;
        this.validator = validator;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.detailed_food_item, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        FoodItem food = foodList.get(position);
        if (food == null) return;

        holder.foodName.setText(food.name);
        holder.foodPrice.setText(String.format("%.2f Birr", food.price));
        holder.foodDescription.setText(food.description);
        holder.tvCookingTime.setText(food.cookingTime + " min");

        String imgUrl = food.imageUrl;
        
        // --- PRIORITY IMAGE LOADING ---
        if (imgUrl != null && !imgUrl.trim().isEmpty()) {
            if (imgUrl.startsWith("data:image")) {
                try {
                    String base64Image = imgUrl.split(",")[1];
                    byte[] decodedString = Base64.decode(base64Image, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    holder.foodImageView.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    holder.foodImageView.setImageResource(R.drawable.hero_bg);
                }
            } else {
                // Load from URL with NO CACHE to ensure fresh images
                Glide.with(holder.itemView.getContext())
                        .load(imgUrl.trim())
                        .placeholder(R.drawable.hero_bg)
                        .error(R.drawable.hero_bg)
                        .centerCrop()
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .into(holder.foodImageView);
            }
        } else {
            // ONLY if URL is empty, show hero_bg
            holder.foodImageView.setImageResource(R.drawable.hero_bg);
        }

        holder.addToCartButton.setOnClickListener(v -> {
            if (validator != null && !validator.isDeliveryInfoValid()) {
                showInfoRequiredDialog(v.getContext());
                return;
            }

            Food legacyFood = new Food(food.name, food.price, R.drawable.hero_bg, food.description);
            Cart.getInstance().addItem(legacyFood, this.orderType);
            
            Toast.makeText(v.getContext(), "Added " + food.name + " to cart", Toast.LENGTH_SHORT).show();
            v.getContext().startActivity(new Intent(v.getContext(), CartActivity.class));
        });
    }

    private void showInfoRequiredDialog(Context context) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.Theme_Dinesphere_Dialog);
            LayoutInflater inflater = LayoutInflater.from(context);
            View dialogView = inflater.inflate(R.layout.dialog_info_required, null);
            builder.setView(dialogView);
            final AlertDialog dialog = builder.create();
            dialogView.findViewById(R.id.btnOkInfo).setOnClickListener(v_ -> dialog.dismiss());
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {
        ImageView foodImageView;
        TextView foodName, foodPrice, foodDescription, tvCookingTime;
        Button addToCartButton;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            foodImageView = itemView.findViewById(R.id.foodImageView);
            foodName = itemView.findViewById(R.id.foodNameTextView);
            foodPrice = itemView.findViewById(R.id.foodPriceTextView);
            foodDescription = itemView.findViewById(R.id.foodDescriptionTextView);
            tvCookingTime = itemView.findViewById(R.id.tvCookingTime);
            addToCartButton = itemView.findViewById(R.id.buttonAddToCart);
        }
    }
}
