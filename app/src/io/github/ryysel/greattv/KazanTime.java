package io.github.ryysel.greattv;

import java.util.Calendar;
import java.util.TimeZone;

/** Calendar seasons and daylight at Kazan, independent of the TV's configured timezone. */
final class KazanTime {
    static final int WINTER = 0, SPRING = 1, SUMMER = 2, AUTUMN = 3;
    static final int NIGHT = 0, MORNING = 1, DAY = 2, EVENING = 3;
    final int season, phase;
    final float daylight;
    final boolean night;

    private static Calendar calendar(long now) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Europe/Moscow"));
        c.setTimeInMillis(now);
        return c;
    }

    static int seasonForMonth(int month) {
        return month == 12 || month <= 2 ? WINTER : month <= 5 ? SPRING : month <= 8 ? SUMMER : AUTUMN;
    }

    KazanTime(long now, long sunrise, long sunset) {
        Calendar c = calendar(now);
        season = seasonForMonth(c.get(Calendar.MONTH) + 1);
        double hour = c.get(Calendar.HOUR_OF_DAY) + c.get(Calendar.MINUTE) / 60.0;
        double rise, set;
        if (sunset > sunrise && Math.abs(now - sunrise) < 36 * 3600_000L
                && Math.abs(now - sunset) < 36 * 3600_000L) {
            Calendar s = (Calendar)c.clone();
            s.setTimeInMillis(sunrise);
            rise = s.get(Calendar.HOUR_OF_DAY) + s.get(Calendar.MINUTE) / 60.0;
            s.setTimeInMillis(sunset);
            set = s.get(Calendar.HOUR_OF_DAY) + s.get(Calendar.MINUTE) / 60.0;
        } else {
            // Approximate solar noon and day length for Kazan (55.8 N, 49.1 E), offline fallback.
            double decl = Math.toRadians(23.44 * Math.sin(2 * Math.PI * (c.get(Calendar.DAY_OF_YEAR) - 81) / 365.25));
            double lat = Math.toRadians(55.796127);
            double cos = (Math.sin(Math.toRadians(-0.833)) - Math.sin(lat) * Math.sin(decl)) / (Math.cos(lat) * Math.cos(decl));
            double half = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, cos)))) / 15;
            double noon = 12 + 3 - 49.106414 / 15;
            rise = noon - half;
            set = noon + half;
        }
        night = hour < rise || hour >= set;
        phase = hour < rise - 0.6 || hour >= set + 1 ? NIGHT
                : hour < rise + 2 ? MORNING : hour < set - 1.5 ? DAY : EVENING;
        daylight = phase == NIGHT ? 0 : phase == MORNING ? 0.55f : phase == EVENING ? 0.32f : 1;
    }

    int key() { return season * 4 + phase; }
}
