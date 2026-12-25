package com.qinglv.ledger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "qinglv.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_KV = "app_state";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_KV + " ("
                + "k TEXT PRIMARY KEY,"
                + "v TEXT,"
                + "updated_at INTEGER"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_KV + " ("
                + "k TEXT PRIMARY KEY,"
                + "v TEXT,"
                + "updated_at INTEGER"
                + ")");
    }

    public String getValue(String key) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT v FROM " + TABLE_KV + " WHERE k = ?", new String[]{key});
            if (c != null && c.moveToFirst()) {
                return c.getString(0);
            }
            return null;
        } finally {
            if (c != null) c.close();
        }
    }

    public void setValue(String key, String value) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("k", key);
        cv.put("v", value);
        cv.put("updated_at", System.currentTimeMillis());
        db.insertWithOnConflict(TABLE_KV, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }
}
