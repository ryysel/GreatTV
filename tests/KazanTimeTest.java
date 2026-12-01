package io.github.ryysel.greattv;
import java.util.Calendar;
import java.util.TimeZone;
public final class KazanTimeTest {
    private static long at(int month, int hour) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Europe/Moscow"));
        c.clear(); c.set(2026, month - 1, 15, hour, 0, 0); return c.getTimeInMillis();
    }
    public static void main(String[] args) {
        int[] months = {1, 4, 7, 10};
        for (int i = 0; i < months.length; i++) {
            if (new KazanTime(at(months[i], 12), 0, 0).season != i) throw new AssertionError("season");
            if (new KazanTime(at(months[i], 12), 0, 0).phase != KazanTime.DAY) throw new AssertionError("noon");
            if (new KazanTime(at(months[i], 0), 0, 0).phase != KazanTime.NIGHT) throw new AssertionError("midnight");
        }
        long rise = at(10, 6), set = at(10, 17);
        if (new KazanTime(rise, rise, set).night || !new KazanTime(set, rise, set).night)
            throw new AssertionError("auto theme must switch at sunrise and sunset");
        if (new KazanTime(at(1, 12), 0, 0).night || !new KazanTime(at(7, 0), 0, 0).night)
            throw new AssertionError("offline Kazan auto theme");
        if (new KazanTime(at(10, 7), rise, set).phase != KazanTime.MORNING) throw new AssertionError("sunrise");
        if (new KazanTime(at(10, 16), rise, set).phase != KazanTime.EVENING) throw new AssertionError("sunset");
        if (new KazanTime(at(10, 12), rise - 10 * 86400000L, set - 10 * 86400000L).phase != KazanTime.DAY) throw new AssertionError("stale solar data");
        System.out.println("Kazan season/daylight tests passed");
    }
}
