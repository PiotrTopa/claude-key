package io.github.piotrtopa.claudekey;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

/** Opens the Claude app, either where it was left or on a new chat. */
final class ClaudeLauncher {
    static final String CLAUDE_PACKAGE = "com.anthropic.claude";
    static final String NEW_CHAT_URL = "https://claude.ai/new";

    static final String PREFS = "settings";
    static final String KEY_MODE = "mode";
    static final String MODE_RESUME = "resume";
    static final String MODE_NEW = "new";
    static final String MODE_ASK = "ask";

    private ClaudeLauncher() {}

    static String mode(Context c) {
        return prefs(c).getString(KEY_MODE, MODE_RESUME);
    }

    static void setMode(Context c, String mode) {
        prefs(c).edit().putString(KEY_MODE, mode).apply();
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean isInstalled(Context c) {
        return c.getPackageManager().getLaunchIntentForPackage(CLAUDE_PACKAGE) != null;
    }

    /** Bring the Claude task to the front unchanged, so the last open chat is shown. */
    static boolean resume(Context c) {
        Intent i = c.getPackageManager().getLaunchIntentForPackage(CLAUDE_PACKAGE);
        if (i == null) return notInstalled(c);
        // Same flags the home screen uses: an existing task is resumed as it was.
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        return start(c, i);
    }

    /** Open a fresh chat through the app link the Claude app registers for claude.ai/new. */
    static boolean newChat(Context c) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(NEW_CHAT_URL));
        i.setPackage(CLAUDE_PACKAGE);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (start(c, i)) return true;
        return resume(c); // older app versions without the link: at least open the app
    }

    private static boolean start(Context c, Intent i) {
        try {
            c.startActivity(i);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    private static boolean notInstalled(Context c) {
        Toast.makeText(c, "Claude app is not installed", Toast.LENGTH_LONG).show();
        return false;
    }
}
