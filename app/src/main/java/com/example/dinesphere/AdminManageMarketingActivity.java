package com.example.dinesphere;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class AdminManageMarketingActivity extends AppCompatActivity {

    private EditText etTitle, etDesc, etUrl;
    private TextInputLayout tilTitle, tilDesc;
    private Button btnSave;
    private TextView tvFormTitle;
    private RecyclerView rvList;
    private MarketingListAdapter adapter;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    
    private String activeFolder = "events"; 
    private List<Object> contentList = new ArrayList<>();
    private DatabaseReference currentDbRef;
    private ValueEventListener currentListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_marketing);

        Toolbar toolbar = findViewById(R.id.toolbar_marketing);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etTitle = findViewById(R.id.etContentTitle);
        etDesc = findViewById(R.id.etContentDesc);
        etUrl = findViewById(R.id.etContentUrl);
        tilTitle = findViewById(R.id.tilTitle);
        tilDesc = findViewById(R.id.tilDesc);
        btnSave = findViewById(R.id.btnSaveContent);
        tvFormTitle = findViewById(R.id.tvFormTitle);
        rvList = findViewById(R.id.rvMarketingList);

        rvList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MarketingListAdapter(contentList, this::deleteItem);
        rvList.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.tabs_marketing);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String name = tab.getText().toString();
                if (name.equalsIgnoreCase("Events")) {
                    activeFolder = "events"; tvFormTitle.setText("Add Event");
                    tilTitle.setVisibility(View.VISIBLE); etTitle.setHint("Event Title");
                    tilDesc.setVisibility(View.GONE);
                } else if (name.equalsIgnoreCase("Chefs")) {
                    activeFolder = "chefs"; tvFormTitle.setText("Add Chef");
                    tilTitle.setVisibility(View.VISIBLE); etTitle.setHint("Chef Name");
                    tilDesc.setVisibility(View.VISIBLE); etDesc.setHint("Role (e.g. Master Chef)");
                } else if (name.equalsIgnoreCase("Reviews")) {
                    activeFolder = "reviews"; tvFormTitle.setText("Add Review");
                    tilTitle.setVisibility(View.VISIBLE); etTitle.setHint("Customer Name");
                    tilDesc.setVisibility(View.VISIBLE); etDesc.setHint("Review Message");
                } else if (name.equalsIgnoreCase("Gallery")) {
                    activeFolder = "gallery"; tvFormTitle.setText("Add Gallery Photo");
                    tilTitle.setVisibility(View.GONE); 
                    tilDesc.setVisibility(View.GONE);
                } else if (name.equalsIgnoreCase("Specials")) {
                    // NEW: Specials Tab
                    activeFolder = "marketing_specials"; tvFormTitle.setText("Add Today's Special");
                    tilTitle.setVisibility(View.VISIBLE); etTitle.setHint("Dish Name");
                    tilDesc.setVisibility(View.VISIBLE); etDesc.setHint("Dish Description");
                }
                loadContent();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnSave.setOnClickListener(v -> saveToCloud());
        loadContent();
    }

    private void loadContent() {
        if (currentDbRef != null && currentListener != null) {
            currentDbRef.removeEventListener(currentListener);
        }
        contentList.clear();
        adapter.notifyDataSetChanged();

        currentDbRef = FirebaseDatabase.getInstance(DB_URL).getReference(activeFolder);
        currentListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                contentList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    if (activeFolder.equals("events")) contentList.add(ds.getValue(Event.class));
                    else if (activeFolder.equals("chefs")) contentList.add(ds.getValue(Chef.class));
                    else if (activeFolder.equals("reviews")) contentList.add(ds.getValue(Review.class));
                    else if (activeFolder.equals("gallery")) contentList.add(ds.getValue(GalleryImage.class));
                    else if (activeFolder.equals("marketing_specials")) contentList.add(ds.getValue(FoodItem.class));
                }
                adapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };
        currentDbRef.addValueEventListener(currentListener);
    }

    private void saveToCloud() {
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String url = etUrl.getText().toString().trim();

        if (TextUtils.isEmpty(url)) {
            Toast.makeText(this, "Image URL is required", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance(DB_URL).getReference(activeFolder);
        String id = ref.push().getKey();
        if (id == null) return;

        Object item;
        if (activeFolder.equals("events")) item = new Event(id, title, url);
        else if (activeFolder.equals("chefs")) item = new Chef(id, title, desc, url);
        else if (activeFolder.equals("reviews")) item = new Review(id, desc, title, url);
        else if (activeFolder.equals("gallery")) item = new GalleryImage(id, url);
        else {
            // Specials: Using FoodItem model for consistency
            item = new FoodItem(id, title, 0.0, desc, url, 0, "Specials");
        }

        ref.child(id).setValue(item).addOnSuccessListener(aVoid -> {
            Toast.makeText(AdminManageMarketingActivity.this, "Saved to " + activeFolder, Toast.LENGTH_SHORT).show();
            etTitle.setText(""); etDesc.setText(""); etUrl.setText("");
        });
    }

    private void deleteItem(Object item) {
        String id = "";
        if (item instanceof Event) id = ((Event) item).id;
        else if (item instanceof Chef) id = ((Chef) item).id;
        else if (item instanceof Review) id = ((Review) item).id;
        else if (item instanceof GalleryImage) id = ((GalleryImage) item).id;
        else if (item instanceof FoodItem) id = ((FoodItem) item).id;

        FirebaseDatabase.getInstance(DB_URL).getReference(activeFolder).child(id).removeValue();
    }
}
