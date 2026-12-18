package io.github.ryysel.greattv;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** One local photo per day on HOME. In the dream, advance through the same season's photos. */
final class LandscapeGallery {
    private static final String[] SEASONS = {"winter", "spring", "summer", "autumn"};
    static final int PER_SEASON = 12;
    static final int WIDTH = 3840, HEIGHT = 2160;
    static final long SLIDE_MS = 60_000;

    static int photoOfDay(long now, String latitude) {
        LocalDate date = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate();
        int season = KazanTime.seasonForMonth(date.getMonthValue());
        if (latitude.startsWith("-")) season = (season + 2) % SEASONS.length;
        // Keep the 12-day cycle intact across New Year's Eve and daylight saving changes.
        return season * PER_SEASON + (int) Math.floorMod(date.toEpochDay(), (long) PER_SEASON);
    }

    static int sampleSize(int width, int height) {
        return width <= WIDTH / 2 && height <= HEIGHT / 2 ? 2 : 1;
    }

    static int slide(int first, long elapsed) {
        int offset = (int) (elapsed / SLIDE_MS % PER_SEASON);
        return first - first % PER_SEASON + (first + offset) % PER_SEASON;
    }

    static String asset(int photo) {
        return "landscapes/" + SEASONS[photo / PER_SEASON] + "-" + (1 + photo % PER_SEASON) + ".jpg";
    }
}
