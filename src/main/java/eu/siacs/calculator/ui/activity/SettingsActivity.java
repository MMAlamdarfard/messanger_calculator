package eu.siacs.calculator.ui.activity;

import android.app.Notification;
import android.os.Bundle;
import android.view.WindowManager;

import androidx.databinding.DataBindingUtil;
import androidx.preference.PreferenceFragmentCompat;

import com.google.common.collect.ImmutableSet;

import eu.siacs.calculator.R;
import eu.siacs.calculator.databinding.ActivitySettingsBinding;
import eu.siacs.calculator.ui.Activities;
import eu.siacs.calculator.ui.XmppActivity;
import eu.siacs.calculator.ui.fragment.settings.MainSettingsFragment;
import eu.siacs.calculator.ui.fragment.settings.NotificationsSettingsFragment;
import eu.siacs.calculator.ui.fragment.settings.XmppPreferenceFragment;

import java.util.Collections;

public class SettingsActivity extends XmppActivity {

    @Override
    protected void refreshUiReal() {}

    @Override
    protected void onBackendConnected() {
        final var fragmentManager = getSupportFragmentManager();
        final var currentFragment = fragmentManager.findFragmentById(R.id.fragment_container);
        if (currentFragment instanceof XmppPreferenceFragment xmppPreferenceFragment) {
            xmppPreferenceFragment.onBackendConnected();
        }
    }

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        final ActivitySettingsBinding binding =
                DataBindingUtil.setContentView(this, R.layout.activity_settings);
        setSupportActionBar(binding.materialToolbar);
        Activities.setStatusAndNavigationBarColors(this, binding.getRoot());

        final var intent = getIntent();
        final var categories = intent == null ? Collections.emptySet() : intent.getCategories();
        final PreferenceFragmentCompat preferenceFragment;
        if (ImmutableSet.of(Notification.INTENT_CATEGORY_NOTIFICATION_PREFERENCES)
                .equals(categories)) {
            preferenceFragment = new NotificationsSettingsFragment();
        } else {
            preferenceFragment = new MainSettingsFragment();
        }

        final var fragmentManager = getSupportFragmentManager();
        final var currentFragment = fragmentManager.findFragmentById(R.id.fragment_container);
        if (currentFragment == null) {
            fragmentManager
                    .beginTransaction()
                    .replace(R.id.fragment_container, preferenceFragment)
                    .commit();
        }
        binding.materialToolbar.setNavigationOnClickListener(
                view -> {
                    if (fragmentManager.getBackStackEntryCount() == 0) {
                        finish();
                    } else {
                        fragmentManager.popBackStack();
                    }
                });
    }
}
