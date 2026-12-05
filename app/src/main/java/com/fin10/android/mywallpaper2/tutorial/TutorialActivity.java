package com.fin10.android.mywallpaper2.tutorial;

import android.animation.ArgbEvaluator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import com.fin10.android.mywallpaper2.MainActivity;
import com.fin10.android.mywallpaper2.R;
import com.fin10.android.mywallpaper2.live.LiveWallpaperService;
import com.fin10.android.mywallpaper2.settings.PreferenceModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

public final class TutorialActivity extends FragmentActivity {

    private final ArgbEvaluator mEvaluator = new ArgbEvaluator();
    private TutorialPageAdapter mAdapter;
    private ViewPager2 mViewPager;
    private ViewPager2.OnPageChangeCallback pageChangeCallback;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial);
        mAdapter = new TutorialPageAdapter(this);

        mViewPager = findViewById(R.id.view_pager);
        mViewPager.setAdapter(mAdapter);
        pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                int from = mAdapter.getColor(position);
                int to = mAdapter.getColor(position + 1);
                int color = (int) mEvaluator.evaluate(positionOffset, from, to);
                mViewPager.getBackground().setTint(color);
            }
        };
        mViewPager.registerOnPageChangeCallback(pageChangeCallback);

        TabLayout indicator = findViewById(R.id.indicator);
        new TabLayoutMediator(indicator, mViewPager, (tab, position) -> { }).attach();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mViewPager.unregisterOnPageChangeCallback(pageChangeCallback);
    }

    public void onClick(View view) {
        if (view.getId() == R.id.start_button) {
            startActivity(new Intent(this, MainActivity.class));
            PreferenceModel.setTutorialEnabled(this, false);
            finish();
        } else if (view.getId() == R.id.set_live_wallpaper_button) {
            startActivity(LiveWallpaperService.getIntentForSetLiveWallpaper());
        }
    }

    private static final class TutorialPageAdapter extends FragmentStateAdapter {

        private final List<Integer> mColors = new ArrayList<>();

        TutorialPageAdapter(FragmentActivity activity) {
            super(activity);
            mColors.add(0xFF37AFBF);
            mColors.add(0xff208DB6);
            mColors.add(0xff8050FF);
            mColors.add(0xff009688);
            mColors.add(0xff446EB6);
        }

        @ColorInt
        int getColor(int position) {
            if (mColors.size() > position) {
                return mColors.get(position);
            }

            return Color.BLACK;
        }

        @Override
        public int getItemCount() {
            return mColors.size();
        }

        @NonNull
        @Override
        public androidx.fragment.app.Fragment createFragment(int position) {
            TutorialFragment fragment;
            Bundle args = new Bundle();
            switch (position) {
                case 0: {
                    fragment = new TutorialFragment();
                    args.putInt(TutorialFragment.Argument.LAYOUT_ID, R.layout.tutorial_1_layout);
                    fragment.setArguments(args);
                    return fragment;
                }
                case 1: {
                    fragment = new TutorialFragment();
                    args.putInt(TutorialFragment.Argument.LAYOUT_ID, R.layout.tutorial_2_layout);
                    fragment.setArguments(args);
                    return fragment;
                }
                case 2: {
                    fragment = new TutorialFragment();
                    args.putInt(TutorialFragment.Argument.LAYOUT_ID, R.layout.tutorial_3_layout);
                    fragment.setArguments(args);
                    return fragment;
                }
                case 3: {
                    return new LiveWallpaperTutorialFragment();
                }
                case 4: {
                    return new AutoChangeTutorialFragment();
                }
                default:
                    fragment = new TutorialFragment();
                    break;
            }

            return fragment;
        }
    }
}
