package io.github.ryysel.greattv;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

/** Launcher history only; no usage access, package removal, or changes to the user's shelf. */
final class RecentApps {
    private RecentApps() {}
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("home-recents", Context.MODE_PRIVATE);
    }
    static List<String> packages(Context c) {
        List<String> out = new ArrayList<>();
        for (String p : prefs(c).getString("packages", "").split(",")) {
            if (!p.isEmpty() && !out.contains(p)) out.add(p);
        }
        return out;
    }
    static void record(Context c, String pkg) {
        if (pkg == null || pkg.equals(c.getPackageName())) return;
        List<String> list = packages(c);
        list.remove(pkg);
        list.add(0, pkg);
        while (list.size() > 8) list.remove(list.size() - 1);
        save(c, list);
    }
    static void remove(Context c, String pkg) {
        List<String> list = packages(c);
        list.remove(pkg);
        save(c, list);
    }
    private static void save(Context c, List<String> list) {
        prefs(c).edit().putString("packages", android.text.TextUtils.join(",", list)).apply();
    }
    static List<HomeApps.Item> items(Context c) {
        List<HomeApps.Item> out = new ArrayList<>();
        for (String pkg : packages(c)) {
            try {
                android.content.pm.ApplicationInfo info = c.getPackageManager().getApplicationInfo(pkg, 0);
                if (!info.enabled) continue;
                HomeApps.Item it = HomeApps.app(pkg, String.valueOf(c.getPackageManager().getApplicationLabel(info)));
                it.symbol = "apps";
                out.add(it);
                if (out.size() == 4) break;
            } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        }
        return out;
    }
}
