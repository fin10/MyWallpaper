package com.fin10.android.mywallpaper2.model;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;


import org.apache.commons.io.FileUtils;
import org.greenrobot.eventbus.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class WallpaperModel {

    private static final Logger LOGGER = LoggerFactory.getLogger(WallpaperModel.class);

    private long id;

    private String imagePath;

    private boolean synced;

    @NonNull
    public static List<WallpaperModel> getModels() {
        return queryModels(WallpaperDatabase.getInstance()
                .getReadableDatabase());
    }

    @Nullable
    public static WallpaperModel getModel(long id) {
        return queryModel(WallpaperDatabase.getInstance()
                .getReadableDatabase(), id);
    }

    @NonNull
    public static WallpaperModel addModel(@NonNull Context context, @NonNull File file) throws IOException {
        return addModel(context, System.currentTimeMillis(), file, false);
    }

    @NonNull
    public static WallpaperModel addModel(@NonNull Context context, long id, @NonNull File src, boolean synced) throws IOException {
        File wallpaperDirectory = new File(context.getFilesDir(), "wallpapers");
        if (!wallpaperDirectory.isDirectory() && !wallpaperDirectory.mkdirs()) {
            throw new IOException("Unable to create wallpaper directory: " + wallpaperDirectory);
        }
        File dest = new File(wallpaperDirectory, id + ".png");
        FileUtils.copyFile(src, dest);

        WallpaperModel model = new WallpaperModel();
        model.setId(id);
        model.setSynced(synced);
        model.setImagePath(dest.getAbsolutePath());

        ContentValues values = new ContentValues();
        values.put("_id", model.id);
        values.put("image_path", model.imagePath);
        values.put("synced", model.synced ? 1 : 0);
        WallpaperDatabase.getInstance(context).getWritableDatabase()
                .insertOrThrow(WallpaperDatabase.WALLPAPER_TABLE, null, values);
        EventBus.getDefault().post(new AddEvent(model));

        return model;
    }

    public static void removeModel(@NonNull WallpaperModel model) {
        File file = new File(model.getImagePath());
        boolean result = file.delete();
        if (!result) {
            LOGGER.error("failed to delete. {}", model.getImagePath());
            return;
        }

        long id = model.getId();
        WallpaperDatabase.getInstance().getWritableDatabase().delete(
                WallpaperDatabase.WALLPAPER_TABLE, "_id=?", new String[]{String.valueOf(id)});
        EventBus.getDefault().post(new RemoveEvent(id));
    }

    @Nullable
    public static WallpaperModel sample() {
        List<WallpaperModel> models = getModels();
        if (models.isEmpty()) return null;

        Collections.shuffle(models);
        return models.get(0);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getImagePath() {
        return imagePath;
    }

    void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isSynced() {
        return synced;
    }

    public void setSynced(boolean synced) {
        this.synced = synced;
    }

    public void update() {
        ContentValues values = new ContentValues();
        values.put("image_path", imagePath);
        values.put("synced", synced ? 1 : 0);
        boolean result = WallpaperDatabase.getInstance().getWritableDatabase().update(
                WallpaperDatabase.WALLPAPER_TABLE, values, "_id=?", new String[]{String.valueOf(id)}) > 0;
        if (result) EventBus.getDefault().post(new UpdateEvent(this));
    }

    @NonNull
    private static List<WallpaperModel> queryModels(@NonNull SQLiteDatabase db) {
        List<WallpaperModel> models = new java.util.ArrayList<>();
        try (Cursor cursor = db.query(WallpaperDatabase.WALLPAPER_TABLE,
                new String[]{"_id", "image_path", "synced"}, null, null, null, null, "_id DESC")) {
            while (cursor.moveToNext()) models.add(readModel(cursor));
        }
        return models;
    }

    @Nullable
    private static WallpaperModel queryModel(@NonNull SQLiteDatabase db, long id) {
        try (Cursor cursor = db.query(WallpaperDatabase.WALLPAPER_TABLE,
                new String[]{"_id", "image_path", "synced"}, "_id=?", new String[]{String.valueOf(id)},
                null, null, null)) {
            return cursor.moveToFirst() ? readModel(cursor) : null;
        }
    }

    @NonNull
    private static WallpaperModel readModel(@NonNull Cursor cursor) {
        WallpaperModel model = new WallpaperModel();
        model.id = cursor.getLong(0);
        model.imagePath = cursor.getString(1);
        model.synced = cursor.getInt(2) != 0;
        return model;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        WallpaperModel model = (WallpaperModel) o;

        return getId() == model.getId();
    }

    @Override
    public int hashCode() {
        return Long.hashCode(getId());
    }

    public static final class AddEvent {

        @NonNull
        public final WallpaperModel model;

        private AddEvent(@NonNull WallpaperModel model) {
            this.model = model;
        }
    }

    public static final class UpdateEvent {

        @NonNull
        public final WallpaperModel model;

        private UpdateEvent(@NonNull WallpaperModel model) {
            this.model = model;
        }
    }

    public static final class RemoveEvent {

        public final long id;

        private RemoveEvent(long id) {
            this.id = id;
        }
    }
}
