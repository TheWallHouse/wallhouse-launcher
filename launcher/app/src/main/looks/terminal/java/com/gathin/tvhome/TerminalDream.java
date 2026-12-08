package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Terminal's screensaver: a black hole drawn in characters, centred and large. Its disc of light turns (the inner
 * rings faster), the ring of light bent round its shadow glows, and the stars turn slowly and bend away from it; all
 * of it is drawn small out of sight and then written as a grid of characters, brighter places in denser ones, from
 * dim orange to white. The prompt, the time and the date sit at the top left.
 * Each brightness level is one colour and one character, so every row is written once per level, not once per cell.
 */
final class TerminalDream extends LookDream {
    private static final int CELL = 10, COLS = (int) (W / CELL), ROWS = (int) (H / CELL);
    /** The scene is drawn this small, two pixels a cell, then read back. */
    private static final int SW = COLS * 2, SH = ROWS * 2;
    private static final float CX = 640f, CY = 360f, RS = 120f, TILT = 0.22f;
    private static final String RAMP = " .·:-=+*%#@";
    private static final int LEVELS = RAMP.length();
    private static final int DISK = 4000, STARS = 500;
    /** One turn of the spiral arms every ARM_MS × 2π ms (about 50 s). */
    private static final float ARM_MS = 8000f;
    /** The ring's bright patches turn 1 rad every RING_MS ms; drawn in RING_SLICES slices. */
    private static final float RING_MS = 1900f;
    private static final int RING_SLICES = 72;
    /** The corner with the prompt, the time and the date stays clear of stars, in cells; with a soft edge. */
    private static final int CLEAR_COLS = 50, CLEAR_ROWS = 23;

    private final TerminalPalette p;
    private final Typeface mono, regular;
    private final RadialGradient[] glows = new RadialGradient[2];
    private final long start = SystemClock.uptimeMillis();
    private final Bitmap small = Bitmap.createBitmap(SW, SH, Bitmap.Config.ARGB_8888);
    private final Canvas sc = new Canvas(small);
    private final int[] px = new int[SW * SH];
    private final float[] diskA = new float[DISK], diskR = new float[DISK], diskS = new float[DISK];
    private final float[] starA = new float[STARS], starR = new float[STARS], starS = new float[STARS], starB = new float[STARS];
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] colors = new int[LEVELS];
    private final char[][] rows = new char[LEVELS][COLS];
    private final boolean[] used = new boolean[LEVELS];

    TerminalDream(Context ctx, TerminalPalette p) {
        super(ctx);
        this.p = p;
        mono = ctx.getResources().getFont(R.font.jetbrains_mono_bold);
        regular = ctx.getResources().getFont(R.font.jetbrains_mono);
        for (int k = 0; k < 2; k++) {
            float outer = RS * (1.75f - k * 0.2f), inner = RS * 1.02f / outer;
            glows[k] = new RadialGradient(CX, CY, outer, new int[]{0x00000000, 0xF2FFF0D7, 0x8CFFB45A, 0x00FF781E},
                    new float[]{0f, inner, inner + (1f - inner) * 0.25f, 1f}, Shader.TileMode.CLAMP);
        }
        Random r = new Random(7);
        for (int i = 0; i < DISK; i++) {
            diskA[i] = r.nextFloat() * 6.2832f;
            diskR[i] = RS * 1.6f + (float) Math.pow(r.nextFloat(), 1.7) * RS * 4.2f;
            diskS[i] = r.nextFloat() * 2.4f + 1.4f;
        }
        for (int i = 0; i < STARS; i++) {
            starA[i] = r.nextFloat() * 6.2832f;
            starR[i] = 60 + r.nextFloat() * 1100;
            starS[i] = r.nextFloat() * 1.6f + 0.6f;
            starB[i] = r.nextFloat() * 0.22f + 0.1f;   // faint: dots and crosses, never a lone @
        }
        glyph.setTypeface(mono);
        glyph.setTextSize(100f);
        glyph.setTextSize(100f * CELL / glyph.measureText("M"));   // one character a cell
        for (int l = 1; l < LEVELS; l++) {
            float f = l / (float) (LEVELS - 1);
            colors[l] = 0xFF000000 | (Math.round(150 + 105 * f) << 16) | (Math.round(60 + 180 * f * f) << 8) | Math.round(20 + 190 * f * f * f);
        }
        sc.scale(SW / W, SH / H);
    }

    @Override
    protected long frameMs() {
        return 100L;   // ten frames a second: the disc turns smoothly and the TV stays cool
    }

    /** The disc's colour at radius [r]: white at the inner edge to orange outside, at [alpha] (0..1). */
    private static int hot(float r, float alpha) {
        float f = Math.min(1f, (r - RS * 1.6f) / (RS * 4.2f));
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255);
        return (a << 24) | (255 << 16) | (Math.round(240 - f * 120) << 8) | Math.round(200 - f * 170);
    }

    private void scene(float t) {
        sc.drawColor(0x99000000);   // a short trail behind what moves
        for (int i = 0; i < STARS; i++) {
            float a = starA[i] + t / 90000f * (300f / starR[i]);
            float rr = starR[i] + RS * RS * 2.2f / starR[i];
            dot.setColor(((int) (starB[i] * 255) << 24) | 0xFFFFFF);
            float x = CX + (float) Math.cos(a) * rr * 1.3f, y = CY + (float) Math.sin(a) * rr * 0.8f;
            sc.drawRect(x, y, x + starS[i] * 3, y + starS[i] * 3, dot);
        }
        disc(t, false);
        clumps(t, false);
        for (int k = 0; k < 2; k++) {   // the disc's image bent over and under the shadow
            ring.setShader(glows[k]);
            // In slices whose brightness turns: three bright patches go round the ring (one every ~12 s), so it is seen to turn.
            float outer = RS * (1.75f - k * 0.2f), spin = t / RING_MS * (k == 0 ? 1f : -0.6f);
            for (int g = 0; g < RING_SLICES; g++) {
                float th = g * 6.2832f / RING_SLICES;
                float lobe = 0.5f + 0.5f * (float) Math.cos(3 * (th - spin));
                ring.setAlpha(Math.round(255 * (0.12f + 0.88f * lobe * lobe)));
                sc.drawArc(CX - outer, CY - outer, CX + outer, CY + outer, th * 57.2958f, 360f / RING_SLICES + 0.8f, true, ring);
            }
        }
        ring.setAlpha(255);
        dot.setColor(0xFF000000);
        sc.drawCircle(CX, CY, RS, dot);
        disc(t, true);
        clumps(t, true);
    }

    /** Two hot clumps riding the inner disc, the clearest sign that it turns; the half behind the shadow first. */
    private void clumps(float t, boolean front) {
        for (int k = 0; k < 2; k++) {
            float rr = RS * (1.9f + k * 0.7f);
            float a = k * 3.1416f + 0.7f + t / 2600f * (float) Math.pow(RS * 1.6f / rr, 1.5);
            float sn = (float) Math.sin(a), cs = (float) Math.cos(a);
            if ((sn >= 0) != front) continue;
            float x = CX + cs * rr, y = CY + sn * rr * TILT;
            dot.setColor(hot(rr, front ? 0.95f : 0.6f));
            sc.drawOval(x - 26, y - 9, x + 26, y + 9, dot);
        }
    }

    /** The half of the disc behind the shadow ([front] false) or before it, brighter on the side coming closer. */
    private void disc(float t, boolean front) {
        for (int i = 0; i < DISK; i++) {
            float a = diskA[i] + t / 2600f * (float) Math.pow(RS * 1.6f / diskR[i], 1.5);
            float sn = (float) Math.sin(a), cs = (float) Math.cos(a);
            if ((sn >= 0) != front) continue;
            float dop = front ? 0.35f + 0.65f * (1 - cs) / 2 : 0.45f + 0.55f * (1 - cs) / 2;
            // Two spiral arms turning as a whole: drawn in characters, a smooth disc was not seen to turn.
            float arm = 0.5f + 0.5f * (float) Math.cos(2 * (a - t / ARM_MS) - 2.6f * Math.log(diskR[i] / (RS * 1.6f)));
            dot.setColor(hot(diskR[i], (front ? 0.75f : 0.5f) * dop * (0.25f + 1.05f * arm * arm)));
            float x = CX + cs * diskR[i], y = CY + sn * diskR[i] * TILT;
            sc.drawRect(x, y, x + diskS[i] * (front ? 1.8f : 1.6f), y + diskS[i], dot);
        }
    }

    @Override
    protected void drawLive(Canvas c, LocalDateTime now) {
        scene(SystemClock.uptimeMillis() - start);
        small.getPixels(px, 0, SW, 0, 0, SW, SH);
        glyph.setTypeface(mono);
        for (int y = 0; y < ROWS; y++) {
            java.util.Arrays.fill(used, false);
            for (int l = 1; l < LEVELS; l++) java.util.Arrays.fill(rows[l], ' ');
            for (int x = 0; x < COLS; x++) {
                int v = px[(y * 2) * SW + x * 2];
                float lum = (((v >> 16) & 0xFF) * 0.5f + ((v >> 8) & 0xFF) * 0.4f + (v & 0xFF) * 0.1f) / 255f;
                if (x < CLEAR_COLS + 6 && y < CLEAR_ROWS + 4) {
                    float fx = Math.min(1f, Math.max(0f, (x - CLEAR_COLS) / 6f)), fy = Math.min(1f, Math.max(0f, (y - CLEAR_ROWS) / 4f));
                    lum *= Math.max(fx, fy);
                }
                if (lum < 0.05f) continue;
                int l = Math.max(1, Math.min(LEVELS - 1, (int) (lum * 1.6f * LEVELS)));
                rows[l][x] = RAMP.charAt(l);
                used[l] = true;
            }
            for (int l = 1; l < LEVELS; l++) {
                if (!used[l]) continue;
                glyph.setColor(colors[l]);
                c.drawText(rows[l], 0, COLS, 0, y * CELL + CELL * 0.85f, glyph);
            }
        }
        text(c, "> blackhole --ascii", 56, 70, 18, alpha(p.fg, 190), regular, Paint.Align.LEFT, 0f);
        text(c, time(now), 52, 160, 84, 0xFFFFFFFF, regular, Paint.Align.LEFT, 0f);
        String ampm = amPm(now);
        float w = width(time(now), 84, regular, 0f);
        if (!ampm.isEmpty()) text(c, ampm, 52 + w + 14, 160, 24, alpha(p.fg, 160), regular, Paint.Align.LEFT, 0f);
        text(c, date(now, "EEEEdMMMM"), 56, 196, 19, alpha(p.fg, 140), regular, Paint.Align.LEFT, 0f);
    }
}
