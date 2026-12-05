package com.fin10.android.mywallpaper2.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.SeekBar;

import com.fin10.android.mywallpaper2.R;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

public final class PeriodPreference extends Preference implements SeekBar.OnSeekBarChangeListener {

    private int mPeriod;

    public PeriodPreference(Context context) {
        super(context);
        init();
    }

    public PeriodPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PeriodPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public PeriodPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    private void init() {
        setLayoutResource(R.layout.preference_auto_change_period);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        SeekBar seekBar = (SeekBar) holder.findViewById(R.id.seek_bar);
        seekBar.setProgress(mPeriod);
        seekBar.setOnSeekBarChangeListener(this);
    }

    @Override
    protected void onSetInitialValue(@Nullable Object defaultValue) {
        setPeriod(getPersistedInt(mPeriod));
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (!callChangeListener(progress)) {
            seekBar.setProgress(mPeriod);
            return;
        }

        setPeriod(progress);
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }

    void setPeriod(int period) {
        final boolean changed = mPeriod != period;
        if (changed) {
            mPeriod = period;
            persistInt(period);
            notifyDependencyChange(shouldDisableDependents());
            notifyChanged();
        }
    }

    interface Period {
        int SOMETIMES = 0;
        int USUALLY = 1;
        int FREQUENTLY = 2;
    }
}
