package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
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
        // Use modulo to loop through the list
        Review review = reviewList.get(position % reviewList.size());
        holder.reviewText.setText(String.format("\"%s\"", review.getReviewText()));
        holder.customerName.setText(review.getCustomerName());
        holder.customerImage.setImageResource(review.getCustomerImageResource());
    }

    @Override
    public int getItemCount() {
        // Return a large value to simulate infinite scrolling
        return Integer.MAX_VALUE;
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
