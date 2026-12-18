package io.github.ryysel.greattv;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

/** The same offline seasonal gallery in the system dream and in Settings → Screensaver. */
final class DreamView extends View implements HomeData.Listener {
    private final LandscapeBackdrop backdrop = new LandscapeBackdrop(this);
    private final HomeData data;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Paint shade = new Paint();
    private final Paint timePaint = Ui.numbers(Ui.light, 1, 0xFFFAFAFA);
    private final Paint detailPaint = Ui.text(Ui.medium, 1, 0xFFE9E9E9);
    private boolean running, night;
    private long started, minute = -1, lastSlide = -1;
    private int dailyPhoto;
    private float scale;
    private String time = "", detail = "";

    DreamView(Context c) {
        super(c);
        data = HomeData.get(c);
    }

    View content() { return backdrop.withPhotoLayer(this); }

    void start() {
        if (running) return;
        running = true;
        started = SystemClock.uptimeMillis();
        minute = lastSlide = -1;
        data.addListener(this);
        onData();
        tick.run();
    }

    void stop() {
        if (!running) return;
        running = false;
        handler.removeCallbacks(tick);
        data.removeListener(this);
        backdrop.clear();
    }

    @Override protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long now = System.currentTimeMillis();
            long elapsed = SystemClock.uptimeMillis() - started;
            boolean newMinute = minute != now / 60_000;
            if (newMinute) {
                minute = now / 60_000;
                time = Ui.clock(now);
                dailyPhoto = LandscapeGallery.photoOfDay(now, Prefs.latitude());
                updateDetail(now);
                data.refreshIfStale();
            }
            long slide = elapsed / LandscapeGallery.SLIDE_MS;
            if (newMinute || slide != lastSlide) {
                lastSlide = slide;
                backdrop.show(LandscapeGallery.slide(dailyPhoto, elapsed), true);
            }
            invalidate();
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onData() {
        updateDetail(System.currentTimeMillis());
        invalidate();
    }

    private void updateDetail(long now) {
        HomeData.Weather wx = data.weather;
        detail = Ui.date(now);
        if (Prefs.weather() && !Double.isNaN(wx.temp))
            detail += "   ·   " + HomeData.degrees(wx.temp) + "  " + HomeData.condition(wx.code, wx.isDay);
        night = data.isNight(now);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        if (w == 0 || h == 0) return;
        scale = Math.min(w / 1920f, h / 1080f);
        timePaint.setTextSize(100 * scale);
        detailPaint.setTextSize(28 * scale);
        shade.setShader(new LinearGradient(0, h * 0.62f, 0, h, 0x000B1016, 0xCD0B1016, Shader.TileMode.CLAMP));
    }

    @Override protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        backdrop.draw(c, w, h, 0xFF1C252D);
        if (night) c.drawColor(0x30090D12);
        c.drawRect(0, 0, w, h, shade);
        double phase = (SystemClock.uptimeMillis() - started) * (2 * Math.PI / 600_000);
        float x = (86 + (float) Math.sin(phase) * 16) * scale;
        float baseline = h - (82 + (float) Math.cos(phase) * 12) * scale;
        c.drawText(time, x, baseline - 46 * scale, timePaint);
        c.drawText(detail, x, baseline, detailPaint);
    }

}
