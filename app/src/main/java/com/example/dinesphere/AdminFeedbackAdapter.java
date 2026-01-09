package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class AdminFeedbackAdapter extends RecyclerView.Adapter<AdminFeedbackAdapter.FeedbackViewHolder> {

    private List<Feedback> feedbackList;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    public AdminFeedbackAdapter(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);
        
        holder.tvEmail.setText(feedback.email);
        holder.tvDate.setText(feedback.date);
        holder.tvMessage.setText(feedback.message);

        holder.btnDelete.setOnClickListener(v -> {
            FirebaseDatabase.getInstance(DB_URL).getReference("feedback")
                    .child(feedback.id).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "Feedback Removed", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmail, tvDate, tvMessage;
        ImageButton btnDelete;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmail = itemView.findViewById(R.id.tvFeedbackEmail);
            tvDate = itemView.findViewById(R.id.tvFeedbackDate);
            tvMessage = itemView.findViewById(R.id.tvFeedbackMessage);
            btnDelete = itemView.findViewById(R.id.btnDeleteFeedback);
        }
    }
}
