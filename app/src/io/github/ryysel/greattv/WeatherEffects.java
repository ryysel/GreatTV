package io.github.ryysel.greattv;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

/** A separate cheap overlay: never redraws the city or keeps running behind apps/screensavers. */
final class WeatherEffects extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean active;
    private int type;
    WeatherEffects(Context c) { super(c); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
    void start() { active = true; invalidate(); }
    void stop() { active = false; invalidate(); }
    void weather(HomeData.Weather wx) {
        int next = typeFor(Prefs.weather(), wx.temp, wx.code);
        if (next != type) { type = next; invalidate(); }
    }
    static int typeFor(boolean enabled, double temp, int code) {
        return !enabled || Double.isNaN(temp) ? 0
                : ((code >= 71 && code <= 77) || code == 85 || code == 86) ? 2
                : ((code >= 51 && code <= 67) || (code >= 80 && code <= 82) || (code >= 95 && code <= 99)) ? 1 : 0;
    }
    @Override protected void onDraw(Canvas c) {
        if (!active || type == 0 || !isShown()) return;
        float k = getWidth() / 1920f;
        float time = (SystemClock.uptimeMillis() % 600000) / 1000f;
        paint.setColor(type == 2 ? 0x70FFFFFF : 0x4096C8DF);
        paint.setStrokeWidth(1.4f * k);
        for (int i = 0; i < 48; i++) {
            float x0 = (i * 137.51f) % 1920;
            float speed = type == 2 ? 24 + i % 7 * 4 : 280 + i % 9 * 20;
            float y = ((i * 73.19f + time * speed) % 1140) - 30;
            float x = type == 2 ? x0 + (float)Math.sin(time * 0.6f + i) * 18 : (x0 + y * 0.15f) % 1920;
            if (type == 2) c.drawCircle(x * k, y * k, (1.5f + i % 3) * k, paint);
            else c.drawLine(x * k, y * k, (x + 3) * k, (y + 18) * k, paint);
        }
        // 25 fps, only the transparent particle layer is invalidated.
        postInvalidateDelayed(40);
    }
}
