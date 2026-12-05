package com.fin10.android.mywallpaper2.tutorial;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.fin10.android.mywallpaper2.R;
import com.fin10.android.mywallpaper2.live.LiveWallpaperService;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.viewpager2.widget.ViewPager2;

public final class LiveWallpaperTutorialFragment extends TutorialFragment {

    private Button mSetLiveWallpaperButton;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.tutorial_live_wallpaper_layout, container, false);
        mSetLiveWallpaperButton = root.findViewById(R.id.set_live_wallpaper_button);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        Activity activity = getActivity();
        if (activity == null) return;

        if (LiveWallpaperService.isSet(activity)) {
            mSetLiveWallpaperButton.setText(R.string.completed);
            mSetLiveWallpaperButton.setTextColor(ActivityCompat.getColor(getActivity(), R.color.primary_text));
            mSetLiveWallpaperButton.setEnabled(false);

            ViewPager2 viewPager = activity.findViewById(R.id.view_pager);
            if (viewPager != null && viewPager.getCurrentItem() == 3) {
                viewPager.post(() -> viewPager.setCurrentItem(4, true));
            }
        } else {
            mSetLiveWallpaperButton.setText(R.string.set_live_wallpaper);
            mSetLiveWallpaperButton.setTextColor(Color.WHITE);
            mSetLiveWallpaperButton.setEnabled(true);
        }
    }
}
