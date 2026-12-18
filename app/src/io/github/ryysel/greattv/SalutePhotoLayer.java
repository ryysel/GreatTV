package io.github.ryysel.greattv;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Build;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** On this MStar TV the UI is 1080p, but its JPEG player uses the separate UHD video plane. */
final class SalutePhotoLayer extends SurfaceView implements SurfaceHolder.Callback {
    private final View preview;
    private final Context app;
    private File photo;
    private MediaPlayer player;
    private boolean hasSurface, visible;
    private final Runnable timeout = () -> fail("no frame");
    private final Runnable swap = () -> {
        release();
        if (hasSurface && photo != null) start();
    };

    static boolean supported() {
        return Build.VERSION.SDK_INT == 28 && "m7332_eu".equals(Build.DEVICE)
                && "SaluteTV".equals(Build.MODEL);
    }

    SalutePhotoLayer(View preview) {
        super(preview.getContext());
        this.preview = preview;
        app = getContext().getApplicationContext();
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        getHolder().setFixedSize(LandscapeGallery.WIDTH, LandscapeGallery.HEIGHT);
        getHolder().addCallback(this);
    }

    // Called on the image worker. The firmware detects JPEG only at file offset zero.
    // Keep at most one season in the private, disposable cache; never rewrite on every slide.
    File cachePhoto(String path) {
        File temp = null;
        try {
            File dir = new File(app.getCacheDir(), "landscapes");
            Files.createDirectories(dir.toPath());
            String name = new File(path).getName();
            File dest = new File(dir, name);
            if (dest.isFile() && dest.lastModified() >= new File(app.getPackageCodePath()).lastModified())
                return dest;
            temp = File.createTempFile("photo", ".tmp", dir);
            try (InputStream in = app.getAssets().open(path)) {
                Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temp.toPath(), dest.toPath(), StandardCopyOption.ATOMIC_MOVE);
            String season = name.substring(0, name.indexOf('-') + 1);
            File[] old = dir.listFiles((d, n) -> n.endsWith(".jpg") && !n.startsWith(season));
            if (old != null) for (File file : old) file.delete();
            return dest;
        } catch (IOException | RuntimeException e) {
            AppLog.w("UHD photo cache unavailable: " + e.getClass().getSimpleName());
            return null;
        } finally {
            if (temp != null) temp.delete();
        }
    }

    boolean ready() { return visible; }

    void show(File next, long fadeMs) {
        photo = next;
        // Releasing MStar's previous frame takes ~100 ms. Cover it with the bitmap transition
        // first, then replace the underlying surface content once the transition is over.
        if (visible && fadeMs > 0) {
            visible = false;
            postOnAnimationDelayed(swap, fadeMs);
        } else {
            swap.run();
        }
    }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        hasSurface = true;
        if (photo != null) start();
    }

    @Override public void surfaceChanged(SurfaceHolder holder, int format, int w, int h) {}

    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        hasSurface = false;
        release();
    }

    private void start() {
        try {
            player = new MediaPlayer();
            player.setVolume(0f, 0f);
            player.setDisplay(getHolder());
            player.setOnErrorListener((p, what, extra) -> {
                if (player == p) fail("player " + what + "/" + extra);
                return true;
            });
            player.setOnPreparedListener(p -> {
                if (player != p) return;
                try {
                    if (p.getVideoWidth() == LandscapeGallery.WIDTH && p.getVideoHeight() == LandscapeGallery.HEIGHT)
                        p.start();
                    else fail("unexpected image size");
                } catch (IllegalStateException e) { fail("start"); }
            });
            player.setOnInfoListener((p, what, extra) -> {
                if (player != p || what != MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) return false;
                removeCallbacks(timeout);
                // Give the display controller time to latch the still, then stop reporting playback.
                postDelayed(() -> {
                    if (player != p) return;
                    try {
                        p.pause();
                        visible = true;
                        preview.invalidate();
                        AppLog.w("UHD photo ready: " + photo.getName());
                    } catch (IllegalStateException e) { fail("pause"); }
                }, 450);
                return true;
            });
            player.setDataSource(photo.getAbsolutePath());
            player.prepareAsync();
            postDelayed(timeout, 5000);
        } catch (IOException | RuntimeException e) {
            fail(e.getClass().getSimpleName());
        }
    }

    private void fail(String reason) {
        AppLog.w("UHD photo fallback: " + reason);
        release();
    }

    private void release() {
        removeCallbacks(swap);
        removeCallbacks(timeout);
        visible = false;
        if (player != null) {
            player.release();
            player = null;
        }
        preview.invalidate();
    }
}
