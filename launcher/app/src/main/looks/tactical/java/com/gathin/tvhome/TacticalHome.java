package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.Locale;
import java.util.Random;

/**
 * Tactical (Aspect.TACTICAL): Home as a military shooter's main menu, with none of a game's names, logos or
 * soldiers. Top left the launcher's name in very condensed striped capitals, cut across, with the TV's name in the
 * accent under it; under that the apps as a menu, the dock's first three large and the rest smaller, the chosen one on
 * a bar of the accent that comes in from the screen's edge and its name decoding itself letter by letter. A line
 * describes the chosen row, and the remote's keys sit in circles at the bottom. Top right, thin translucent panels:
 * the network and the date, the time large, the time on and the apps. Behind, the scenery of TacticalScene: rays of
 * light fanning out, streaks and sparks, in the night's fire or the storm's band.
 */
final class TacticalHome extends ListLook {
    /** How long one glitch of the title lasts, in ms. */
    private static final long GLITCH_MS = 420;
    private static final String GLYPHS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789#/<>_";

    private final TacticalTone p;
    private final Typeface shoulders, saira, sairaLight;
    private final String clockFormat;
    private final Random random = new Random();
    private TextView tabsLine, desc, strip, sub;

    private TacticalHome(Context ctx, TacticalTone p, AppAdapter adapter, LookActions actions, String clockFormat, boolean motion) {
        super(ctx, adapter, actions, motion);
        this.p = p;
        this.clockFormat = clockFormat;
        shoulders = ctx.getResources().getFont(R.font.big_shoulders);
        saira = ctx.getResources().getFont(R.font.saira_condensed_medium);
        sairaLight = ctx.getResources().getFont(R.font.saira_condensed_light);
    }

    static TacticalHome attach(Context ctx, TacticalTone p, FrameLayout root, AppAdapter adapter, TextView wifi, String clockFormat,
                               boolean motion, LookActions actions) {
        TacticalHome h = new TacticalHome(ctx, p, adapter, actions, clockFormat, motion);
        h.attachTo(root, wifi);
        return h;
    }

    private TextView text(Typeface face, float sp, int color, float spacing) {
        TextView t = new TextView(ctx);
        t.setTypeface(face);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLetterSpacing(spacing);
        t.setIncludeFontPadding(false);
        t.setFocusable(false);
        return t;
    }

    private TextView heavy(float sp, int weight) {
        TextView t = text(shoulders, sp, 0xFFFFFFFF, 0.03f);
        t.setFontVariationSettings("'wght' " + weight);
        return t;
    }

    @Override
    protected void build() {
        view.setBackgroundColor(p.bottom);
        view.addView(new Scenery(ctx), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top left: the name, the TV, the tabs.
        LinearLayout logo = new LinearLayout(ctx);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.addView(new Title(ctx, "WALLHOUSE", 46), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(50)));
        LinearLayout tv = new LinearLayout(ctx);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        View dash = new View(ctx);
        dash.setBackgroundColor(p.accent);
        tv.addView(dash, new LinearLayout.LayoutParams(dp(14), dp(2)));
        sub = heavy(17, 700);
        sub.setTextColor(p.accent);
        sub.setLetterSpacing(0.16f);
        sub.setText(upper(host));
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sl.leftMargin = dp(6);
        tv.addView(sub, sl);
        logo.addView(tv);
        tabsLine = text(saira, 12, 0xFFFFFFFF, 0.2f);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.topMargin = dp(14);
        logo.addView(tabsLine, tl);
        FrameLayout.LayoutParams ll = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.TOP);
        ll.leftMargin = dp(34);   // the title is drawn dp(6) in, room for the glitch
        ll.topMargin = dp(30);
        view.addView(logo, ll);

        // The menu, from the screen's left edge so the bar comes in from it.
        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ScrollView.LayoutParams(dp(360), ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams ml = new FrameLayout.LayoutParams(dp(360), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START | Gravity.TOP);
        ml.topMargin = dp(150);
        ml.bottomMargin = dp(96);
        view.addView(scroll, ml);
        scroller = scroll;

        // The chosen row's line and the keys.
        desc = text(sairaLight, 13, 0xBFFFFFFF, 0.06f);
        desc.setPadding(0, dp(3), dp(14), dp(3));
        FrameLayout.LayoutParams dl = new FrameLayout.LayoutParams(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.BOTTOM);
        dl.leftMargin = dp(40);
        dl.bottomMargin = dp(62);
        view.addView(desc, dl);
        View rule = new View(ctx);
        rule.setBackgroundColor(0x40FFFFFF);
        FrameLayout.LayoutParams rl = new FrameLayout.LayoutParams(dp(300), Math.max(1, dp(1)), Gravity.START | Gravity.BOTTOM);
        rl.leftMargin = dp(40);
        rl.bottomMargin = dp(60);
        view.addView(rule, rl);
        LinearLayout keys = new LinearLayout(ctx);
        keys.setGravity(Gravity.CENTER_VERTICAL);
        key(keys, "OK", ctx.getString(R.string.tactical_open));
        key(keys, "▲▼", ctx.getString(R.string.tactical_choose));
        key(keys, "◀▶", ctx.getString(R.string.tactical_tabs));
        FrameLayout.LayoutParams kl = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.BOTTOM);
        kl.leftMargin = dp(40);
        kl.bottomMargin = dp(24);
        view.addView(keys, kl);

        // Top right: the panels.
        LinearLayout panels = new LinearLayout(ctx);
        panels.setOrientation(LinearLayout.VERTICAL);
        strip = text(saira, 12, 0xFFFFFFFF, 0.12f);
        strip.setPadding(dp(10), dp(5), dp(10), dp(5));
        GradientDrawable sb = new GradientDrawable();
        sb.setColor(0x73000000);
        strip.setBackground(sb);
        panels.addView(strip, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(8), dp(12), dp(10));
        GradientDrawable bb = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0x8C000000, 0x33000000});
        box.setBackground(bb);
        TextView label = text(saira, 11, 0xB3FFFFFF, 0.25f);
        label.setText(ctx.getString(R.string.tactical_local_time));
        box.addView(label);
        TextClock clock = new TextClock(ctx);
        clock.setTypeface(shoulders);
        clock.setFontVariationSettings("'wght' 800");
        clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 54);
        clock.setTextColor(0xFFFFFFFF);
        clock.setIncludeFontPadding(false);
        clock.setFormat24Hour("12".equals(clockFormat) ? "h:mm" : "HH:mm");
        clock.setFormat12Hour("24".equals(clockFormat) ? "HH:mm" : "h:mm");
        box.addView(clock);
        TextView boxSub = text(saira, 12, 0xBFFFFFFF, 0.14f);
        boxSub.setTag("sub");
        box.addView(boxSub);
        View accentEdge = new View(ctx);
        accentEdge.setBackgroundColor(p.accent);
        LinearLayout boxRow = new LinearLayout(ctx);
        boxRow.addView(accentEdge, new LinearLayout.LayoutParams(dp(2), ViewGroup.LayoutParams.MATCH_PARENT));
        boxRow.addView(box, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams brl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brl.topMargin = dp(10);
        panels.addView(boxRow, brl);
        FrameLayout.LayoutParams pl = new FrameLayout.LayoutParams(dp(250), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.TOP);
        pl.rightMargin = dp(36);
        pl.topMargin = dp(32);
        view.addView(panels, pl);
        this.boxSub = boxSub;
    }

    private TextView boxSub;

    private void key(LinearLayout keys, String glyph, String what) {
        TextView k = text(saira, 10, 0xFFFFFFFF, 0f);
        k.setGravity(Gravity.CENTER);
        k.setText(glyph);
        k.setPadding(dp(5), 0, dp(5), 0);
        k.setMinWidth(dp(22));
        GradientDrawable ring = new GradientDrawable();
        ring.setCornerRadius(dp(11));
        ring.setStroke(dp(1.5f), 0xB3FFFFFF);
        k.setBackground(ring);
        keys.addView(k, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(22)));
        TextView w = text(saira, 13, 0xFFFFFFFF, 0.08f);
        w.setText(what);
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l.leftMargin = dp(7);
        l.rightMargin = dp(20);
        keys.addView(w, l);
    }

    @Override
    protected View row(Row r, int index, int count) {
        boolean big = tab == TAB_HOME;   // todas las del dock grandes
        TextView t = heavy(big ? 30 : 17, big ? 800 : 700);
        String name = upper(r.label);
        t.setText(name);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setShadowLayer(dp(3), 0, dp(1), 0xB3000000);
        t.setPadding(dp(40), big ? dp(1) : dp(2), dp(30), big ? dp(1) : dp(2));
        Bar bar = new Bar();
        t.setBackground(bar);
        prepare(t, r);
        t.setOnFocusChangeListener((v, focused) -> {
            bar.focused = focused;
            bar.invalidateSelf();
            if (focused) {
                if (motion) decode(t, name);
                desc.setText(ctx.getString(r.position >= 0 ? R.string.tactical_app : R.string.tactical_system)
                        + "  ·  " + ctx.getString(R.string.tactical_mission) + String.format(Locale.ROOT, " %02d / %02d", index + 1, count));
            }
        });
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        t.setLayoutParams(l);
        return t;
    }

    /** The name runs through random letters and settles, left to right. */
    private void decode(TextView t, String name) {
        final long start = SystemClock.uptimeMillis();
        Runnable step = new Runnable() {
            @Override public void run() {
                if (!t.isFocused()) {
                    t.setText(name);
                    return;
                }
                float done = (SystemClock.uptimeMillis() - start) / 16f;
                StringBuilder b = new StringBuilder(name.length());
                for (int i = 0; i < name.length(); i++) {
                    char ch = name.charAt(i);
                    b.append(ch == ' ' || i < done ? ch : GLYPHS.charAt(random.nextInt(GLYPHS.length())));
                }
                t.setText(b);
                if (done < name.length()) t.postDelayed(this, 32);
            }
        };
        t.post(step);
    }

    @Override
    protected void onTab() {
        StringBuilder b = new StringBuilder();
        android.text.SpannableStringBuilder s = new android.text.SpannableStringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) s.append("     ");
            int a = s.length();
            s.append(upper(tabName(i)));
            int color = i == tab ? p.accent : 0x8CFFFFFF;
            s.setSpan(new android.text.style.ForegroundColorSpan(color), a, s.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (i == tab) s.setSpan(new android.text.style.UnderlineSpan(), a, s.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tabsLine.setText(s);
    }

    @Override
    protected void onMinute() {
        if (strip == null) return;
        String date = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern(
                android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEdMMM"), locale)).replace(".", "").replace(",", "");
        strip.setText("●  " + upper(networkText) + "     " + upper(date));
        boxSub.setText(upper(ctx.getString(R.string.tactical_operative)) + " " + upper(uptime()) + "  ·  "
                + ctx.getString(R.string.tactical_apps, appCount()));
    }

    /** The bar behind a row: clear, or the accent's gradient from the left edge, its right end slanted. */
    private final class Bar extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        boolean focused;

        @Override public void draw(Canvas canvas) {
            if (!focused) return;
            Rect r = getBounds();
            int a = p.accent;
            int lightA = 0xFF000000 | mix(a, 0xFFFFFF, 0.3f), darkA = 0xFF000000 | mix(a, 0x000000, 0.3f);
            paint.setShader(new LinearGradient(0, r.top, 0, r.bottom, new int[]{lightA, a, darkA}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            path.reset();
            path.moveTo(r.left, r.top);
            path.lineTo(r.right, r.top);
            path.lineTo(r.right - dp(14), r.bottom);
            path.lineTo(r.left, r.bottom);
            path.close();
            canvas.drawPath(path, paint);
            paint.setShader(null);
            paint.setColor(0x99FFFFFF);
            canvas.drawRect(r.left, r.top, r.right - dp(20), r.top + Math.max(1, dp(1)), paint);
        }

        private int mix(int c, int to, float f) {
            int r = (int) (((c >> 16) & 0xFF) * (1 - f) + ((to >> 16) & 0xFF) * f);
            int g = (int) (((c >> 8) & 0xFF) * (1 - f) + ((to >> 8) & 0xFF) * f);
            int b = (int) ((c & 0xFF) * (1 - f) + (to & 0xFF) * f);
            return (r << 16) | (g << 8) | b;
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** A striped, cut title. */
    private final class Title extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String text;

        Title(Context c, String text, float sp) {
            super(c);
            this.text = text;
            setFocusable(false);
            TacticalScene.heavy(paint, shoulders, 800);
            paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics()));
            paint.setLetterSpacing(0.02f);
        }

        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension((int) (paint.measureText(text) + dp(24)), MeasureSpec.getSize(h));
        }

        /** When the next glitch starts (uptime ms); one every few seconds while motion is on. */
        private long glitchAt = SystemClock.uptimeMillis() + 2500;
        private final Random random = new Random();

        @Override protected void onDraw(Canvas canvas) {
            float g = 0f;
            long now = SystemClock.uptimeMillis();
            if (motion) {
                long in = now - glitchAt;
                if (in >= GLITCH_MS) {
                    glitchAt = now + 3500 + random.nextInt(4500);
                } else if (in >= 0) {
                    g = (float) Math.sin(Math.PI * in / GLITCH_MS);   // sube y baja
                    if (random.nextFloat() < 0.25f) g = 0f;            // con huecos, a tirones
                }
                postInvalidateDelayed(g > 0 || in >= -40 ? 40 : Math.min(500, -in - 30));
            }
            TacticalScene.striped(canvas, text, dp(6), getHeight() * 0.9f, paint, dp(1.5f), g, now / 60, p.accent);
        }
    }

    /** The scenery, about thirty frames a second while motion is on. */
    private final class Scenery extends View {
        private final TacticalScene scene = new TacticalScene(p);
        private final long start = SystemClock.uptimeMillis();

        Scenery(Context c) {
            super(c);
            setFocusable(false);
        }

        @Override protected void onDraw(Canvas c) {
            scene.draw(c, getWidth(), getHeight(), SystemClock.uptimeMillis() - start, 0.72f, 0.42f);
            if (motion && isAttachedToWindow()) postInvalidateDelayed(40);
        }
    }
}
