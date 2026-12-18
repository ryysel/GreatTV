package io.github.ryysel.greattv;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

public final class LandscapeGalleryTest {
    public static void main(String[] args) throws Exception {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Europe/Moscow"));
        Set<String> all = new HashSet<>();
        Set<Long> checksums = new HashSet<>();
        check(LandscapeGallery.PER_SEASON == 12);
        check(LandscapeGallery.sampleSize(1280, 720) == 2);
        check(LandscapeGallery.sampleSize(1920, 1080) == 2);
        check(LandscapeGallery.sampleSize(2560, 1440) == 1);
        check(LandscapeGallery.sampleSize(3840, 2160) == 1);
        try (ZipFile apk = new ZipFile(args[0])) {
            String credits;
            try (InputStream in = apk.getInputStream(apk.getEntry("assets/landscapes/CREDITS.txt"))) {
                credits = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            check(apk.stream().filter(e -> e.getName().startsWith("assets/landscapes/")
                    && e.getName().endsWith(".jpg")).count() == 48);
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
                    for (int n = 0; n < LandscapeGallery.PER_SEASON; n++) {
                        long start = 60_000L * n;
                        int id = LandscapeGallery.slide(first, start);
                        check(LandscapeGallery.slide(first, start + 59_999) == id);
                        String name = LandscapeGallery.asset(id);
                        check(slides.add(name) && name.startsWith("landscapes/" + season));
                        check(id == LandscapeGallery.photoOfDay(midnight + n * 86_400_000L, ""));
                        if (all.add(name)) {
                            check(credits.contains("\n" + name.substring("landscapes/".length()) + " — "));
                            java.util.zip.ZipEntry entry = apk.getEntry("assets/" + name);
                            check(entry != null && checksums.add(entry.getCrc()));
                            try (InputStream in = apk.getInputStream(entry)) {
                                BufferedImage img = ImageIO.read(in);
                                check(img != null && img.getWidth() == 3840 && img.getHeight() == 2160);
                                img.flush();
                            }
                        }
                    }
                    check(LandscapeGallery.slide(first, 720_000) == first);
                }
                long dec = ZonedDateTime.parse(year + "-12-26T00:00:00+03:00").toInstant().toEpochMilli();
                Set<Integer> winter = new HashSet<>();
                for (int i = 0; i < 12; i++)
                    check(winter.add(LandscapeGallery.photoOfDay(dec + i * 86_400_000L, "")));
            }
            check(all.size() == 48);
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/New_York"));
            long midnight = ZonedDateTime.parse("2026-12-01T00:00:00-05:00").toInstant().toEpochMilli();
            check(LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight - 1, "")).contains("autumn-"));
            check(LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight, "")).contains("winter-"));
            check(LandscapeGallery.asset(LandscapeGallery.photoOfDay(midnight, "-33.87")).contains("summer-"));
        }
        System.out.println("Seasons, daily rotation, 12-minute slideshows and 48 distinct 4K photographs passed");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Seasonal gallery regression");
    }
}
