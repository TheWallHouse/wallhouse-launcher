package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;

import java.time.LocalDateTime;

/**
 * CRT's screensaver: the tube on standby. The time huge in the middle with the cursor blinking after it, the header
 * at the top, and at the bottom a log that writes a new line every few seconds (the network, the clock, the apps,
 * the time on, the screen kept safe). Scanlines and the tube's vignette over all of it.
 */
final class CrtDream extends LookDream {
    private static final long LINE_MS = 3000L;
    private final CrtTone p;
    private final Typeface font;
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] log;

    CrtDream(Context ctx, CrtTone p) {
        super(ctx);
        this.p = p;
        font = ctx.getResources().getFont(R.font.vt323);
        int apps = 0;
        try {
            apps = ctx.getPackageManager().queryIntentActivities(
                    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0).size();
        } catch (RuntimeException ignored) {
            // No count then.
        }
        String ok = ctx.getString(R.string.crt_ok);
        log = new String[]{
                line(ctx.getString(R.string.crt_log_network), ok),
                line(ctx.getString(R.string.crt_log_time), ok),
                line(ctx.getString(R.string.crt_log_apps), ctx.getString(R.string.crt_installed, apps)),
                line(ctx.getString(R.string.crt_log_uptime), null),
                line(ctx.getString(R.string.crt_log_screen), ctx.getString(R.string.crt_protected)),
                line(ctx.getString(R.string.crt_log_wait), ""),
        };
    }

    private static String line(String key, String value) {
        StringBuilder b = new StringBuilder(key).append(' ');
        while (b.length() < 24) b.append('.');
        return value == null ? b.toString() : b.append(' ').append(value).toString();
    }

    @Override
    protected long frameMs() {
        return 500L;   // the cursor
    }

    @Override
    protected void drawBackdrop(Canvas c) {
        Paint paint = new Paint();
        paint.setShader(new RadialGradient(W / 2, H / 2, W * 0.62f, new int[]{p.tube, 0xFF020302, 0xFF000000},
                new float[]{0f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, paint);
    }

    private void glowText(Canvas c, String s, float x, float y, float size, Paint.Align align) {
        glow.setTypeface(font);
        glow.setTextSize(size);
        glow.setTextAlign(align);
        glow.setColor(p.fg);
        glow.setShadowLayer(size * 0.08f, 0, 0, p.glow);
        c.drawText(s, x, y, glow);
    }

    @Override
    protected void drawLive(Canvas c, LocalDateTime now) {
        Context ctx = getContext();
        glowText(c, "WALLHOUSE · " + ctx.getString(R.string.crt_standby), 90, 86, 30, Paint.Align.LEFT);
        String hm = time(now);
        glow.setTypeface(font);
        glow.setTextSize(250);
        float w = glow.measureText(hm);
        float x = W / 2 - (w + 80) / 2;
        glowText(c, hm, x, 420, 250, Paint.Align.LEFT);
        String ampm = amPm(now);
        if (!ampm.isEmpty()) glowText(c, ampm, x + w + 10, 250, 40, Paint.Align.LEFT);
        long half = SystemClock.uptimeMillis() / 500;
        if (half % 2 == 0) {
            glow.setStyle(Paint.Style.FILL);
            // As tall as the figures, no more: it used to stick out above them.
            android.graphics.Rect digits = new android.graphics.Rect();
            glow.setTextSize(250);
            glow.getTextBounds("0", 0, 1, digits);
            c.drawRect(x + w + 24, 420 + digits.top, x + w + 74, 420 + digits.bottom, glow);
        }
        // The log: the last four lines, a new one every few seconds.
        long n = System.currentTimeMillis() / LINE_MS;
        String stamp = time(now);
        long minutes = SystemClock.elapsedRealtime() / 60_000L;
        String up = ctx.getString(R.string.look_uptime_value, (int) (minutes / 60), (int) (minutes % 60)).toUpperCase(locale);
        for (int k = 0; k < 4; k++) {
            String entry = log[(int) ((n - 3 + k) % log.length + log.length) % log.length];
            if (entry.endsWith(".")) entry = entry + " " + up;
            glowText(c, "[" + stamp + "] " + entry, 90, 560 + k * 32, 27, Paint.Align.LEFT);
        }
        // Scanlines and the vignette, over the live part too.
        Paint lines = new Paint();
        lines.setColor(0x47000000);
        for (float y = 0; y < H; y += 3) c.drawRect(0, y, W, y + 1.5f, lines);
        lines.setShader(new RadialGradient(W / 2, H / 2, W * 0.7f, new int[]{0, 0, 0xCC000000}, new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, lines);
    }
}
