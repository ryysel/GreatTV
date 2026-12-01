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
import android.view.View;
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
    private int requested = -1, generation;
    private long fadeStart;

    LandscapeBackdrop(View target) {
        this.target = target;
        assets = target.getContext().getAssets();
    }

    void show(int photo, boolean crossfade) {
        if (photo == requested) return;
        requested = photo;
        int request = ++generation;
        DECODER.execute(() -> {
            Bitmap decoded = null;
            try (InputStream in = assets.open(LandscapeGallery.asset(photo))) {
                decoded = BitmapFactory.decodeStream(in);
            } catch (IOException e) {
                AppLog.w("Landscape: " + e.getMessage());
            }
            final Bitmap image = decoded;
            main.post(() -> {
                if (generation != request) return;
                if (image == null) {
                    requested = -1;
                    return;
                }
                previous = crossfade ? current : null;
                current = image;
                fadeStart = SystemClock.uptimeMillis();
                target.invalidate();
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
        c.drawBitmap(current, null, bounds, paint);
    }

    void clear() {
        ++generation;
        requested = -1;
        previous = current = null;
        target.invalidate();
    }
}
