package com.gathin.tvhome;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

/**
 * CRT (Aspect.CRT): Home as an eighties phosphor terminal, in the manner of the shelters' computers of the wasteland
 * games, with none of their names or marks. One phosphor colour on a dark tube: scanlines, a brightness band rolling
 * down, a soft flicker, a vignette. On switching on, the header types itself letter by letter; then the apps are a
 * menu of "[ NAME ]" lines, the chosen one in negative, in three tabs (inicio, todas, sistema); a text box on the right
 * gives the time, the date, the network, the time on and the chosen program; a prompt blinks at the bottom.
 */
final class CrtHome extends ListLook {
    private static final int BOX = 24;   // the text box's inner width, in characters

    private final CrtTone p;
    private final Typeface font;
    private final String clockFormat;
    private final Random random = new Random();
    private TextView tabsLine, box;
    private View cursor;
    private LinearLayout content;
    private String chosen = "";
    private int chosenIndex, chosenCount;

    private CrtHome(Context ctx, CrtTone p, AppAdapter adapter, LookActions actions, String clockFormat, boolean motion) {
        super(ctx, adapter, actions, motion);
        this.p = p;
        this.clockFormat = clockFormat;
        font = ctx.getResources().getFont(R.font.vt323);
    }

    static CrtHome attach(Context ctx, CrtTone p, FrameLayout root, AppAdapter adapter, TextView wifi, String clockFormat,
                          boolean motion, LookActions actions) {
        CrtHome c = new CrtHome(ctx, p, adapter, actions, clockFormat, motion);
        c.attachTo(root, wifi);
        return c;
    }

    private TextView text(float sp, int color) {
        TextView t = new TextView(ctx);
        t.setTypeface(font);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setFocusable(false);
        t.setShadowLayer(dp(5), 0, 0, p.glow);   // the phosphor's glow
        return t;
    }

    @Override
    protected void build() {
        view.setBackgroundColor(0xFF000000);
        view.addView(new Tube(ctx), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout screen = new FrameLayout(ctx);
        screen.setPadding(dp(46), dp(30), dp(46), dp(28));
        view.addView(screen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        cl.rightMargin = dp(300);
        screen.addView(content, cl);
        String[] header = {
                ctx.getString(R.string.crt_header),
                "==============================================",
                ctx.getString(R.string.crt_connected, upper(host)),
                "",
                "> " + ctx.getString(R.string.crt_select),
        };
        TextView[] lines = new TextView[header.length];
        for (int i = 0; i < header.length; i++) {
            lines[i] = text(19, p.fg);
            lines[i].setMinHeight(dp(21));
            lines[i].setText(header[i]);
            content.addView(lines[i]);
        }
        tabsLine = text(17, p.fg);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.topMargin = dp(10);
        tl.bottomMargin = dp(6);
        content.addView(tabsLine, tl);
        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroller = scroll;

        box = text(17, p.fg);
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.TOP);
        bl.topMargin = dp(118);
        screen.addView(box, bl);

        LinearLayout prompt = new LinearLayout(ctx);
        prompt.setGravity(Gravity.CENTER_VERTICAL);
        TextView gt = text(20, p.fg);
        gt.setText("> ");
        prompt.addView(gt);
        cursor = new View(ctx);
        cursor.setBackgroundColor(p.fg);
        prompt.addView(cursor, new LinearLayout.LayoutParams(dp(10), dp(17)));
        screen.addView(prompt, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.BOTTOM));
        TextView hint = text(14, p.dim);
        hint.setShadowLayer(0, 0, 0, 0);
        hint.setText(ctx.getString(R.string.crt_hint));
        screen.addView(hint, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.BOTTOM));

        if (motion) {
            View band = new View(ctx);
            band.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0, CrtTone.withAlpha(p.fg, 0x12), 0}));
            view.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(90)));
            view.post(() -> {
                ObjectAnimator roll = ObjectAnimator.ofFloat(band, View.TRANSLATION_Y, -dp(90), view.getHeight());
                roll.setDuration(7000);
                roll.setRepeatCount(ValueAnimator.INFINITE);
                roll.setInterpolator(new LinearInterpolator());
                roll.start();
            });
            typeIn(lines, header);
        }
        View scan = new Scanlines(ctx);
        view.addView(scan, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** The header writes itself, letter by letter, when Home comes up. */
    private void typeIn(TextView[] lines, String[] header) {
        for (TextView t : lines) t.setText("");
        list.setVisibility(View.INVISIBLE);
        final int[] at = {0, 0};
        Runnable step = new Runnable() {
            @Override public void run() {
                if (!view.isAttachedToWindow() && at[0] > 0) return;
                for (int k = 0; k < 3 && at[0] < header.length; k++) {
                    if (at[1] >= header[at[0]].length()) {
                        at[0]++;
                        at[1] = 0;
                        continue;
                    }
                    at[1]++;
                    lines[at[0]].setText(header[at[0]].substring(0, at[1]));
                }
                if (at[0] < header.length) view.postDelayed(this, 16);
                else list.setVisibility(View.VISIBLE);
            }
        };
        view.postDelayed(step, 120);
    }

    @Override
    protected View row(Row r, int index, int count) {
        TextView t = text(23, p.fg);
        t.setText("[ " + upper(r.label) + " ]");
        t.setPadding(dp(10), dp(3), dp(10), dp(3));
        t.setSingleLine(true);
        prepare(t, r);
        t.setOnFocusChangeListener((v, focused) -> {
            t.setBackgroundColor(focused ? p.fg : 0);
            t.setTextColor(focused ? CrtTone.INK : p.fg);
            t.setShadowLayer(focused ? 0 : dp(5), 0, 0, focused ? 0 : p.glow);
            if (focused) {
                chosen = upper(r.label);
                chosenIndex = index + 1;
                chosenCount = count;
                renderBox();
            }
        });
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l.bottomMargin = dp(2);
        t.setLayoutParams(l);
        t.setMinWidth(dp(260));
        return t;
    }

    @Override
    protected void onTab() {
        SpannableStringBuilder b = new SpannableStringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) b.append("   ");
            int a = b.length();
            b.append(' ').append(String.valueOf(i + 1)).append(' ').append(upper(tabName(i))).append(' ');
            if (i == tab) {
                b.setSpan(new BackgroundColorSpan(p.fg), a, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                b.setSpan(new ForegroundColorSpan(CrtTone.INK), a, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        tabsLine.setText(b);
    }

    @Override
    protected void onMinute() {
        renderBox();
    }

    @Override
    protected void onBlink() {
        cursor.setVisibility(cursorOn ? View.VISIBLE : View.INVISIBLE);
        // Now and then the tube flickers.
        if (random.nextInt(9) == 0) {
            view.setAlpha(0.92f);
            view.postDelayed(() -> view.setAlpha(1f), 70);
        }
    }

    private void renderBox() {
        if (box == null) return;
        LocalDateTime now = LocalDateTime.now();
        boolean is24 = ClockFormat.is24(ctx, clockFormat);
        String time = now.format(DateTimeFormatter.ofPattern(is24 ? "HH:mm" : "h:mm a", locale));
        String date = now.format(DateTimeFormatter.ofPattern("dd-MM-yyyy", locale));
        String border = "+" + repeat('-', BOX) + "+";
        StringBuilder b = new StringBuilder(border).append('\n');
        boxLine(b, ctx.getString(R.string.crt_time), time);
        boxLine(b, ctx.getString(R.string.crt_date), date);
        boxLine(b, ctx.getString(R.string.look_network), networkText);
        boxLine(b, ctx.getString(R.string.look_uptime), uptime());
        boxLine(b, ctx.getString(R.string.look_apps), String.valueOf(appCount()));
        b.append(border).append("\n\n");
        if (chosenCount > 0) {
            b.append(' ').append(ctx.getString(R.string.crt_program)).append(' ')
                    .append(String.format(Locale.ROOT, "%02d/%02d", chosenIndex, chosenCount)).append("\n ");
            b.append(chosen.length() > BOX ? chosen.substring(0, BOX) : chosen);
        }
        box.setText(b);
    }

    /** "| KEY ....... value |", dotted to the box's width. */
    private void boxLine(StringBuilder b, String key, String value) {
        String k = upper(key) + " ";
        String v = " " + upper(value == null ? "" : value);
        int dots = BOX - 2 - k.length() - v.length();
        if (dots < 1) {
            v = v.substring(0, Math.max(1, v.length() + dots - 1));
            dots = 1;
        }
        b.append("| ").append(k).append(repeat('.', dots)).append(v).append(" |").append('\n');
    }

    /** [c] [n] times (String.repeat is newer than this launcher's oldest Android). */
    static String repeat(char c, int n) {
        char[] a = new char[Math.max(0, n)];
        java.util.Arrays.fill(a, c);
        return new String(a);
    }

    /** The tube: a dark centre fading to black, with the corners darkened. Drawn once. */
    private final class Tube extends View {
        private final Paint paint = new Paint();

        Tube(Context c) {
            super(c);
            setFocusable(false);
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            paint.setShader(new RadialGradient(w / 2, h / 2, Math.max(w, h) * 0.62f, new int[]{p.tube, 0xFF020302, 0xFF000000},
                    new float[]{0f, 0.75f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        }
    }

    /** Scanlines over everything, and the vignette of a curved tube. Drawn once. */
    private final class Scanlines extends View {
        private final Paint paint = new Paint();

        Scanlines(Context c) {
            super(c);
            setFocusable(false);
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            paint.setShader(null);
            paint.setColor(0x47000000);
            float step = Math.max(3, dp(2));
            for (float y = 0; y < h; y += step) canvas.drawRect(0, y, w, y + step / 2, paint);
            paint.setShader(new RadialGradient(w / 2, h / 2, Math.max(w, h) * 0.7f, new int[]{0x00000000, 0x00000000, 0xCC000000},
                    new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new LinearGradient(0, 0, 0, h, new int[]{0x33000000, 0, 0, 0x33000000}, new float[]{0f, 0.08f, 0.92f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        }
    }
}
