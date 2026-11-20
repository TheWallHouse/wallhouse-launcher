package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;

import java.time.LocalDateTime;

/** Pulse's screensaver: the waves of light full screen, the time thin in the middle and the date under it. */
final class PulseDream extends LookDream {
    private final PulseTone p;
    private final Typeface light;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float[][] specks = PulseHome.specks(70);
    private final long start = SystemClock.uptimeMillis();

    PulseDream(Context ctx, PulseTone p) {
        super(ctx);
        this.p = p;
        light = ctx.getResources().getFont(R.font.outfit_light);
    }

    @Override
    protected long frameMs() {
        return 50L;   // the waves move
    }

    @Override
    protected void drawBackdrop(Canvas c) {
        Paint sky = new Paint();
        sky.setShader(new RadialGradient(W * 0.3f, 0, W * 0.9f, p.top, p.bottom, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, sky);
    }

    @Override
    protected void drawLive(Canvas c, LocalDateTime now) {
        PulseHome.waves(c, W, H, SystemClock.uptimeMillis() - start, p, 0.72f, paint, path, specks);
        String hm = time(now);
        text(c, hm, W / 2, 330, 170, 0xFFFFFFFF, light, Paint.Align.CENTER, 0.02f);
        String ampm = amPm(now);
        if (!ampm.isEmpty()) text(c, ampm, W / 2 + width(hm, 170, light, 0.02f) / 2 + 12, 330, 34, 0xB3FFFFFF, light, Paint.Align.LEFT, 0f);
        text(c, date(now, "EEEEdMMMM"), W / 2, 390, 30, 0xB3FFFFFF, light, Paint.Align.CENTER, 0.02f);
    }
}
