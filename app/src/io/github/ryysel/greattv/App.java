package io.github.ryysel.greattv;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.UserManager;

/** Gives Prefs a context in every process. */
public class App extends Application {
    @Override public void onCreate() {
        super.onCreate();
        if (isUnlocked(this)) {
            Prefs.init(this);
            return;
        }
        // The :home process may outlive the activity that started it during Direct Boot.
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                unregisterReceiver(this);
                Prefs.init(App.this);
            }
        };
        registerReceiver(receiver, new IntentFilter(Intent.ACTION_USER_UNLOCKED));
        if (isUnlocked(this)) {
            unregisterReceiver(receiver);
            Prefs.init(this);
        }
    }

    static boolean isUnlocked(Context context) {
        return context.getSystemService(UserManager.class).isUserUnlocked();
    }
}
