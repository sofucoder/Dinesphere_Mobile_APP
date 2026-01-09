package com.example.dinesphere;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReserveTableActivity extends AppCompatActivity {

    private EditText nameEditText, phoneEditText, emailEditText, dateEditText, timeEditText, peopleEditText, messageEditText;
    private AutoCompleteTextView tableSpinner;
    private Button bookTableButton;
    private DatabaseReference dbTables, dbReservations;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private List<TableItem> availableTables = new ArrayList<>();
    private List<String> tableDisplayNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserve_table);

        Toolbar toolbar = findViewById(R.id.toolbar_reserve);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        emailEditText = findViewById(R.id.emailEditText);
        dateEditText = findViewById(R.id.dateEditText);
        timeEditText = findViewById(R.id.timeEditText);
        peopleEditText = findViewById(R.id.peopleEditText);
        messageEditText = findViewById(R.id.messageEditText);
        tableSpinner = findViewById(R.id.tableSpinner);
        bookTableButton = findViewById(R.id.bookTableButton);

        dbTables = FirebaseDatabase.getInstance(DB_URL).getReference("tables");
        dbReservations = FirebaseDatabase.getInstance(DB_URL).getReference("reservations");

        // --- NEW: Fancy Calendar Picker ---
        dateEditText.setFocusable(false);
        dateEditText.setOnClickListener(v -> showDatePicker());

        // --- NEW: Fancy Time Picker ---
        timeEditText.setFocusable(false);
        timeEditText.setOnClickListener(v -> showTimePicker());

        loadAvailableTables();
        bookTableButton.setOnClickListener(v -> bookTable());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            dateEditText.setText(date);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String amPm = (hourOfDay >= 12) ? "PM" : "AM";
            int hour = (hourOfDay > 12) ? hourOfDay - 12 : (hourOfDay == 0 ? 12 : hourOfDay);
            String time = String.format(Locale.getDefault(), "%02d:%02d %s", hour, minute, amPm);
            timeEditText.setText(time);
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false);
        dialog.show();
    }

    private void loadAvailableTables() {
        dbTables.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                availableTables.clear();
                tableDisplayNames.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    TableItem table = ds.getValue(TableItem.class);
                    boolean isFree = false;
                    if (ds.child("isAvailable").exists()) {
                        isFree = ds.child("isAvailable").getValue(Boolean.class);
                    } else if (ds.child("available").exists()) {
                        isFree = ds.child("available").getValue(Boolean.class);
                    }

                    if (table != null && isFree) {
                        availableTables.add(table);
                        tableDisplayNames.add("Table #" + table.tableNumber);
                    }
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(ReserveTableActivity.this, 
                        R.layout.dropdown_item, tableDisplayNames);
                tableSpinner.setAdapter(adapter);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void bookTable() {
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String date = dateEditText.getText().toString().trim();
        String time = timeEditText.getText().toString().trim();
        String peopleStr = peopleEditText.getText().toString().trim();
        String selectedTableStr = tableSpinner.getText().toString();
        String message = messageEditText.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(selectedTableStr) || TextUtils.isEmpty(date) || TextUtils.isEmpty(time)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int tableNum = Integer.parseInt(selectedTableStr.replace("Table #", ""));
        int people = TextUtils.isEmpty(peopleStr) ? 1 : Integer.parseInt(peopleStr);

        TableItem selectedTable = null;
        for (TableItem t : availableTables) {
            if (t.tableNumber == tableNum) {
                selectedTable = t;
                break;
            }
        }

        if (selectedTable != null) {
            String resId = dbReservations.push().getKey();
            Reservation res = new Reservation(resId, name, email, phone, 
                    date, time, people, tableNum, message, "Booked");

            if (resId != null) {
                final String tableKey = selectedTable.tableId;
                dbReservations.child(resId).setValue(res).addOnSuccessListener(aVoid -> {
                    dbTables.child(tableKey).child("available").setValue(false);
                    dbTables.child(tableKey).child("isAvailable").setValue(false);
                    Toast.makeText(this, "Table #" + tableNum + " Booked Successfully!", Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        }
    }
}
