package com.qch.sumelauncher.ui.settings.topbar;

import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.qch.sumelauncher.R;
import com.qch.sumelauncher.persistence.PreferenceDataStoreBridge;
import com.qch.sumelauncher.persistence.PreferenceRepository;
import com.qch.sumelauncher.utils.BluetoothUtils;
import com.qch.sumelauncher.utils.WifiUtils;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class TopBarIconFragment extends PreferenceFragmentCompat {
    private static final String TAG = "TopBarIconFragment";
    @Inject
    PreferenceRepository preferenceRepository;
    private PreferenceDataStoreBridge preferenceDataStoreBridge;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        preferenceDataStoreBridge = new PreferenceDataStoreBridge(preferenceRepository);
        getPreferenceManager().setPreferenceDataStore(preferenceDataStoreBridge);
        setPreferencesFromResource(R.xml.top_bar_icon_preferences, rootKey);

        Preference wifiPref = findPreference("wifi");
        if (wifiPref != null) {
            boolean isWifiSupported = WifiUtils.isWifiSupported(requireContext());
            if (!isWifiSupported) {
                wifiPref.setEnabled(false);
                wifiPref.setDefaultValue(false);
                wifiPref.setSummary(R.string.device_not_support_this_function);
            }
        }

        Preference btPref = findPreference("bluetooth");
        if (btPref != null) {
            boolean isBtSupported = BluetoothUtils.isBluetoothSupported(requireContext());
            if (!isBtSupported) {
                btPref.setEnabled(false);
                btPref.setDefaultValue(false);
                btPref.setSummary(R.string.device_not_support_this_function);
            }
        }
    }
}