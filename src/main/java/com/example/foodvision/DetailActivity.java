package com.example.foodvision;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView txtDesc = findViewById(R.id.txtFullDesc);

        // Use the variable we just created in ResultActivity
        if (ResultActivity.fullDescription != null) {
            txtDesc.setText(ResultActivity.fullDescription);
        } else {
            txtDesc.setText("No description available.");
        }
    }
}