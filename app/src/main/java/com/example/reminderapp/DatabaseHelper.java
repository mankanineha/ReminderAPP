package com.example.reminderapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Personalized Database Details
    private static final String DATABASE_NAME = "ReminderDB_33";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "reminder_33";

    // Column Names
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_DESC = "description";
    private static final String COL_TIME = "time";
    private static final String COL_LOCATION = "location";
    private static final String COL_PRIORITY = "priority"; // The extra field

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT, " +
                COL_DESC + " TEXT, " +
                COL_TIME + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_PRIORITY + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Insert a new reminder
    public boolean insertReminder(String title, String desc, String time, String location, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_TITLE, title);
        contentValues.put(COL_DESC, desc);
        contentValues.put(COL_TIME, time);
        contentValues.put(COL_LOCATION, location);
        contentValues.put(COL_PRIORITY, priority);

        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1;
    }

    // Fetch all reminders
    public Cursor getAllReminders() {
        SQLiteDatabase db = this.getReadableDatabase();
        // This custom ORDER BY ensures High > Medium > Low
        String query = "SELECT * FROM reminder_33 ORDER BY " +
                "CASE priority " +
                "WHEN 'High' THEN 1 " +
                "WHEN 'Medium' THEN 2 " +
                "WHEN 'Low' THEN 3 " +
                "ELSE 4 END ASC";
        return db.rawQuery(query, null);
    }
    public void deleteReminder(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // TABLE_NAME should be "reminder_33"
        db.delete("reminder_33", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}