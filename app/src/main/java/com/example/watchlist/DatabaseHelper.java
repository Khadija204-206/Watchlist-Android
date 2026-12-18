package com.example.watchlist;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * SQLite helper managing persistent storage of Watchlist users, movies, and series,
 * including poster image URLs and playable trailer/video URLs.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "watchlist.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_MEDIA = "media";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_TYPE = "type";
    private static final String COL_GENRE = "genre";
    private static final String COL_STATUS = "status";
    private static final String COL_RATING = "rating";
    private static final String COL_RELEASE_DATE = "release_date";
    private static final String COL_REMINDER_TIME = "reminder_time";
    private static final String COL_FAVORITE = "favorite";
    private static final String COL_SYNOPSIS = "synopsis";
    private static final String COL_POSTER_URL = "poster_url";
    private static final String COL_VIDEO_URL = "video_url";

    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD_HASH = "password_hash";
    private static final String COL_CREATED_AT = "created_at";

    private final Context appContext;

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createMediaTable = "CREATE TABLE " + TABLE_MEDIA + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_GENRE + " TEXT, "
                + COL_STATUS + " TEXT, "
                + COL_RATING + " REAL DEFAULT 0, "
                + COL_RELEASE_DATE + " TEXT, "
                + COL_REMINDER_TIME + " TEXT, "
                + COL_FAVORITE + " INTEGER DEFAULT 0, "
                + COL_SYNOPSIS + " TEXT, "
                + COL_POSTER_URL + " TEXT, "
                + COL_VIDEO_URL + " TEXT"
                + ")";
        db.execSQL(createMediaTable);

        createUsersTable(db);
        seedInitialData(db);
        seedDefaultUsers(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createUsersTable(db);
            seedDefaultUsers(db);
        }
        if (oldVersion < 3) {
            // Supprime les vidéos de test (faux trailers) des anciennes installations
            db.execSQL("UPDATE " + TABLE_MEDIA + " SET " + COL_VIDEO_URL + " = '' WHERE "
                    + COL_VIDEO_URL + " LIKE '%test-videos.co.uk%' OR "
                    + COL_VIDEO_URL + " LIKE '%flutter.github.io%'");
        }
    }

    private void createUsersTable(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + COL_EMAIL + " TEXT NOT NULL, "
                + COL_PASSWORD_HASH + " TEXT NOT NULL, "
                + COL_CREATED_AT + " INTEGER NOT NULL"
                + ")";
        db.execSQL(createUsers);
    }

    private void seedDefaultUsers(SQLiteDatabase db) {
        insertUserIfMissing(db, "admin", "admin@watchlist.app", "1234");
        insertUserIfMissing(db, "utilisateur", "utilisateur@watchlist.app", "1234");
    }

    private void insertUserIfMissing(SQLiteDatabase db, String username, String email, String rawPassword) {
        try (Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            if (c.moveToFirst()) {
                return;
            }
        }
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD_HASH, hashPassword(rawPassword));
        values.put(COL_CREATED_AT, System.currentTimeMillis());
        db.insert(TABLE_USERS, null, values);
    }

    private void seedInitialData(SQLiteDatabase db) {
        insertWithDb(db, new Media(
                0,
                "Inception",
                appContext.getString(R.string.type_movie),
                "Sci-Fi",
                appContext.getString(R.string.status_completed),
                5.0f,
                "2010-07-16",
                "21:00",
                true,
                "Un voleur qui s'infiltre dans les rêves pour implanter une idée.",
                "https://image.tmdb.org/t/p/w500/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg",
                ""
        ));

        insertWithDb(db, new Media(
                0,
                "Breaking Bad",
                appContext.getString(R.string.type_series),
                "Drame",
                appContext.getString(R.string.status_watching),
                4.5f,
                "2008-01-20",
                "22:30",
                true,
                "Un professeur de chimie devient fabricant de méthamphétamine.",
                "https://static.tvmaze.com/uploads/images/medium_portrait/501/1253519.jpg",
                ""
        ));

        insertWithDb(db, new Media(
                0,
                "The Witcher",
                appContext.getString(R.string.type_series),
                "Fantastique",
                appContext.getString(R.string.status_to_watch),
                4.0f,
                "2019-12-20",
                "20:00",
                false,
                "Geralt de Riv, un chasseur de monstres solitaire sur un continent hostile.",
                "https://static.tvmaze.com/uploads/images/medium_portrait/594/1486674.jpg",
                ""
        ));

        insertWithDb(db, new Media(
                0,
                "Interstellar",
                appContext.getString(R.string.type_movie),
                "Sci-Fi",
                appContext.getString(R.string.status_completed),
                5.0f,
                "2014-11-05",
                "21:15",
                true,
                "Une équipe d'explorateurs voyage à travers un trou de ver dans l'espace.",
                "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
                ""
        ));
    }

    // ==================== USER OPERATIONS ====================

    public boolean registerUser(String username, String email, String password) {
        if (username == null || username.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }
        String cleanUser = username.trim();
        if (userExists(cleanUser)) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, cleanUser);
        values.put(COL_EMAIL, email.trim());
        values.put(COL_PASSWORD_HASH, hashPassword(password));
        values.put(COL_CREATED_AT, System.currentTimeMillis());
        return db.insert(TABLE_USERS, null, values) != -1;
    }

    public boolean userExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USERNAME + " = ?", new String[]{username.trim()}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    public boolean authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_PASSWORD_HASH},
                COL_USERNAME + " = ?", new String[]{username.trim()}, null, null, null)) {
            if (cursor.moveToFirst()) {
                String storedHash = cursor.getString(0);
                return storedHash != null && storedHash.equals(hashPassword(password));
            }
            return false;
        }
    }

    public String getUserEmail(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "";
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_EMAIL},
                COL_USERNAME + " = ?", new String[]{username.trim()}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return username.toLowerCase(Locale.ROOT).replace(" ", ".") + "@watchlist.app";
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(password.hashCode());
        }
    }

    // ==================== MEDIA OPERATIONS ====================

    private long insertWithDb(SQLiteDatabase db, Media media) {
        ContentValues values = toContentValues(media);
        long id = db.insert(TABLE_MEDIA, null, values);
        media.setId((int) id);
        return id;
    }

    public long insertMedia(Media media) {
        SQLiteDatabase db = getWritableDatabase();
        return insertWithDb(db, media);
    }

    public int updateMedia(Media media) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = toContentValues(media);
        return db.update(TABLE_MEDIA, values, COL_ID + " = ?",
                new String[]{String.valueOf(media.getId())});
    }

    public int updateMediaLinks(int id, String posterUrl, String videoUrl) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_POSTER_URL, posterUrl != null ? posterUrl : "");
        values.put(COL_VIDEO_URL, videoUrl != null ? videoUrl : "");
        return db.update(TABLE_MEDIA, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public int deleteMedia(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_MEDIA, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public boolean existsMediaByTitleAndType(String title, String type) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_MEDIA, new String[]{COL_ID},
                "LOWER(" + COL_TITLE + ") = LOWER(?) AND " + COL_TYPE + " = ?",
                new String[]{title.trim(), type != null ? type : ""},
                null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    public Media getMediaById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_MEDIA, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        }
        return null;
    }

    public List<Media> getAllMedia() {
        List<Media> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_MEDIA, null, null, null, null, null, COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                list.add(fromCursor(cursor));
            }
        }
        return list;
    }

    private Media fromCursor(Cursor cursor) {
        return new Media(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_GENRE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
                cursor.getFloat(cursor.getColumnIndexOrThrow(COL_RATING)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_RELEASE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_REMINDER_TIME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITE)) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNOPSIS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_POSTER_URL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_VIDEO_URL))
        );
    }

    private ContentValues toContentValues(Media media) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, media.getTitle());
        values.put(COL_TYPE, media.getType());
        values.put(COL_GENRE, media.getGenre());
        values.put(COL_STATUS, media.getStatus());
        values.put(COL_RATING, media.getRating());
        values.put(COL_RELEASE_DATE, media.getReleaseDate());
        values.put(COL_REMINDER_TIME, media.getReminderTime());
        values.put(COL_FAVORITE, media.isFavorite() ? 1 : 0);
        values.put(COL_SYNOPSIS, media.getSynopsis());
        values.put(COL_POSTER_URL, media.getPosterUrl());
        values.put(COL_VIDEO_URL, media.getVideoUrl());
        return values;
    }
}
