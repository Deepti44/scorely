package com.example.studentperformanceanalyzer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "DigitalWellbeing.db";
    private static final int DATABASE_VERSION = 1;

    // Table Name
    private static final String TABLE_ENTRIES = "entries";

    // Table Columns
    private static final String KEY_ID = "id";
    private static final String KEY_DATE = "date";
    private static final String KEY_SLEEP_HOURS = "sleep_hours";
    private static final String KEY_STUDY_HOURS = "study_hours";
    private static final String KEY_SCREEN_TIME_HOURS = "screen_time_hours";
    private static final String KEY_EXERCISE_MINS = "exercise_mins";
    private static final String KEY_HOBBY_MINS = "hobby_mins";
    private static final String KEY_RELAXATION_MINS = "relaxation_mins";
    private static final String KEY_SOCIAL_PLATFORM = "social_platform";
    private static final String KEY_PRIMARY_USAGE = "primary_usage";
    private static final String KEY_FREQUENCY = "frequency";
    private static final String KEY_BALANCE_SCORE = "balance_score";
    private static final String KEY_SUGGESTIONS = "suggestions";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Called when the database is created for the first time.
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_ENTRIES_TABLE = "CREATE TABLE " + TABLE_ENTRIES +
                "(" +
                KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                KEY_DATE + " TEXT," +
                KEY_SLEEP_HOURS + " REAL," +
                KEY_STUDY_HOURS + " REAL," +
                KEY_SCREEN_TIME_HOURS + " REAL," +
                KEY_EXERCISE_MINS + " REAL," +
                KEY_HOBBY_MINS + " REAL," +
                KEY_RELAXATION_MINS + " REAL," +
                KEY_SOCIAL_PLATFORM + " TEXT," +
                KEY_PRIMARY_USAGE + " TEXT," +
                KEY_FREQUENCY + " TEXT," +
                KEY_BALANCE_SCORE + " INTEGER," +
                KEY_SUGGESTIONS + " TEXT" +
                ")";
        db.execSQL(CREATE_ENTRIES_TABLE);
    }

    // Called when the database needs to be upgraded.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            // Simplest implementation is to drop all old tables and recreate them
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENTRIES);
            onCreate(db);
        }
    }

    // Insert a new entry into the database
    public void addEntry(String date, float sleep, float study, float screenTime, float exercise, float hobby, float relaxation, String platform, String usage, String freq, int score, String suggestions) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_DATE, date);
        values.put(KEY_SLEEP_HOURS, sleep);
        values.put(KEY_STUDY_HOURS, study);
        values.put(KEY_SCREEN_TIME_HOURS, screenTime);
        values.put(KEY_EXERCISE_MINS, exercise);
        values.put(KEY_HOBBY_MINS, hobby);
        values.put(KEY_RELAXATION_MINS, relaxation);
        values.put(KEY_SOCIAL_PLATFORM, platform);
        values.put(KEY_PRIMARY_USAGE, usage);
        values.put(KEY_FREQUENCY, freq);
        values.put(KEY_BALANCE_SCORE, score);
        values.put(KEY_SUGGESTIONS, suggestions);

        // Inserting Row
        db.insert(TABLE_ENTRIES, null, values);
        db.close(); // Closing database connection
    }

    // Get all entries from the database
    public List<Entry> getAllEntries() {
        List<Entry> entries = new ArrayList<>();
        String SELECT_QUERY = "SELECT * FROM " + TABLE_ENTRIES + " ORDER BY " + KEY_DATE + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(SELECT_QUERY, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DATE));
                float sleep = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_SLEEP_HOURS));
                float study = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_STUDY_HOURS));
                float screenTime = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_SCREEN_TIME_HOURS));
                float exercise = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_EXERCISE_MINS));
                float hobby = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_HOBBY_MINS));
                float relaxation = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_RELAXATION_MINS));
                String platform = cursor.getString(cursor.getColumnIndexOrThrow(KEY_SOCIAL_PLATFORM));
                String usage = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PRIMARY_USAGE));
                String freq = cursor.getString(cursor.getColumnIndexOrThrow(KEY_FREQUENCY));
                int score = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_BALANCE_SCORE));
                String suggestions = cursor.getString(cursor.getColumnIndexOrThrow(KEY_SUGGESTIONS));

                Entry entry = new Entry(id, date, sleep, study, screenTime, exercise, hobby, relaxation, platform, usage, freq, score, suggestions);
                entries.add(entry);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return entries;
    }

    public List<String> getAllEntryDates() {
        return java.util.Collections.emptyList();
    }
}

