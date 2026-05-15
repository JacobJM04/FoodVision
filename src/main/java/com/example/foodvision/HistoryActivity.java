package com.example.foodvision;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    private ListView listView;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.historyListView);
        db = FirebaseFirestore.getInstance();

        loadHistoryFromFirebase();
    }

    private void loadHistoryFromFirebase() {
        db.collection("scan_history")
                .orderBy("scan_date", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Map<String, String>> dataList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Map<String, String> map = new HashMap<>();

                            String name = document.getString("food_name");
                            String date = document.getString("scan_date");
                            Boolean isAllergic = document.getBoolean("is_allergic");

                            map.put("food_name", name != null ? name : "Unknown");
                            map.put("scan_date", date != null ? date : "No Date");

                            if (isAllergic != null && isAllergic) {
                                map.put("is_allergic", "Allergy: YES");
                            } else {
                                map.put("is_allergic", "Allergy: NO");
                            }

                            dataList.add(map);
                        }

                        String[] from = {"food_name", "scan_date", "is_allergic"};
                        int[] to = {R.id.txtFoodName, R.id.txtDate, R.id.txtAllergy};

                        SimpleAdapter adapter = new SimpleAdapter(
                                HistoryActivity.this,
                                dataList,
                                R.layout.item_history,
                                from,
                                to
                        );

                        listView.setAdapter(adapter);
                    } else {
                        Toast.makeText(this, "Failed to load history from cloud", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}