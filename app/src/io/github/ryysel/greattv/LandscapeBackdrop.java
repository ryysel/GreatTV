package io.github.ryysel.greattv;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.FrameLayout;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class LandscapeBackdrop {
    private static final ExecutorService DECODER = Executors.newSingleThreadExecutor();
    private static final long FADE_MS = 1400;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final View target;
    private final AssetManager assets;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF bounds = new RectF();
    private Bitmap current, previous;
    private SalutePhotoLayer photoLayer;
    private int requested = -1, generation;
    private long fadeStart;

    LandscapeBackdrop(View target) {
        this.target = target;
        assets = target.getContext().getAssets();
    }

    View withPhotoLayer(View content) {
        if (!SalutePhotoLayer.supported()) return content;
        FrameLayout root = new FrameLayout(content.getContext());
        photoLayer = new SalutePhotoLayer(target);
        root.addView(photoLayer);
        root.addView(content);
        return root;
    }

    void show(int photo, boolean crossfade) {
        if (photo == requested) return;
        requested = photo;
        int request = ++generation;
        // HOME and the dream can start before their first layout.
        DisplayMetrics metrics = target.getResources().getDisplayMetrics();
        int w = target.getWidth() > 0 ? target.getWidth() : metrics.widthPixels;
        int h = target.getHeight() > 0 ? target.getHeight() : metrics.heightPixels;
        int sample = LandscapeGallery.sampleSize(w, h);
        String path = LandscapeGallery.asset(photo);
        DECODER.execute(() -> {
            Bitmap decoded = null;
            try (InputStream in = assets.open(path)) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sample;
                decoded = BitmapFactory.decodeStream(in, null, options);
            } catch (IOException e) {
                AppLog.w("Landscape: " + e.getMessage());
            }
            final Bitmap image = decoded;
            final File jpeg = photoLayer != null && image != null ? photoLayer.cachePhoto(path) : null;
            main.post(() -> {
                if (generation != request) {
                    if (image != null) image.recycle();
                    return;
                }
                if (image == null) {
                    requested = -1;
                    return;
                }
                previous = crossfade ? current : null;
                current = image;
                fadeStart = SystemClock.uptimeMillis();
                target.invalidate();
                if (photoLayer != null) photoLayer.show(jpeg, previous == null ? 0 : FADE_MS);
            });
        });
    }

    void draw(Canvas c, int w, int h, int baseColor) {
        if (current == null) {
            c.drawColor(baseColor);
            return;
        }
        float scale = Math.max((float) w / current.getWidth(), (float) h / current.getHeight());
        float halfW = current.getWidth() * scale / 2f, halfH = current.getHeight() * scale / 2f;
        bounds.set(w / 2f - halfW, h / 2f - halfH, w / 2f + halfW, h / 2f + halfH);
        paint.setAlpha(255);
        if (previous != null) {
            float t = Math.min(1f, (SystemClock.uptimeMillis() - fadeStart) / (float) FADE_MS);
            if (t < 1f) {
                c.drawBitmap(previous, null, bounds, paint);
                paint.setAlpha(Math.round(255 * t * t * (3 - 2 * t)));
                target.postInvalidateDelayed(33);
            } else {
                previous = null;
            }
        }
        // Crossfade the previews first. Reveal the identical UHD frame only once it is on screen.
        if (previous == null && photoLayer != null && photoLayer.ready()) return;
        c.drawBitmap(current, null, bounds, paint);
    }

    void clear() {
        ++generation;
        requested = -1;
        previous = current = null;
        if (photoLayer != null) photoLayer.show(null, 0);
        target.invalidate();
    }
}
