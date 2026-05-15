# FoodVision

An Android app that identifies food from photos using Google Gemini AI. Snap or upload a picture of any food and get its name, description, and allergen warning instantly.

## Features

- Identify food from camera or gallery photos
- AI-powered analysis via Google Gemini 2.5 Flash
- Allergen alerts for peanuts, tree nuts, and shellfish
- Scan history stored locally with SQLite
- User login with persistent session
- In-app feedback and rating system

## Tech Stack

| Component | Tech |
|-----------|------|
| Language | Java |
| AI API | Google Gemini 2.5 Flash |
| Local storage | SQLite (via DatabaseHelper) |
| Data sharing | ContentProvider |
| Background processing | Android Service |
| Networking | HttpURLConnection |

## Setup

### Prerequisites
- Android Studio Hedgehog or newer
- Android device or emulator (API 21+)
- Google Gemini API key — get one free at [aistudio.google.com](https://aistudio.google.com)

### Steps

1. Clone the repo and open the `src` folder in Android Studio
2. In `FoodAnalysisService.java`, replace the API key:
   ```java
   private static final String API_KEY = "YOUR_GEMINI_API_KEY_HERE";
   ```
3. Sync Gradle and run on a device or emulator

## How It Works

1. User logs in and is greeted by name
2. Takes a photo (camera) or picks one from gallery
3. Image is compressed and sent to Gemini API as base64
4. Gemini returns: `Food Name | Description | YES/NO` (allergen)
5. Result is displayed and saved to local history

## Project Structure

```
src/
└── main/
    ├── java/com/example/foodvision/
    │   ├── SplashActivity.java       # Launch screen
    │   ├── LoginActivity.java        # User login + session
    │   ├── MainActivity.java         # Camera/gallery picker
    │   ├── ResultActivity.java       # Displays AI analysis result
    │   ├── DetailActivity.java       # History item detail view
    │   ├── HistoryActivity.java      # Scan history list
    │   ├── FoodAnalysisService.java  # Background Gemini API calls
    │   ├── AnalysisReceiver.java     # Broadcast receiver for results
    │   ├── FoodHistoryProvider.java  # ContentProvider for history data
    │   └── DatabaseHelper.java       # SQLite database manager
    ├── res/
    │   ├── layout/                   # XML UI layouts
    │   └── values/                   # Colors, strings, themes
    └── AndroidManifest.xml
```

## Permissions

| Permission | Purpose |
|------------|---------|
| `INTERNET` | Gemini API calls |
| `POST_NOTIFICATIONS` | Analysis completion alerts |
| `READ_MEDIA_IMAGES` | Gallery image access |
| `CAMERA` | Optional — for live capture |

## Notes

- Keep your API key private — do not commit it to version control
- The app uses `gemini-2.5-flash` by default; fall back to `gemini-1.5-flash` if you get a 404
- History is stored locally on-device and not synced to any server
