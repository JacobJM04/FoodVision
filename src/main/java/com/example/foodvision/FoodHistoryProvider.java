package com.example.foodvision;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class FoodHistoryProvider extends ContentProvider {

    // Authority: A unique name for your provider (like a website domain)
    public static final String AUTHORITY = "com.example.foodvision.provider";

    // Path: The specific table we want to access
    public static final String PATH_HISTORY = "history";

    // Full URI: content://com.example.foodvision.provider/history
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + PATH_HISTORY);

    private DatabaseHelper dbHelper;
    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        // We register the code "1" to map to the history table
        uriMatcher.addURI(AUTHORITY, PATH_HISTORY, 1);
    }

    @Override
    public boolean onCreate() {
        dbHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        switch (uriMatcher.match(uri)) {
            case 1: // If the URI matches ".../history"
                cursor = db.query("history", projection, selection, selectionArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // Notify any listeners (like your List/RecyclerView) that data has been read
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = 0;

        switch (uriMatcher.match(uri)) {
            case 1:
                id = db.insert("history", null, values);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // Notify observers that data changed! (This auto-updates the UI)
        getContext().getContentResolver().notifyChange(uri, null);
        return Uri.parse(PATH_HISTORY + "/" + id);
    }

    // Implementing update/delete is similar but optional for this example
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) { return 0; }
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) { return 0; }
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) { return null; }
}