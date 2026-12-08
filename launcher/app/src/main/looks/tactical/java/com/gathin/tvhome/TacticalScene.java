package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.Random;

/**
 * Tactical's scenery and lettering, shared by Home (TacticalHome) and the screensaver (TacticalDream). The scenery:
 * the sky's gradient, a fire's glow low down, rays of light fanning out from one point and pulsing slowly, long
 * streaks of light crossing the lower half, sparks drifting up and, in the storm, a diagonal band of light. The
 * lettering: very condensed heavy white capitals with fine horizontal stripes inside and the lower part shifted a
 * little to the right, as if cut.
 */
final class TacticalScene {
    private static final int STREAKS = 14, EMBERS = 60, RAYS = 26;

    private final TacticalTone p;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sky = new Paint();
    private final Path path = new Path();
    private final float[][] streaks = new float[STREAKS][5];
    private final float[][] embers = new float[EMBERS][5];
    private final Random random = new Random(11);
    private float lastW, lastH;

    TacticalScene(TacticalTone p) {
        this.p = p;
        for (float[] s : streaks) {
            s[0] = 0.53f + random.nextFloat() * 0.44f;   // height, share of the screen
            s[1] = 0.16f + random.nextFloat() * 0.39f;   // length, share of the width
            s[2] = 0.15f + random.nextFloat() * 0.5f;    // speed, widths a 1000 s… in px per ms at 1280
            s[3] = random.nextFloat() * 1600;            // offset
            s[4] = 1 + random.nextFloat() * 3;           // thickness
        }
        for (float[] e : embers) {
            e[0] = random.nextFloat();
            e[1] = random.nextFloat();
            e[2] = 0.3f + random.nextFloat() * 0.9f;
            e[3] = 0.6f + random.nextFloat() * 1.8f;
            e[4] = random.nextFloat() * 6;
        }
    }

    /** The scenery at time [t] (ms) on a [w]×[h] canvas, the rays fanning from ([cx], [cy]) in shares of it. */
    void draw(Canvas c, float w, float h, float t, float cx, float cy) {
        float s = w / 1280f;
        if (w != lastW || h != lastH) {
            sky.setShader(new LinearGradient(0, 0, 0, h, p.top, p.bottom, Shader.TileMode.CLAMP));
            lastW = w;
            lastH = h;
        }
        c.drawRect(0, 0, w, h, sky);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(w * 0.7f, h * 0.9f, w * 0.6f, p.fire, 0, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        if (p.band) {   // the storm's band of light, bottom left to top right
            c.save();
            c.translate(w / 2, h / 2);
            c.rotate(-35.5f);
            float sh = (float) (Math.sin(t / 3000) + 1) * 0.5f;
            paint.setShader(new LinearGradient(0, -60 * s, 0, 60 * s,
                    new int[]{p.light(0), p.light(Math.round((0.22f + sh * 0.08f) * 255)), 0x2EFFDCB4, p.light(0)},
                    new float[]{0f, 0.45f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(-w, -60 * s, w, 60 * s, paint);
            c.restore();
            paint.setShader(null);
        }
        float ox = w * cx, oy = h * cy;
        for (int k = 0; k < RAYS; k++) {   // the rays
            double a = -2.6 + k * 0.2 + Math.sin(t / 4000 + k) * 0.03;
            float len = (500 + (k * 137) % 400) * s, spread = 0.012f + ((k * 53) % 10) / 900f;
            float pulse = 0.5f + 0.5f * (float) Math.sin(t / 900 + k * 1.7);
            paint.setShader(new LinearGradient(ox, oy, ox + (float) Math.cos(a) * len, oy + (float) Math.sin(a) * len,
                    new int[]{withAlpha(0xFFFFEBC8, 0.25f + pulse * 0.2f), p.light(Math.round((0.18f + pulse * 0.12f) * 255)), p.light(0)},
                    new float[]{0f, 0.35f, 1f}, Shader.TileMode.CLAMP));
            path.reset();
            path.moveTo(ox, oy);
            path.lineTo(ox + (float) Math.cos(a - spread) * len, oy + (float) Math.sin(a - spread) * len);
            path.lineTo(ox + (float) Math.cos(a + spread) * len, oy + (float) Math.sin(a + spread) * len);
            path.close();
            c.drawPath(path, paint);
        }
        paint.setShader(new RadialGradient(ox, oy, 120 * s, 0x73FFE6BE, p.light(0), Shader.TileMode.CLAMP));
        c.drawCircle(ox, oy, 120 * s, paint);
        for (float[] st : streaks) {   // streaks of light crossing
            float len = st[1] * w;
            float x = ((t * st[2] * s + st[3] * s) % (w + len * 2)) - len;
            paint.setShader(new LinearGradient(x, 0, x + len, 0, new int[]{p.light(0), p.light(0x59), 0x99FFF0DC, p.light(0)},
                    new float[]{0f, 0.7f, 0.95f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(x, st[0] * h, x + len, st[0] * h + st[4] * s, paint);
        }
        paint.setShader(null);
        for (float[] e : embers) {   // sparks drifting up
            e[1] -= e[2] / 720f * 1.6f;
            e[0] += (e[2] * 0.5f + (float) Math.sin(t / 700 + e[4]) * 0.3f) / 1280f * 1.6f;
            if (e[1] < -0.02f || e[0] > 1.02f) {
                e[1] = 1.02f;
                e[0] = random.nextFloat() * 1.15f - 0.15f;
            }
            double tw = Math.sin(t / 300 + e[4]);
            paint.setColor(p.light(Math.round((0.4f + 0.4f * (float) (tw * tw)) * 255)));
            c.drawCircle(e[0] * w, e[1] * h, e[3] * s, paint);
        }
    }

    private static int withAlpha(int rgb, float a) {
        return (Math.round(Math.max(0, Math.min(1, a)) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** The heavy condensed weight of Big Shoulders (a variable font). */
    static void heavy(Paint paint, Typeface face, int weight) {
        paint.setTypeface(face);
        paint.setFontVariationSettings("'wght' " + weight);
    }

    /**
     * [text] in white at ([x], [y]) (baseline, left), striped inside, its lower part shifted by [cut] px. Drawn on a
     * layer so the stripes only darken the letters.
     */
    static void striped(Canvas c, String text, float x, float y, Paint paint, float cut) {
        striped(c, text, x, y, paint, cut, 0f, 0L, 0);
    }

    /** The glitch's second colour beside the accent: a cold cyan, the other half of the orange-and-teal look. */
    static final int GLITCH_CYAN = 0xFF2EC4E6;

    /**
     * As above, with a glitch of strength [glitch] (0 none, 1 full): the letters cut in a few bands thrown sideways,
     * an orange copy and a cyan copy pulled apart behind the white. [seed] picks the bands (a new one every frame
     * makes it flicker); [accent] is the orange.
     */
    static void striped(Canvas c, String text, float x, float y, Paint paint, float cut, float glitch, long seed, int accent) {
        Paint.FontMetrics fm = paint.getFontMetrics();
        float top = y + fm.ascent * 0.72f, bottom = y + fm.descent * 0.2f;
        float split = top + (bottom - top) * 0.54f;
        float w = paint.measureText(text);
        float size = paint.getTextSize();
        float spread = glitch * size * 0.05f;   // how far the coloured copies and the bands move
        // La capa abarca la letra entera (ascent..descent): con top-4 se cortaba la parte de arriba en tamaños grandes.
        float layerTop = y + fm.ascent - 4, layerBottom = y + fm.descent + 8;
        int layer = c.saveLayer(x - 4 - spread * 3, layerTop, x + w + cut + 8 + spread * 3, layerBottom, null);
        paint.setShader(null);
        // The bands: without a glitch, two (above and below the cut); with one, a few more, each thrown sideways.
        Random r = new Random(seed);
        int bands = glitch > 0 ? 4 : 1;
        float[] edges = new float[bands + 1];
        for (int i = 0; i <= bands; i++) edges[i] = top + (bottom - top) * i / bands;
        if (glitch > 0) for (int i = 1; i < bands; i++) edges[i] += (r.nextFloat() - 0.5f) * (bottom - top) / bands * 0.8f;
        float[] shift = new float[bands];
        for (int i = 0; i < bands; i++) shift[i] = glitch > 0 && r.nextFloat() < 0.4f ? (r.nextFloat() - 0.5f) * 2 * spread * 1.4f : 0f;
        for (int pass = glitch > 0 ? 0 : 2; pass < 3; pass++) {   // cyan, orange, then the white over them
            paint.setColor(pass == 0 ? (GLITCH_CYAN & 0x00FFFFFF) | 0xD9000000 : pass == 1 ? (accent & 0x00FFFFFF) | 0xD9000000 : 0xFFFFFFFF);
            float off = pass == 0 ? -spread : pass == 1 ? spread : 0f;
            for (int i = 0; i < bands; i++) {
                float a = i == 0 ? top - 40 : edges[i], b = i == bands - 1 ? bottom + 40 : edges[i + 1];
                // The cut: the part under [split] shifted by [cut], as before.
                float upper = Math.min(b, split - 1), lower = Math.max(a, split + 1);
                if (upper > a) {   // a band wholly under the cut has no upper part (an inverted clip is not empty)
                    c.save();
                    c.clipRect(x - 4 - spread * 3, a, x + w + cut + 8 + spread * 3, upper);
                    c.drawText(text, x + shift[i] + off, y, paint);
                    c.restore();
                }
                if (b > lower) {
                    c.save();
                    c.clipRect(x - 4 - spread * 3, lower, x + w + cut + 8 + spread * 3, b);
                    c.drawText(text, x + cut + shift[i] + off, y, paint);
                    c.restore();
                }
            }
        }
        paint.setColor(0xFFFFFFFF);
        Paint stripes = new Paint();
        stripes.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        stripes.setColor(0x73000000);
        float step = Math.max(3f, size / 22f);
        for (float yy = layerTop; yy < layerBottom; yy += step) c.drawRect(x - 4 - spread * 3, yy, x + w + cut + 8 + spread * 3, yy + step * 0.22f, stripes);
        c.restoreToCount(layer);
    }
}
