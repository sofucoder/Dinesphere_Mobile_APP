package com.example.dinesphere;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class AdminManageTablesActivity extends AppCompatActivity {

    private EditText etTableNumber;
    private Button btnAddTable;
    private RecyclerView rvReservations;
    private AdminReservationAdapter adapter;
    private List<Reservation> reservationList;
    private DatabaseReference dbTables, dbReservations;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_tables);

        Toolbar toolbar = findViewById(R.id.toolbar_tables);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etTableNumber = findViewById(R.id.etTableNumber);
        btnAddTable = findViewById(R.id.btnAddTable);
        rvReservations = findViewById(R.id.rvReservations);

        dbTables = FirebaseDatabase.getInstance(DB_URL).getReference("tables");
        dbReservations = FirebaseDatabase.getInstance(DB_URL).getReference("reservations");

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        reservationList = new ArrayList<>();
        adapter = new AdminReservationAdapter(reservationList);
        rvReservations.setAdapter(adapter);

        btnAddTable.setOnClickListener(v -> checkAndAddTable());

        loadReservations();
    }

    private void checkAndAddTable() {
        String numStr = etTableNumber.getText().toString().trim();
        if (TextUtils.isEmpty(numStr)) {
            Toast.makeText(this, "Enter a table number", Toast.LENGTH_SHORT).show();
            return;
        }

        int number = Integer.parseInt(numStr);

        // --- NEW: Check for duplicates before adding ---
        dbTables.orderByChild("tableNumber").equalTo(number).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Toast.makeText(AdminManageTablesActivity.this, "Table #" + number + " already exists in the system!", Toast.LENGTH_SHORT).show();
                } else {
                    addTableToDatabase(number);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminManageTablesActivity.this, "Error checking table", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addTableToDatabase(int number) {
        String id = dbTables.push().getKey();
        TableItem newTable = new TableItem(id, number, true); // true = available

        if (id != null) {
            dbTables.child(id).setValue(newTable).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Table #" + number + " Added successfully!", Toast.LENGTH_SHORT).show();
                etTableNumber.setText("");
            });
        }
    }

    private void loadReservations() {
        dbReservations.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reservationList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Reservation res = ds.getValue(Reservation.class);
                    if (res != null) reservationList.add(res);
                }
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
