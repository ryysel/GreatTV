package io.github.ryysel.greattv;

import android.util.Log;

/** The app's log (adb logcat -s GreatTV). Never logs keys. */
final class AppLog {
    private AppLog() {}

    static void w(String message) {
        Log.i("GreatTV", message);
    }
}
