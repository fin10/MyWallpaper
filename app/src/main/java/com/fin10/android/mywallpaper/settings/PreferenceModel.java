package com.fin10.android.mywallpaper.settings;

import android.app.AlarmManager;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.text.TextUtils;

import com.fin10.android.mywallpaper.R;
import com.fin10.android.mywallpaper.model.WallpaperDatabase;
import com.fin10.android.mywallpaper.model.WallpaperDatabase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class PreferenceModel {

    public static void setValue(@NonNull Context context, @NonNull String key, @NonNull String value) {
        ContentValues values = new ContentValues();
        values.put("key", key);
        values.put("value", value);
        WallpaperDatabase.getInstance(context).getWritableDatabase().insertWithOnConflict(
                WallpaperDatabase.PREFERENCE_TABLE, null, values, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE);
    }

    @Nullable
    static String getValue(@NonNull Context context, @NonNull String key) {
        try (Cursor cursor = WallpaperDatabase.getInstance(context).getReadableDatabase().query(
                WallpaperDatabase.PREFERENCE_TABLE, new String[]{"value"}, "`key`=?",
                new String[]{key}, null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    public static long getCurrentWallpaper(@NonNull Context context) {
        String value = getValue(context, context.getString(R.string.pref_key_current_wallpaper_id));
        return TextUtils.isEmpty(value) ? -1 : Long.parseLong(value);
    }

    public static void setCurrentWallpaper(@NonNull Context context, long id) {
        String key = context.getString(R.string.pref_key_current_wallpaper_id);
        PreferenceModel.setValue(context, key, Long.toString(id));
    }

    public static void setTutorialEnabled(@NonNull Context context, boolean enabled) {
        PreferenceModel.setValue(context, context.getString(R.string.pref_key_tutorial_enabled), Boolean.toString(enabled));
    }

    public static boolean isTutorialEnabled(@NonNull Context context) {
        String value = getValue(context, context.getString(R.string.pref_key_tutorial_enabled));
        return TextUtils.isEmpty(value) || Boolean.parseBoolean(value);
    }

    public static void setAutoChangeEnabled(@NonNull Context context, boolean enabled) {
        PreferenceModel.setValue(context, context.getString(R.string.pref_key_auto_change_enabled), Boolean.toString(enabled));
    }

    public static boolean isAutoChangeEnabled(@NonNull Context context) {
        String value = getValue(context, context.getString(R.string.pref_key_auto_change_enabled));
        return !TextUtils.isEmpty(value) && Boolean.parseBoolean(value);
    }

    public static void setSyncEnabled(@NonNull Context context, boolean enabled) {
        PreferenceModel.setValue(context, context.getString(R.string.pref_key_sync_enabled), Boolean.toString(enabled));
    }

    public static boolean isSyncEnabled(@NonNull Context context) {
        String value = getValue(context, context.getString(R.string.pref_key_sync_enabled));
        return !TextUtils.isEmpty(value) && Boolean.parseBoolean(value);
    }

    public static void setPeriod(@NonNull Context context, int period) {
        PreferenceModel.setValue(context, context.getString(R.string.pref_key_auto_change_period), Integer.toString(period));
    }

    public static int getPeriod(Context context) {
        String value = getValue(context, context.getString(R.string.pref_key_auto_change_period));
        return TextUtils.isEmpty(value) ? PeriodPreference.Period.USUALLY : Integer.parseInt(value);
    }

    public static long getInterval(@NonNull Context context) {
        return getInterval(getPeriod(context));
    }

    public static long getInterval(int period) {
        long interval = AlarmManager.INTERVAL_DAY;
        switch (period) {
            case PeriodPreference.Period.SOMETIMES:
                interval = AlarmManager.INTERVAL_HALF_DAY;
                break;
            case PeriodPreference.Period.USUALLY:
                interval = AlarmManager.INTERVAL_HOUR;
                break;
            case PeriodPreference.Period.FREQUENTLY:
                interval = AlarmManager.INTERVAL_FIFTEEN_MINUTES;
                break;
        }

        return interval;
    }
}
