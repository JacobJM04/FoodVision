package com.example.foodvision;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {
    public static Bitmap capturedImage;
    public static String fullDescription;

    ImageView imgResult;
    TextView txtResultName;
    TextView txtResultDesc;
    TextView txtResultAllergy;

    private final BroadcastReceiver localReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("com.example.foodlens.ANALYSIS_ERROR".equals(intent.getAction())) {
                String errorMsg = intent.getStringExtra("error_details");

                if (txtResultName != null) txtResultName.setText("Analysis Failed");
                if (txtResultDesc != null) txtResultDesc.setText(errorMsg);
                if (txtResultAllergy != null) txtResultAllergy.setText(""); // Clear allergy text
                return; // Stop running the rest of the code
            }
            String resultName = intent.getStringExtra("name");
            String resultDesc = intent.getStringExtra("desc");
            boolean hasAllergy = intent.getBooleanExtra("allergy", false);

            fullDescription = resultDesc;

            if (txtResultName != null) txtResultName.setText(resultName);
            if (txtResultDesc != null) txtResultDesc.setText(resultDesc);

            if (txtResultAllergy != null) {
                if (hasAllergy) {
                    txtResultAllergy.setText("ALLERGY: YES");
                    txtResultAllergy.setTextColor(android.graphics.Color.RED);
                } else {
                    txtResultAllergy.setText("ALLERGY: NO");
                    txtResultAllergy.setTextColor(android.graphics.Color.GREEN);
                }
            }

            if (intent.hasExtra("image_bytes")) {
                byte[] bytes = intent.getByteArrayExtra("image_bytes");
                if (bytes != null) {
                    Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (imgResult != null) imgResult.setImageBitmap(bmp);
                }
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        imgResult = findViewById(R.id.imgResult);
        txtResultName = findViewById(R.id.txtResultName);
        txtResultDesc = findViewById(R.id.txtResultDesc);
        txtResultAllergy = findViewById(R.id.txtResultAllergy);

        if (capturedImage != null) {
            imgResult.setImageBitmap(capturedImage);
        } else {
            byte[] bytes = getIntent().getByteArrayExtra("captured_image");
            if (bytes != null) {
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                imgResult.setImageBitmap(bmp);
                capturedImage = bmp;
            }
        }

        Toast.makeText(this, "1. Telling Service to Start!", Toast.LENGTH_SHORT).show();

        Intent serviceIntent = new Intent(this, FoodAnalysisService.class);
        startService(serviceIntent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter("com.example.foodlens.ANALYSIS_COMPLETE");
        filter.addAction("com.example.foodlens.ANALYSIS_COMPLETE");
        filter.addAction("com.example.foodlens.ANALYSIS_ERROR");
        ContextCompat.registerReceiver(this, localReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(localReceiver);
        } catch (Exception e) {
            // No action needed
        }
    }
}