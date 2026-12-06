package com.example.easylingo;

// Projet EasyLingo — Base SQLite des mots favoris. Responsable : Maria Jaidane.

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FavorisDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "easylingo_favoris.db";
    private static final int DB_VERSION = 1;

    public FavorisDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE favoris ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "mot TEXT NOT NULL, traduction TEXT NOT NULL, langue TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS favoris");
        onCreate(db);
    }

    public boolean addFavorite(String word, String translation, String language) {
        ContentValues values = new ContentValues();
        values.put("mot", word);
        values.put("traduction", translation);
        values.put("langue", language);
        return getWritableDatabase().insert("favoris", null, values) != -1;
    }
}