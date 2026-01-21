package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<Review> reviewList;

    public ReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.review_item, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        if (reviewList == null || reviewList.isEmpty()) return;

        // Use modulo to loop through the list for infinite scrolling
        Review review = reviewList.get(position % reviewList.size());
        
        holder.reviewText.setText(String.format("\"%s\"", review.message));
        holder.customerName.setText(review.customerName);

        // --- NEW: Load Cloud Image using Glide ---
        if (review.imageUrl != null && !review.imageUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(review.imageUrl)
                    .placeholder(R.drawable.app_logo)
                    .error(R.drawable.app_logo)
                    .centerCrop()
                    .into(holder.customerImage);
        } else {
            holder.customerImage.setImageResource(R.drawable.app_logo);
        }
    }

    @Override
    public int getItemCount() {
        return (reviewList != null && !reviewList.isEmpty()) ? Integer.MAX_VALUE : 0;
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView reviewText;
        TextView customerName;
        ImageView customerImage;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            reviewText = itemView.findViewById(R.id.reviewTextView);
            customerName = itemView.findViewById(R.id.customerNameTextView);
            customerImage = itemView.findViewById(R.id.customerImageView);
        }
    }
}
