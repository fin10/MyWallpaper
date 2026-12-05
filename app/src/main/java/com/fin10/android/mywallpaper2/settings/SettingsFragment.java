package com.fin10.android.mywallpaper2.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import com.fin10.android.mywallpaper2.R;
import com.fin10.android.mywallpaper2.drive.LoginActivity;
import com.fin10.android.mywallpaper2.drive.SyncManager;
import com.fin10.android.mywallpaper2.live.LiveWallpaperService;
import com.fin10.android.mywallpaper2.live.WallpaperChangeScheduler;
import com.google.android.material.snackbar.Snackbar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

public final class SettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SettingsFragment.class);

    private Snackbar mSnackBar;
    private ActivityResultLauncher<Intent> loginLauncher;
    private ActivityResultLauncher<Intent> logoutLauncher;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loginLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Context context = requireContext();
                LOGGER.info("Google Drive connected. Enabling backup and starting initial sync.");
                PreferenceModel.setSyncEnabled(context, true);
                SwitchPreferenceCompat pref = findPreference(getString(R.string.pref_key_sync_enabled));
                if (pref != null) pref.setChecked(true);
                SyncManager.start(context);
                SyncManager.sync(context);
            } else {
                LOGGER.warn("Google Drive connection was not completed (activity result: {}).", result.getResultCode());
                Toast.makeText(requireContext(), R.string.drive_authorization_failed, Toast.LENGTH_LONG).show();
            }
        });
        logoutLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Context context = requireContext();
                PreferenceModel.setSyncEnabled(context, false);
                SwitchPreferenceCompat pref = findPreference(getString(R.string.pref_key_sync_enabled));
                if (pref != null) pref.setChecked(false);
                SyncManager.stop(context);
            }
        });
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.settings);

        Context context = getActivity();
        SwitchPreferenceCompat switchPreference = findPreference(getString(R.string.pref_key_auto_change_enabled));
        switchPreference.setIconSpaceReserved(false);
        switchPreference.setChecked(PreferenceModel.isAutoChangeEnabled(context));
        switchPreference.setOnPreferenceChangeListener(this);

        PeriodPreference periodPreference = findPreference(getString(R.string.pref_key_auto_change_period));
        periodPreference.setPeriod(PreferenceModel.getPeriod(context));
        periodPreference.setOnPreferenceChangeListener(this);

        switchPreference = findPreference(getString(R.string.pref_key_sync_enabled));
        switchPreference.setIconSpaceReserved(false);
        switchPreference.setChecked(PreferenceModel.isSyncEnabled(context));
        switchPreference.setOnPreferenceChangeListener(this);
    }

    @Override
    public void onViewCreated(@NonNull View rootView, Bundle savedInstanceState) {
        super.onViewCreated(rootView, savedInstanceState);
        rootView.post(() -> {
            if (!isAdded() || getView() != rootView) return;
            Activity activity = getActivity();
            if (activity == null) return;

            View anchor = activity.findViewById(R.id.coordinator_layout);
            if (anchor == null) anchor = rootView;
            mSnackBar = Snackbar.make(anchor, R.string.it_needs_to_set_live_wallpaper, Snackbar.LENGTH_SHORT);
            mSnackBar.setActionTextColor(ActivityCompat.getColor(activity, R.color.primary));
            mSnackBar.setAction(R.string.set, view -> {
                startActivity(LiveWallpaperService.getIntentForSetLiveWallpaper());
                mSnackBar.dismiss();
            });
        });
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        String key = preference.getKey();
        LOGGER.debug("{}, newValue:{}", key, newValue);
        if (TextUtils.equals(key, getString(R.string.pref_key_auto_change_enabled))) {
            boolean value = (boolean) newValue;
            if (value) {
                if (!LiveWallpaperService.isSet(getActivity())) {
                    if (!mSnackBar.isShown()) mSnackBar.show();
                    return false;
                } else {
                    WallpaperChangeScheduler.stop(getActivity());
                    WallpaperChangeScheduler.start(getActivity(), PreferenceModel.getInterval(getActivity()));
                }
            } else {
                WallpaperChangeScheduler.stop(getActivity());
            }
        } else if (TextUtils.equals(key, getString(R.string.pref_key_auto_change_period)) && preference.isEnabled()) {
            WallpaperChangeScheduler.stop(getActivity());
            WallpaperChangeScheduler.start(getActivity(), PreferenceModel.getInterval((int) newValue));
        } else if (TextUtils.equals(key, getString(R.string.pref_key_sync_enabled))) {
            boolean value = (boolean) newValue;
            if (value) loginLauncher.launch(LoginActivity.createLoginIntent(requireContext()));
            else logoutLauncher.launch(LoginActivity.createLogoutIntent(requireContext()));
            return false;
        }

        PreferenceModel.setValue(requireContext(), key, String.valueOf(newValue));
        return true;
    }
}
