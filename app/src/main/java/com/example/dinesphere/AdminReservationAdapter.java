package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class AdminReservationAdapter extends RecyclerView.Adapter<AdminReservationAdapter.ReservationViewHolder> {

    private List<Reservation> reservationList;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    public AdminReservationAdapter(List<Reservation> reservationList) {
        this.reservationList = reservationList;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation res = reservationList.get(position);
        
        holder.tvName.setText("Customer: " + res.name);
        holder.tvEmail.setText("Email: " + res.email);
        holder.tvPhone.setText("Phone: " + res.phone);
        holder.tvDateTime.setText("Date/Time: " + res.date + " at " + res.time);
        holder.tvPeople.setText("Party Size: " + res.people + " people");
        holder.tvTable.setText("Table Number: " + res.tableNumber);
        holder.tvMessage.setText("Special Requests: " + (res.message.isEmpty() ? "None" : res.message));
        holder.tvStatus.setText("Status: " + res.status);

        holder.btnCancel.setText("Release Table");
        holder.btnCancel.setOnClickListener(v -> {
            // Remove reservation and make table available again
            FirebaseDatabase.getInstance(DB_URL).getReference("reservations").child(res.reservationId).removeValue();
            
            FirebaseDatabase.getInstance(DB_URL).getReference("tables")
                .orderByChild("tableNumber").equalTo(res.tableNumber)
                .get().addOnSuccessListener(snapshot -> {
                    for (com.google.firebase.database.DataSnapshot ds : snapshot.getChildren()) {
                        ds.getRef().child("available").setValue(true);
                        ds.getRef().child("isAvailable").setValue(true);
                    }
                    Toast.makeText(v.getContext(), "Table released and available!", Toast.LENGTH_SHORT).show();
                });
        });
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvDateTime, tvPeople, tvTable, tvMessage, tvStatus;
        Button btnCancel;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvResName);
            tvEmail = itemView.findViewById(R.id.tvResEmail);
            tvPhone = itemView.findViewById(R.id.tvResPhone);
            tvDateTime = itemView.findViewById(R.id.tvResDateTime);
            tvPeople = itemView.findViewById(R.id.tvResPeople);
            tvTable = itemView.findViewById(R.id.tvResTableNumber);
            tvMessage = itemView.findViewById(R.id.tvResMessage);
            tvStatus = itemView.findViewById(R.id.tvResStatus);
            btnCancel = itemView.findViewById(R.id.btnCancelReservation);
        }
    }
}
