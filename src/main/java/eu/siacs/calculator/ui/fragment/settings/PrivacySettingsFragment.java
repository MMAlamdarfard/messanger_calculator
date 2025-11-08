package eu.siacs.calculator.ui.fragment.settings;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.SwitchPreferenceCompat;

import eu.siacs.calculator.AppSettings;
import eu.siacs.calculator.R;

public class PrivacySettingsFragment extends XmppPreferenceFragment {

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.preferences_privacy, rootKey);
        final SwitchPreferenceCompat crash = findPreference(AppSettings.SEND_CRASH_REPORTS);

        if(crash!=null){
            Log.d("TAGG", "onCreatePreferences: "+crash);
            crash.setChecked(false);
            crash.setVisible(false);

        }

    }

    @Override
    protected void onSharedPreferenceChanged(@NonNull String key) {
        super.onSharedPreferenceChanged(key);
        switch (key) {
            case AppSettings.AWAY_WHEN_SCREEN_IS_OFF, AppSettings.MANUALLY_CHANGE_PRESENCE -> {
                requireService().toggleScreenEventReceiver();
                requireService().refreshAllPresences();
            }
            case AppSettings.CONFIRM_MESSAGES,
                    AppSettings.BROADCAST_LAST_ACTIVITY,
                    AppSettings.ALLOW_MESSAGE_CORRECTION,
                    AppSettings.DND_ON_SILENT_MODE,
                    AppSettings.TREAT_VIBRATE_AS_SILENT -> {
                requireService().refreshAllPresences();
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        requireActivity().setTitle(R.string.pref_privacy);
    }
}
