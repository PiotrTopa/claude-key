package io.github.piotrtopa.claudekey;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.os.Bundle;

/**
 * Invisible activity started by the system assistant gesture (long-press power,
 * corner swipe, ...). It opens the Claude app and finishes immediately.
 */
public class AssistActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setShowWhenLocked(true);

        KeyguardManager km = getSystemService(KeyguardManager.class);
        if (km != null && km.isKeyguardLocked()) {
            // Ask for unlock first; Claude cannot be shown over the lock screen.
            km.requestDismissKeyguard(this, new KeyguardManager.KeyguardDismissCallback() {
                @Override public void onDismissSucceeded() { proceed(); }
                @Override public void onDismissCancelled() { finish(); }
                @Override public void onDismissError() { finish(); }
            });
        } else {
            proceed();
        }
    }

    private void proceed() {
        String mode = ClaudeLauncher.mode(this);
        if (ClaudeLauncher.MODE_ASK.equals(mode)) {
            ask();
            return;
        }
        if (ClaudeLauncher.MODE_NEW.equals(mode)) {
            ClaudeLauncher.newChat(this);
        } else {
            ClaudeLauncher.resume(this);
        }
        finishQuietly();
    }

    private void ask() {
        new AlertDialog.Builder(this)
                .setTitle("Claude")
                .setItems(new CharSequence[] {"Continue last chat", "New chat"}, (d, which) -> {
                    if (which == 0) ClaudeLauncher.resume(this);
                    else ClaudeLauncher.newChat(this);
                    finishQuietly();
                })
                .setOnCancelListener(d -> finishQuietly())
                .show();
    }

    private void finishQuietly() {
        finish();
        overridePendingTransition(0, 0);
    }
}
