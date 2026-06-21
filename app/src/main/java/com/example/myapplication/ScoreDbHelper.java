package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Gestion de la base SQLite des scores.
 * Table "scores" : id, nom, score, date.
 */
public class ScoreDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "scores.db";
    private static final int DB_VERSION = 2;

    public static final String TABLE    = "scores";
    public static final String COL_ID   = "id";
    public static final String COL_NOM  = "nom";
    public static final String COL_SCORE = "score";
    public static final String COL_DATE  = "date";

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public ScoreDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM   + " TEXT NOT NULL, "
                + COL_SCORE + " INTEGER NOT NULL, "
                + COL_DATE  + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Migration douce : on ajoute la colonne date sans perdre les scores
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN "
                    + COL_DATE + " TEXT NOT NULL DEFAULT ''");
        }
    }

    /** Enregistre un score avec la date courante. */
    public void ajouterScore(String nom, int score) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valeurs = new ContentValues();
        valeurs.put(COL_NOM,   nom);
        valeurs.put(COL_SCORE, score);
        valeurs.put(COL_DATE,  DATE_FORMAT.format(new Date()));
        db.insert(TABLE, null, valeurs);
        db.close();
    }

    /** Renvoie les 10 meilleurs scores, triés par ordre décroissant. */
    public List<ScoreEntry> getTop10() {
        List<ScoreEntry> liste = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_NOM + ", " + COL_SCORE + ", " + COL_DATE
                        + " FROM " + TABLE
                        + " ORDER BY " + COL_SCORE + " DESC LIMIT 10",
                null);
        while (c.moveToNext()) {
            liste.add(new ScoreEntry(c.getString(0), c.getInt(1), c.getString(2)));
        }
        c.close();
        db.close();
        return liste;
    }

    /** Représente une ligne du classement. */
    public static class ScoreEntry {
        public final String nom;
        public final int    score;
        public final String date;

        public ScoreEntry(String nom, int score, String date) {
            this.nom   = nom;
            this.score = score;
            this.date  = date;
        }
    }
}
