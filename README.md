# Claude Key

**Long-press power → the Claude app, right where you left off.**

The Claude app can already be your phone's assistant, but that opens voice mode.
Claude Key just opens the app — your last chat, or a new one. No voice, no overlay.

<p align="center"><img src="docs/demo.gif" width="320" alt="Long-press power opens Claude: continue last chat, or new chat"></p>

A tiny Android app (17 KB, no dependencies, no permissions) that takes the
**assistant gesture** — long-press of the power button, corner swipe, etc. —
and hands it to the **Claude app**.

| Mode (set in the app)   | What the gesture does                                  |
|-------------------------|--------------------------------------------------------|
| Continue the last chat  | Resumes the Claude app where you left it (default)     |
| Always start a new chat | Opens `https://claude.ai/new` in the Claude app        |
| Ask each time           | Small dialog: *Continue last chat* / *New chat*        |

If the phone is locked, it asks you to unlock first.

> Unofficial. Not affiliated with or endorsed by Anthropic. It only launches the
> official Claude app (`com.anthropic.claude`), which must be installed.

## Install

1. Download `claude-key.apk` from the [Releases](../../releases) page (or build it, below).
2. Open it from the **Files** app and install. (Opening it straight from some
   apps, e.g. Termux, can give "There was a problem while parsing the package";
   the Files app works.)
3. Open **Claude Key** → **Set as default digital assistant** → pick *Claude Key*.
4. Make sure long-press power starts the assistant:
   - Stock Android / Pixel: Settings → System → Gestures → Press and hold power button → Digital assistant.
   - Xiaomi / HyperOS: Settings → Additional settings → Gesture shortcuts →
     *Launch Google Assistant* → press and hold power button (it launches whatever
     the default digital assistant is).

Tested on a POCO F6, HyperOS 3 / Android 16. Requires Android 10+.

## How it works

The app has one invisible activity that handles `android.intent.action.ASSIST`,
which makes it eligible for the *Digital assistant* role. When started it either
launches Claude's launcher intent with `FLAG_ACTIVITY_NEW_TASK |
FLAG_ACTIVITY_RESET_TASK_IF_NEEDED` (the same thing the home screen does, so the
existing task — your last chat — comes back) or sends `ACTION_VIEW
https://claude.ai/new` to the Claude package, then finishes.

## Build

Plain SDK tools, no Gradle. Needs JDK 17+ and an Android SDK with
`platforms;android-36` and `build-tools;36.1.0`:

```sh
sdkmanager "platforms;android-36" "build-tools;36.1.0"
ANDROID_HOME=~/Android/Sdk ./build.sh      # -> build/claude-key.apk
```

Signs with `~/.android/debug.keystore` (created if missing); override with
`KEYSTORE`, `KS_PASS`, `KS_ALIAS`.

## License

MIT
