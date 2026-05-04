package com.florea_gabriel.florea_gabriel_proiect;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "blind_assist.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_LOCATIONS = "locations";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_CATEGORY = "category";

    private static final String CREATE_LOCATIONS_TABLE =
            "CREATE TABLE " + TABLE_LOCATIONS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_LATITUDE + " REAL, " +
                    COL_LONGITUDE + " REAL, " +
                    COL_CATEGORY + " TEXT" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_LOCATIONS_TABLE);
        insertDefaultLocations(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOCATIONS);
        onCreate(db);
    }

    private void insertDefaultLocations(SQLiteDatabase db) {
        insertLocation(db, "Spital Universitar", "Spital de urgenta cu acces pentru persoane cu dizabilitati", 44.4268, 26.1025, "Sanatate");
        insertLocation(db, "Biblioteca Nationala", "Biblioteca cu sectie Braille", 44.4379, 26.0979, "Educatie");
        insertLocation(db, "Piata Unirii", "Piata centrala cu marcaje tactile", 44.4305, 26.1009, "Transport");
        insertLocation(db, "Centru Recuperare", "Centru de recuperare si asistenta nevazatori", 44.4412, 26.0901, "Asistenta");
        insertLocation(db, "Parc Herastrau", "Parc accesibil cu trasee ghidate", 44.4681, 26.0786, "Recreere");
    }

    private void insertLocation(SQLiteDatabase db, String name, String desc, double lat, double lng, String cat) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DESCRIPTION, desc);
        values.put(COL_LATITUDE, lat);
        values.put(COL_LONGITUDE, lng);
        values.put(COL_CATEGORY, cat);
        db.insert(TABLE_LOCATIONS, null, values);
    }

    public long addLocation(LocationItem location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, location.getName());
        values.put(COL_DESCRIPTION, location.getDescription());
        values.put(COL_LATITUDE, location.getLatitude());
        values.put(COL_LONGITUDE, location.getLongitude());
        values.put(COL_CATEGORY, location.getCategory());
        long id = db.insert(TABLE_LOCATIONS, null, values);
        db.close();
        return id;
    }

    public List<LocationItem> getAllLocations() {
        List<LocationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LOCATIONS, null);
        if (cursor.moveToFirst()) {
            do {
                LocationItem item = new LocationItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                item.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
                item.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                item.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)));
                item.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)));
                item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<LocationItem> getLocationsByCategory(String category) {
        List<LocationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LOCATIONS + " WHERE " + COL_CATEGORY + "=?", new String[]{category});
        if (cursor.moveToFirst()) {
            do {
                LocationItem item = new LocationItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                item.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
                item.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                item.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)));
                item.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)));
                item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public boolean deleteLocation(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_LOCATIONS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    /** Returnează toate categoriile existente în DB, cu numărul corespunzător, ordonate descrescător. */
    public Map<String, Integer> getCategoryCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_CATEGORY + ", COUNT(*) AS cnt FROM " + TABLE_LOCATIONS +
                        " GROUP BY " + COL_CATEGORY + " ORDER BY cnt DESC", null);
        if (cursor.moveToFirst()) {
            do {
                String cat = cursor.getString(0);
                int cnt = cursor.getInt(1);
                if (cat == null || cat.isEmpty()) cat = "Altele";
                counts.put(cat, cnt);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return counts;
    }

    public int getLocationCountByCategory(String category) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_LOCATIONS + " WHERE " + COL_CATEGORY + "=?", new String[]{category});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }
}
