package io.github.piotrtopa.claudekey;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

/** Settings screen: choose what the assistant gesture does, and set the app as assistant. */
public class SettingsActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.app_name);

        int pad = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        // Keep content below the status bar and above the navigation bar (edge-to-edge on Android 15+).
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(pad, pad + insets.getSystemWindowInsetTop(), pad,
                    pad + insets.getSystemWindowInsetBottom());
            return insets;
        });

        root.addView(text("Long-press power (or your assistant gesture) opens the Claude app "
                + "instead of a voice assistant.", 16));

        status = text("", 14);
        status.setPadding(0, dp(12), 0, dp(12));
        root.addView(status);

        root.addView(text("When the assistant gesture is used:", 16));
        RadioGroup group = new RadioGroup(this);
        addOption(group, 1, "Continue the last chat", ClaudeLauncher.MODE_RESUME);
        addOption(group, 2, "Always start a new chat", ClaudeLauncher.MODE_NEW);
        addOption(group, 3, "Ask each time", ClaudeLauncher.MODE_ASK);
        root.addView(group);

        Button setDefault = new Button(this);
        setDefault.setText("Set as default digital assistant");
        setDefault.setOnClickListener(v -> openAssistantSettings());
        root.addView(setDefault);

        Button test = new Button(this);
        test.setText("Test now");
        test.setOnClickListener(v -> startActivity(new Intent(this, AssistActivity.class)));
        root.addView(test);

        root.addView(text("\nOn Xiaomi/HyperOS also check Settings → Additional settings → "
                + "Gesture shortcuts → \"Launch Google Assistant\" (press and hold power button); "
                + "it starts whichever app is the default digital assistant.", 13));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        RoleManager rm = getSystemService(RoleManager.class);
        boolean isAssistant = rm != null && rm.isRoleHeld(RoleManager.ROLE_ASSISTANT);
        String s = isAssistant ? "✓ Claude Key is the default digital assistant."
                : "✗ Claude Key is not the default digital assistant yet.";
        if (!ClaudeLauncher.isInstalled(this)) s += "\n✗ The Claude app is not installed.";
        status.setText(s);
    }

    private void addOption(RadioGroup g, int id, String label, String mode) {
        RadioButton b = new RadioButton(this);
        b.setId(id);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setPadding(0, dp(8), 0, dp(8));
        g.addView(b, new RadioGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (mode.equals(ClaudeLauncher.mode(this))) b.setChecked(true);
        b.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) ClaudeLauncher.setMode(this, mode);
        });
    }

    private void openAssistantSettings() {
        // The assistant role cannot be requested with a dialog; send the user to the settings page.
        String[] actions = {
                Settings.ACTION_VOICE_INPUT_SETTINGS,
                Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                Settings.ACTION_SETTINGS,
        };
        for (String a : actions) {
            try {
                startActivity(new Intent(a));
                return;
            } catch (ActivityNotFoundException ignored) {
            }
        }
    }

    private TextView text(String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
