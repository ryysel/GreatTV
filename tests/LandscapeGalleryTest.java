package io.github.ryysel.greattv;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

public final class LandscapeGalleryTest {
    public static void main(String[] args) throws Exception {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Europe/Moscow"));
        Set<String> all = new HashSet<>();
        try (ZipFile apk = new ZipFile(args[0])) {
            for (int year : new int[]{2026, 2028}) {
                for (int month : new int[]{3, 6, 9, 12}) {
                    long midnight = ZonedDateTime.parse(String.format(java.util.Locale.ROOT,
                            "%04d-%02d-01T00:00:00+03:00", year, month)).toInstant().toEpochMilli();
                    String season = month == 3 ? "spring" : month == 6 ? "summer" : month == 9 ? "autumn" : "winter";
                    int first = LandscapeGallery.photoOfDay(midnight, "");
                    check(LandscapeGallery.asset(first).startsWith("landscapes/" + season));
                    check(!LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight - 1, "")).startsWith("landscapes/" + season));
                    check(LandscapeGallery.photoOfDay(midnight + 86_399_999, "") == first);
                    check(LandscapeGallery.photoOfDay(midnight + 86_400_000, "") != first);
                    Set<String> slides = new HashSet<>();
                    for (int n = 0; n < 3; n++) {
                        long start = 60_000L * n;
                        int id = LandscapeGallery.slide(first, start);
                        check(LandscapeGallery.slide(first, start + 59_999) == id);
                        String name = LandscapeGallery.asset(id);
                        check(slides.add(name) && name.startsWith("landscapes/" + season));
                        if (all.add(name)) {
                            try (InputStream in = apk.getInputStream(apk.getEntry("assets/" + name))) {
                                BufferedImage img = ImageIO.read(in);
                                check(img != null && img.getWidth() == 1920 && img.getHeight() == 1080);
                            }
                        }
                    }
                    check(LandscapeGallery.slide(first, 180_000) == first);
                }
            }
            check(all.size() == 12 && apk.getEntry("assets/landscapes/CREDITS.txt") != null);
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/New_York"));
            long midnight = ZonedDateTime.parse("2026-12-01T00:00:00-05:00").toInstant().toEpochMilli();
            check(LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight - 1, "")).contains("autumn-"));
            check(LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight, "")).contains("winter-"));
            check(LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight, "-33.87")).contains("summer-"));
        }
        System.out.println("Season boundaries, daily photo, slideshow rotation and all 12 APK photographs passed");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Seasonal gallery regression");
    }
}
