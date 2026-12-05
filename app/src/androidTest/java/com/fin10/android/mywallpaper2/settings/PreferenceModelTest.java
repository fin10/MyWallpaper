package com.fin10.android.mywallpaper2.settings;

import com.fin10.android.mywallpaper2.model.WallpaperDatabase;
import android.content.Context;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

@RunWith(AndroidJUnit4.class)
public final class PreferenceModelTest {

    private static final String TEST_KEY = "_test_key";
    private static final String TEST_VALUE = "_test_value";

    private boolean initialized = false;
    private Context context;

    @Before
    public void setUp() {
        if (!initialized) {
            context = ApplicationProvider.getApplicationContext();
            WallpaperDatabase.init(context);
            initialized = true;
        }
        if (context == null) context = ApplicationProvider.getApplicationContext();
    }

    @After
    public void tearDown() {
        WallpaperDatabase.getInstance(context).getWritableDatabase().delete(
                WallpaperDatabase.PREFERENCE_TABLE, "`key`=?", new String[]{TEST_KEY});
    }

    @Test
    public void testSetValue() {
        PreferenceModel.setValue(context, TEST_KEY, TEST_VALUE);
        Assert.assertEquals(TEST_VALUE, PreferenceModel.getValue(context, TEST_KEY));
    }

    @Test
    public void testGetValue() {
        Assert.assertNull(PreferenceModel.getValue(context, TEST_KEY));
        PreferenceModel.setValue(context, TEST_KEY, TEST_VALUE);
        Assert.assertEquals(TEST_VALUE, PreferenceModel.getValue(context, TEST_KEY));
    }
}
