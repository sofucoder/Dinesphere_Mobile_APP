package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class AdminFoodAdapter extends RecyclerView.Adapter<AdminFoodAdapter.AdminFoodViewHolder> {

    private List<FoodItem> foodList;
    private OnFoodEditListener editListener;

    public interface OnFoodEditListener {
        void onEdit(FoodItem food);
    }

    public AdminFoodAdapter(List<FoodItem> foodList, OnFoodEditListener editListener) {
        this.foodList = foodList;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public AdminFoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_food, parent, false);
        return new AdminFoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminFoodViewHolder holder, int position) {
        FoodItem food = foodList.get(position);
        holder.tvName.setText(food.name);
        holder.tvPrice.setText(String.format("%.2f Birr", food.price));

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("menu").child(food.id);
            dbRef.removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(v.getContext(), "Food deleted", Toast.LENGTH_SHORT).show();
                }
            });
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onEdit(food);
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    static class AdminFoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice;
        ImageButton btnEdit, btnDelete;

        public AdminFoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAdminFoodName);
            tvPrice = itemView.findViewById(R.id.tvAdminFoodPrice);
            btnEdit = itemView.findViewById(R.id.btnEditFood);
            btnDelete = itemView.findViewById(R.id.btnDeleteFood);
        }
    }
}
