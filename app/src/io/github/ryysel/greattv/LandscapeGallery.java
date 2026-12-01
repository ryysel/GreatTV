package io.github.ryysel.greattv;

import java.util.Calendar;

/** One local photo per day on HOME. In the dream, advance through the same season's photos. */
final class LandscapeGallery {
    private static final String[] SEASONS = {"winter", "spring", "summer", "autumn"};
    private static final int PER_SEASON = 3;
    static final long SLIDE_MS = 60_000;

    static int photoOfDay(long now, String latitude) {
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(now);
        int season = KazanTime.seasonForMonth(date.get(Calendar.MONTH) + 1);
        if (latitude.startsWith("-")) season = (season + 2) % SEASONS.length;
        return season * PER_SEASON + (date.get(Calendar.DAY_OF_YEAR) - 1) % PER_SEASON;
    }

    static int slide(int first, long elapsed) {
        int offset = (int) (elapsed / SLIDE_MS % PER_SEASON);
        return first - first % PER_SEASON + (first + offset) % PER_SEASON;
    }

    static String asset(int photo) {
        return "landscapes/" + SEASONS[photo / PER_SEASON] + "-" + (1 + photo % PER_SEASON) + ".jpg";
    }
}
