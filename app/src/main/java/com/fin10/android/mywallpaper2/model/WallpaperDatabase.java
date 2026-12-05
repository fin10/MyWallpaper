package com.fin10.android.mywallpaper2.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.apache.commons.io.FileUtils;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/** SQLite storage for wallpapers and app preferences. */
public final class WallpaperDatabase extends SQLiteOpenHelper {

    static final String NAME = "WallpaperDatabase";
    static final int VERSION = 4;
    static final String WALLPAPER_TABLE = "WallpaperModel";
    public static final String PREFERENCE_TABLE = "PreferenceModel";

    private static WallpaperDatabase instance;
    private final Context appContext;
    private boolean cleanLegacyWallpaperFiles;

    private WallpaperDatabase(@NonNull Context context) {
        super(context, NAME + ".db", null, VERSION);
        appContext = context.getApplicationContext();
    }

    public static synchronized void init(@NonNull Context context) {
        if (instance == null) {
            instance = new WallpaperDatabase(context.getApplicationContext());
            instance.getWritableDatabase();
        }
    }

    @NonNull
    public static synchronized WallpaperDatabase getInstance(@NonNull Context context) {
        if (instance == null) init(context);
        return instance;
    }

    @NonNull
    public static synchronized WallpaperDatabase getInstance() {
        if (instance == null) throw new IllegalStateException("WallpaperDatabase has not been initialized.");
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createWallpaperTable(db);
        createPreferenceTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createPreferenceTable(db);
            Map<String, ?> preferences = PreferenceManager.getDefaultSharedPreferences(getContext()).getAll();
            for (Map.Entry<String, ?> entry : preferences.entrySet()) {
                ContentValues values = new ContentValues();
                values.put("key", entry.getKey());
                values.put("value", String.valueOf(entry.getValue()));
                db.insertWithOnConflict(PREFERENCE_TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
        }
        if (oldVersion < 3) {
            // Version 3 switched the wallpaper primary key to the original creation timestamp.
            if (tableExists(db, WALLPAPER_TABLE)) {
                db.execSQL("ALTER TABLE " + WALLPAPER_TABLE + " RENAME TO " + WALLPAPER_TABLE + "_old");
                createWallpaperTable(db);
                db.execSQL("INSERT INTO " + WALLPAPER_TABLE + " (_id, image_path, synced) " +
                        "SELECT creation_time, image_path, 0 FROM " + WALLPAPER_TABLE + "_old");
                db.execSQL("DROP TABLE " + WALLPAPER_TABLE + "_old");
            } else {
                createWallpaperTable(db);
            }
        }
        if (oldVersion < 4) {
            migrateWallpaperFiles(db);
            cleanLegacyWallpaperFiles = true;
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!cleanLegacyWallpaperFiles) return;

        File wallpaperDirectory = new File(appContext.getFilesDir(), "wallpapers");
        try {
            try (Cursor cursor = db.query(WALLPAPER_TABLE, new String[]{"_id", "image_path"},
                    null, null, null, null, null)) {
                while (cursor.moveToNext()) {
                    File image = new File(cursor.getString(1));
                    if (image.isFile() && image.getParentFile() != null &&
                            image.getParentFile().equals(wallpaperDirectory)) {
                        new File(appContext.getFilesDir(), cursor.getLong(0) + ".png").delete();
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Cleanup is best-effort; migrated files are already in the configured FileProvider directory.
        } finally {
            cleanLegacyWallpaperFiles = false;
        }
    }

    private static void createWallpaperTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + WALLPAPER_TABLE +
                " (_id INTEGER PRIMARY KEY, image_path TEXT NOT NULL, synced INTEGER NOT NULL DEFAULT 0)");
    }

    private static void createPreferenceTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + PREFERENCE_TABLE +
                " (`key` TEXT PRIMARY KEY NOT NULL, `value` TEXT)");
    }

    private static boolean tableExists(SQLiteDatabase db, String tableName) {
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", new String[]{tableName})) {
            return cursor.moveToFirst();
        }
    }

    private void migrateWallpaperFiles(SQLiteDatabase db) {
        File wallpaperDirectory = new File(appContext.getFilesDir(), "wallpapers");
        if (!wallpaperDirectory.isDirectory() && !wallpaperDirectory.mkdirs()) {
            throw new IllegalStateException("Unable to create wallpaper directory: " + wallpaperDirectory);
        }

        try (Cursor cursor = db.query(WALLPAPER_TABLE, new String[]{"_id", "image_path"},
                null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                File source = new File(cursor.getString(1));
                File destination = new File(wallpaperDirectory, id + ".png");
                if (source.equals(destination)) continue;
                if (!source.isFile()) continue;
                if (!destination.exists()) FileUtils.copyFile(source, destination);

                ContentValues values = new ContentValues();
                values.put("image_path", destination.getAbsolutePath());
                db.update(WALLPAPER_TABLE, values, "_id=?", new String[]{String.valueOf(id)});
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to migrate wallpaper files.", e);
        }
    }

    private Context getContext() {
        return appContext;
    }
}
