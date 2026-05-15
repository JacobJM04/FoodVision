package com.example.foodvision; // <--- ENSURE THIS MATCHES YOUR PACKAGE

import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.IBinder;
import android.util.Base64;
import android.util.Log;
import androidx.annotation.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;
import okhttp3.*;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.util.Log;
import android.widget.Toast;


public class FoodAnalysisService extends Service {

    // ▼▼▼ PASTE YOUR KEY HERE ▼▼▼
    private static final String API_KEY = "AIzaSyAi4W219IHZfKTHD5Z_IShFuv6AogDR57I";

    // WE ARE USING GEMINI 2.0 FLASH (Experimental)
    // If this gives 404, switch back to "gemini-1.5-flash"
    private static final String URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY.trim();
    private android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Toast.makeText(this, "2. Service is Awake!", Toast.LENGTH_SHORT).show();

        // Safety check
        if (com.example.foodvision.ResultActivity.capturedImage == null) {
            // IF THIS POPS UP, WE FOUND THE BUG
            Toast.makeText(this, "ERROR: Image is NULL!", Toast.LENGTH_LONG).show();
            stopSelf();
            return START_NOT_STICKY;
        }

        // IF THIS POPS UP, THE IMAGE IS SAFE
        Toast.makeText(this, "3. Image found, analyzing...", Toast.LENGTH_SHORT).show();

        new Thread(() -> analyze(com.example.foodvision.ResultActivity.capturedImage)).start();
        return START_NOT_STICKY;
    }

    private void analyze(Bitmap originalBitmap) {
        try {
            mainHandler.post(() -> Toast.makeText(this, "A. Forcing Tiny Image...", Toast.LENGTH_SHORT).show());

            Bitmap tinyBitmap = Bitmap.createScaledBitmap(originalBitmap, 300, 300, true);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            tinyBitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
            String base64 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.NO_WRAP);

            try { stream.close(); } catch (Exception ignored) {}
            tinyBitmap.recycle();
            System.gc();

            mainHandler.post(() -> Toast.makeText(this, "B. Building Raw JSON...", Toast.LENGTH_SHORT).show());

            String promptText = "Identify this food. Return string format: Name | Description | YES or NO. Only output YES for the third part if the food contains severe allergens specifically limited to peanuts, tree nuts, or shellfish. Output NO for any other foods or minor allergens.";
            String jsonPayload = "{\"contents\":[{\"parts\":[{\"text\":\"" + promptText + "\"},{\"inline_data\":{\"mime_type\":\"image/jpeg\",\"data\":\"" + base64 + "\"}}]}]}";

            mainHandler.post(() -> Toast.makeText(this, "C. Sending Native Request...", Toast.LENGTH_SHORT).show());

            java.net.URL apiEndpoint = new java.net.URL(URL);
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) apiEndpoint.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setDoOutput(true);
            connection.setConnectTimeout(60000);
            connection.setReadTimeout(60000);

            try (java.io.OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonPayload.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode <= 299) {
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(connection.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }

                org.json.JSONObject jsonObject = new org.json.JSONObject(response.toString());
                String aiResponseText = jsonObject.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");

                String[] split = aiResponseText.split("\\|");
                String name = "Unknown Food";
                String desc = "Format error. Raw: " + aiResponseText;
                boolean allergy = false;

                if (split.length >= 2) {
                    name = split[0].trim();
                    desc = split[1].trim();
                }
                if (split.length >= 3) {
                    allergy = split[2].trim().toUpperCase().contains("YES");
                }

                Intent successIntent = new Intent("com.example.foodlens.ANALYSIS_COMPLETE");
                successIntent.putExtra("name", name);
                successIntent.putExtra("desc", desc);
                successIntent.putExtra("allergy", allergy);
                sendBroadcast(successIntent);

            } else {
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(connection.getErrorStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                sendErrorBroadcast("API Error " + responseCode + ": " + response.toString());
            }

        } catch (Throwable t) {
            mainHandler.post(() -> Toast.makeText(this, "Native Crash: " + t.getMessage(), Toast.LENGTH_LONG).show());
            sendErrorBroadcast("Native Crash: " + t.getMessage());
        }
    }
    private void sendErrorBroadcast(String errorMessage) {
        Intent errorIntent = new Intent("com.example.foodlens.ANALYSIS_ERROR");
        errorIntent.putExtra("error_details", errorMessage);
        sendBroadcast(errorIntent);
    }

    private void sendBroadcast(String name, String desc, boolean allergy) {
        Intent intent = new Intent("com.example.foodlens.ANALYSIS_COMPLETE");
        intent.putExtra("name", name);
        intent.putExtra("desc", desc);
        intent.putExtra("allergy", allergy);
        intent.setPackage(getPackageName());
        sendBroadcast(intent);
    }

    private Bitmap scaleDownBitmap(Bitmap realImage, float maxImageSize) {
        float ratio = Math.min(maxImageSize / realImage.getWidth(), maxImageSize / realImage.getHeight());
        int width = Math.round(ratio * realImage.getWidth());
        int height = Math.round(ratio * realImage.getHeight());
        return Bitmap.createScaledBitmap(realImage, width, height, true);
    }
}