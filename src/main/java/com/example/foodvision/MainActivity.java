package com.example.foodvision;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        showWelcomeDialog();

        Button btnCamera = findViewById(R.id.btnCamera);
        Button btnGallery = findViewById(R.id.btnGallery);
        Button btnHistory = findViewById(R.id.btnViewHistory);
        Button btnRate = findViewById(R.id.btnRateApp);

        ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap image = (Bitmap) result.getData().getExtras().get("data");
                        goToResult(image);
                    }
                }
        );

        ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        try {
                            Bitmap image = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                            goToResult(image);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
        );

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        btnRate.setOnClickListener(v -> showFeedbackDialog());

        btnCamera.setOnClickListener(v -> cameraLauncher.launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE)));

        btnGallery.setOnClickListener(v -> galleryLauncher.launch(new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)));
    }

    private void goToResult(Bitmap bitmap) {
        if(bitmap != null) {
            ResultActivity.capturedImage = bitmap;
            startActivity(new Intent(this, ResultActivity.class));
        }
    }

    private void showWelcomeDialog() {
        SharedPreferences sharedPreferences = getSharedPreferences("FoodVisionPrefs", MODE_PRIVATE);
        String savedUser = sharedPreferences.getString("USERNAME", "User");

        new AlertDialog.Builder(this)
                .setTitle("Welcome Back!")
                .setMessage("Hello, " + savedUser + ". Ready to scan some food?")
                .setPositiveButton("Let's Go", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showFeedbackDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_feedback);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        Spinner spinner = dialog.findViewById(R.id.spinnerFeedback);
        RatingBar ratingBar = dialog.findViewById(R.id.ratingBar);
        Button btnSubmit = dialog.findViewById(R.id.btnSubmitFeedback);

        String[] options = {"None", "Wrong Food Name", "Missed Allergen", "Poor Description"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, options);
        spinner.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String selectedIssue = spinner.getSelectedItem().toString();

            Toast.makeText(this, "Rated " + rating + " stars. Issue: " + selectedIssue, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }
}