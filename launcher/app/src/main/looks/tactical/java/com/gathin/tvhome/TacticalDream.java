package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Tactical's screensaver: the time huge in the striped, cut capitals over the scenery (the rays, the streaks, the
 * sparks), with a radar blip. Every minute the time decodes itself again, running through random figures.
 */
final class TacticalDream extends LookDream {
    private static final String GLYPHS = "0123456789#/<>_";
    private static final long DECODE_MS = 700L;

    private final TacticalTone p;
    private final TacticalScene scene;
    private final Typeface shoulders, saira;
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blip = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long start = SystemClock.uptimeMillis();
    private final Random random = new Random();
    private String shown = "";
    private long changedAt;

    TacticalDream(Context ctx, TacticalTone p) {
        super(ctx);
        this.p = p;
        scene = new TacticalScene(p);
        shoulders = ctx.getResources().getFont(R.font.big_shoulders);
        saira = ctx.getResources().getFont(R.font.saira_condensed_medium);
        TacticalScene.heavy(big, shoulders, 800);
        big.setTextSize(250);
        big.setLetterSpacing(0.02f);
    }

    private long glitchAt = SystemClock.uptimeMillis() + 3000;

    @Override
    protected long frameMs() {
        return 50L;   // the light moves
    }

    @Override
    protected void drawLive(Canvas c, LocalDateTime now) {
        long t = SystemClock.uptimeMillis() - start;
        scene.draw(c, W, H, t, 0.78f, 0.62f);
        String hm = time(now);
        long ms = SystemClock.uptimeMillis();
        if (!hm.equals(shown)) {
            shown = hm;
            changedAt = ms;
        }
        String face = hm;
        float done = (ms - changedAt) / (float) DECODE_MS * hm.length();
        if (done < hm.length()) {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < hm.length(); i++) {
                char ch = hm.charAt(i);
                b.append(ch == ':' || i < done ? ch : GLYPHS.charAt(random.nextInt(GLYPHS.length())));
            }
            face = b.toString();
        }
        // Un glitch naranja y cian cada pocos segundos, como el del logo en Inicio.
        float g = 0f;
        long in = ms - glitchAt;
        if (in >= 420) glitchAt = ms + 4000 + random.nextInt(5000);
        else if (in >= 0 && random.nextFloat() > 0.25f) g = (float) Math.sin(Math.PI * in / 420);
        TacticalScene.striped(c, face, 100, 440, big, 5, g, ms / 60, p.accent);
        Context ctx = getContext();
        text(c, ctx.getString(R.string.tactical_local_time) + "  ·  " + ctx.getString(R.string.tactical_standby), 110, 180, 20,
                p.accent, saira, Paint.Align.LEFT, 0.3f);
        long minutes = SystemClock.elapsedRealtime() / 60_000L;
        String up = ctx.getString(R.string.look_uptime_value, (int) (minutes / 60), (int) (minutes % 60)).toUpperCase(locale);
        text(c, date(now, "EEEdMMM").replace(".", "").replace(",", "").toUpperCase(locale), 110, 500, 22, 0xD9FFFFFF, saira,
                Paint.Align.LEFT, 0.16f);
        text(c, ctx.getString(R.string.tactical_operative) + "  " + up, 110, 532, 22, 0xD9FFFFFF, saira, Paint.Align.LEFT, 0.16f);
        // The radar blip.
        float pulse = (t % 2400) / 2400f;
        blip.setStyle(Paint.Style.STROKE);
        blip.setStrokeWidth(2);
        blip.setColor(p.accent);
        c.drawCircle(980, 520, 7, blip);
        blip.setStrokeWidth(1);
        blip.setColor(TacticalTone.withAlpha(p.accent, Math.round(255 * (1 - pulse))));
        c.drawCircle(980, 520, 7 + pulse * 40, blip);
    }
}
