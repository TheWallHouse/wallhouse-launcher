package com.gathin.tvhome;

import android.app.ActivityManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.Locale;

/**
 * Terminal (Aspect.TERMINAL) over Home's own views: a tuned Linux terminal, full screen on a terminal's black. A tab
 * bar across the top (inicio, todas, sistema, the TV as host), a header in place of the greeting and clock (a prompt
 * in coloured segments, the WallHouse logo in ASCII beside the TV's facts like fastfetch, the time large), and a
 * command line just over the dock that completes itself with the focused app ("> open netflix"). A status bar along
 * the bottom like tmux's: the tab, the memory and storage in use, the date and time. The tiles are Orbit's dark glass
 * (AppAdapter.orbitTiles) in the monospaced font, lit in colour when focused. Focus, keys, the dock and the settings
 * are Home as it is: nothing here takes focus.
 */
final class TerminalSkin {
    private static final long MINUTE_MS = 60_000L;
    private static final long BLINK_MS = 550L;
    /** The logo beside the TV's facts. Own drawing: no distribution's logo. */
    static final String LOGO = " _       __\n| |     / /\n| | /| / /\n| |/ |/ /\n|__/|__/\n  wallhouse";

    private final Context ctx;
    private final TerminalPalette p;
    private final AppAdapter adapter;
    private final float density;
    private final Typeface mono, monoBold;
    private final Locale locale;
    private final String host, tvName;
    private final boolean blink;
    private final TextView[] tabs = new TextView[2];
    private final TextView[] pills = new TextView[2];
    private TextView facts, command, usage;
    private String networkText = "";
    private String target = "";
    private boolean cursorOn = true;

    private TerminalSkin(Context ctx, TerminalPalette p, AppAdapter adapter, boolean blink) {
        this.ctx = ctx;
        this.p = p;
        this.adapter = adapter;
        this.blink = blink;
        density = ctx.getResources().getDisplayMetrics().density;
        mono = font(ctx);
        monoBold = ctx.getResources().getFont(R.font.jetbrains_mono_bold);
        locale = ctx.getResources().getConfiguration().getLocales().get(0);
        tvName = deviceName(ctx);
        host = slug(tvName);
    }

    static Typeface font(Context ctx) {
        return ctx.getResources().getFont(R.font.jetbrains_mono);
    }

    /**
     * Puts the look on Home. [root] is Home's FrameLayout, [hidden] the views it replaces (the sky, the glow, the top
     * shelf), [leftBlock] the greeting and clock column (its children are hidden and the header takes their place),
     * [topButtons] the pills, [wifi] the network pill whose text the facts repeat.
     */
    static TerminalSkin apply(Context ctx, TerminalPalette p, AppAdapter adapter, FrameLayout root, View[] hidden,
                              ViewGroup leftBlock, ViewGroup topButtons, TextView wifi, String clockFormat, boolean blink) {
        TerminalSkin s = new TerminalSkin(ctx, p, adapter, blink);
        root.setBackgroundColor(p.bg);
        for (View v : hidden) if (v != null) v.setVisibility(View.GONE);
        s.monoEverywhere(root);
        s.plainButtons(topButtons);
        View column = (View) ((View) leftBlock.getParent()).getParent();
        s.addTabBar(root, column);
        s.addStatusBar(root, column, clockFormat);
        s.addHeader(leftBlock, clockFormat);
        if (wifi != null) {
            s.networkText = String.valueOf(wifi.getText());
            s.renderFacts();
            // La red ya sale en la ficha: sin su botón, la cabecera tiene casi todo el ancho.
            wifi.setVisibility(View.GONE);
            wifi.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
                @Override public void onTextChanged(CharSequence c, int a, int b, int d) {}
                @Override public void afterTextChanged(Editable e) {
                    s.networkText = e.toString();
                    s.renderFacts();
                }
            });
        }
        s.tick(root);
        return s;
    }

    /** The focused tile moved: the command line completes itself with its name, and the tab follows its row. */
    void onFocus(int position, int columns) {
        target = adapter.isEmptyAt(position) ? "" : slug(adapter.labelAt(position));
        renderCommand();
        boolean dock = position < Math.max(1, columns);
        for (int i = 0; i < 2; i++) {
            boolean on = (i == 0) == dock;
            tabs[i].setTextColor(on ? p.fg : p.muted);
            tabs[i].setText((on ? "● " : "") + tabName(i));
            pill(pills[i], on);
        }
    }

    private String tabName(int i) {
        return (i + 1) + " " + ctx.getString(i == 0 ? R.string.look_home : R.string.look_all);
    }

    // ---- Building ------------------------------------------------------------------------------------------

    private int dp(float v) {
        return Math.round(v * density);
    }

    private TextView text(float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(bold ? monoBold : mono);
        t.setIncludeFontPadding(false);
        t.setFocusable(false);
        t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return t;
    }

    private TextClock clock(float sp, int color, String h24, String h12, String clockFormat) {
        TextClock c = new TextClock(ctx);
        c.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        c.setTextColor(color);
        c.setTypeface(mono);
        c.setIncludeFontPadding(false);
        c.setFocusable(false);
        c.setFormat24Hour("12".equals(clockFormat) ? h12 : h24);
        c.setFormat12Hour("24".equals(clockFormat) ? h24 : h12);
        return c;
    }

    private void monoEverywhere(View v) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            Typeface now = t.getTypeface();
            t.setTypeface(now != null && now.isBold() ? monoBold : mono);
            t.setLetterSpacing(0f);
            t.setAllCaps(false);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) monoEverywhere(g.getChildAt(i));
        }
    }

    /** The top buttons as plain terminal text: no fill, a hairline, the accent when focused. */
    private void plainButtons(ViewGroup buttons) {
        for (int i = 0; i < buttons.getChildCount(); i++) {
            View v = buttons.getChildAt(i);
            if (v instanceof TextView) {
                TextView t = (TextView) v;
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                t.setPadding(dp(10), dp(6), dp(12), dp(6));
                t.setCompoundDrawablePadding(dp(6));
                t.setMinHeight(0);
                t.setMinimumHeight(0);
            }
            StateListDrawable states = new StateListDrawable();
            states.addState(new int[]{android.R.attr.state_focused}, box(TerminalPalette.withAlpha(p.accent, 0x26), p.accent));
            states.addState(new int[]{}, box(p.bg, p.border));
            v.setBackground(states);
            if (v instanceof TextView) {
                TextView t = (TextView) v;
                t.setTextColor(p.fg);
                t.setCompoundDrawableTintList(ColorStateList.valueOf(p.muted));
            }
        }
    }

    private GradientDrawable box(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(6));
        d.setStroke(Math.max(1, dp(1)), stroke);
        return d;
    }

    private void pill(TextView t, boolean on) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(5));
        d.setColor(on ? p.accent : 0);
        t.setBackground(d);
        t.setTextColor(on ? 0xFF05070A : p.muted);
        t.setTypeface(on ? monoBold : mono);
    }

    private void addTabBar(FrameLayout root, View column) {
        FrameLayout bar = new FrameLayout(ctx);
        bar.setBackgroundColor(p.panel);
        bar.setPadding(dp(30), 0, dp(30), 0);
        LinearLayout left = new LinearLayout(ctx);
        left.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < 2; i++) {
            TextView t = text(12, i == 0 ? p.fg : p.muted, false);
            t.setText((i == 0 ? "● " : "") + tabName(i));
            if (i > 0) t.setPadding(dp(18), 0, 0, 0);
            tabs[i] = t;
            left.addView(t);
        }
        TextView system = text(12, p.muted, false);
        system.setText("3 " + ctx.getString(R.string.look_system));
        system.setPadding(dp(18), 0, 0, 0);
        left.addView(system);
        bar.addView(left, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.START | Gravity.CENTER_VERTICAL));
        TextView right = text(12, p.muted, false);
        right.setText(host + " — zsh");
        bar.addView(right, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL));
        View line = new View(ctx);
        line.setBackgroundColor(p.border);
        bar.addView(line, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)), Gravity.BOTTOM));
        // Under the focus frame (the last child), over everything else.
        root.addView(bar, Math.max(0, root.getChildCount() - 1), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32), Gravity.TOP));
        column.setPadding(column.getPaddingLeft(), column.getPaddingTop() + dp(32), column.getPaddingRight(), column.getPaddingBottom());
    }

    private void addStatusBar(FrameLayout root, View column, String clockFormat) {
        FrameLayout bar = new FrameLayout(ctx);
        bar.setBackgroundColor(p.panel);
        bar.setPadding(dp(12), 0, dp(12), 0);
        View line = new View(ctx);
        line.setBackgroundColor(p.border);
        bar.addView(line, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)), Gravity.TOP));
        LinearLayout left = new LinearLayout(ctx);
        left.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < 2; i++) {
            TextView t = text(12, p.muted, false);
            t.setText(tabName(i));
            t.setPadding(dp(10), dp(3), dp(10), dp(3));
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            l.rightMargin = dp(4);
            pills[i] = t;
            pill(t, i == 0);
            left.addView(t, l);
        }
        bar.addView(left, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.START | Gravity.CENTER_VERTICAL));
        LinearLayout right = new LinearLayout(ctx);
        right.setGravity(Gravity.CENTER_VERTICAL);
        usage = text(12, p.fg, false);
        right.addView(usage);
        String pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEdMMM");
        TextClock when = clock(12, 0xFF05070A, pattern + " · HH:mm", pattern + " · h:mm a", clockFormat);
        when.setTypeface(monoBold);
        when.setPadding(dp(10), dp(3), dp(10), dp(3));
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(5));
        g.setColor(p.green);
        when.setBackground(g);
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wl.leftMargin = dp(16);
        right.addView(when, wl);
        bar.addView(right, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.END | Gravity.CENTER_VERTICAL));
        root.addView(bar, Math.max(0, root.getChildCount() - 1), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(30), Gravity.BOTTOM));
        column.setPadding(column.getPaddingLeft(), column.getPaddingTop(), column.getPaddingRight(), column.getPaddingBottom() + dp(30));
    }

    private void addHeader(ViewGroup leftBlock, String clockFormat) {
        for (int i = 0; i < leftBlock.getChildCount(); i++) leftBlock.getChildAt(i).setVisibility(View.GONE);
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.VERTICAL);

        // The prompt: three segments and the command.
        LinearLayout prompt = new LinearLayout(ctx);
        prompt.setGravity(Gravity.CENTER_VERTICAL);
        prompt.addView(segment(host, p.accent, true));
        prompt.addView(segment("~", p.accent2, false));
        TextClock now = clock(12, 0xFF05070A, "HH:mm", "h:mm", clockFormat);
        now.setTypeface(monoBold);
        prompt.addView(segment(now, p.green, false));
        TextView cmd = text(14, p.fg, false);
        SpannableStringBuilder c = new SpannableStringBuilder("> ");
        c.setSpan(new ForegroundColorSpan(p.green), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        c.append("fastfetch");
        cmd.setText(c);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.leftMargin = dp(14);
        prompt.addView(cmd, cl);
        header.addView(prompt);

        // The logo, the facts and the time.
        LinearLayout body = new LinearLayout(ctx);
        body.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text(10, p.accent, true);
        logo.setText(LOGO);
        logo.setLineSpacing(0, 1.05f);
        body.addView(logo);
        LinearLayout factsColumn = new LinearLayout(ctx);
        factsColumn.setOrientation(LinearLayout.VERTICAL);
        facts = text(12, p.fg, false);
        facts.setLineSpacing(dp(2), 1f);
        factsColumn.addView(facts);
        LinearLayout swatches = new LinearLayout(ctx);
        for (int color : new int[]{p.accent, p.accent2, p.green, p.warm, p.fg}) {
            View sw = new View(ctx);
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(2));
            d.setColor(color);
            sw.setBackground(d);
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(dp(20), dp(9));
            sl.rightMargin = dp(5);
            swatches.addView(sw, sl);
        }
        LinearLayout.LayoutParams swl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swl.topMargin = dp(9);
        factsColumn.addView(swatches, swl);
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fl.leftMargin = dp(26);
        body.addView(factsColumn, fl);
        LinearLayout time = new LinearLayout(ctx);
        time.setOrientation(LinearLayout.VERTICAL);
        TextClock big = clock(52, p.fg, "HH:mm", "h:mm", clockFormat);
        big.setSingleLine(true);
        time.addView(big);
        String datePattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM");
        TextClock date = clock(13, p.muted, datePattern, datePattern, clockFormat);
        date.setSingleLine(true);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dl.topMargin = dp(4);
        time.addView(date, dl);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.leftMargin = dp(36);
        body.addView(time, tl);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl.topMargin = dp(10);
        header.addView(body, bl);

        // The command line over the dock, and the keys.
        LinearLayout line = new LinearLayout(ctx);
        line.setGravity(Gravity.CENTER_VERTICAL);
        command = text(15, p.fg, false);
        command.setSingleLine(true);
        line.addView(command, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView hint = text(11, p.muted, false);
        hint.setText(ctx.getString(R.string.terminal_hint));
        line.addView(hint);
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ll.topMargin = dp(12);
        header.addView(line, ll);

        leftBlock.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderFacts();
        renderCommand();
        renderUsage();
    }

    private View segment(String label, int color, boolean first) {
        TextView t = text(12, 0xFF05070A, true);
        t.setText(label);
        return segment(t, color, first);
    }

    private View segment(TextView t, int color, boolean first) {
        int tip = dp(8);
        t.setPadding(first ? dp(11) : tip + dp(9), dp(5), tip + dp(9), dp(5));
        t.setBackground(new Chevron(color, tip, first));
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l.rightMargin = -tip + dp(2);
        t.setLayoutParams(l);
        return t;
    }

    // ---- Rendering -----------------------------------------------------------------------------------------

    private void renderFacts() {
        if (facts == null) return;
        long minutes = SystemClock.elapsedRealtime() / MINUTE_MS;
        SpannableStringBuilder b = new SpannableStringBuilder();
        fact(b, ctx.getString(R.string.look_tv), tvName);
        fact(b, ctx.getString(R.string.terminal_os), "Android " + Build.VERSION.RELEASE);
        fact(b, ctx.getString(R.string.terminal_screen), screen());
        fact(b, ctx.getString(R.string.look_network), networkText);
        fact(b, ctx.getString(R.string.look_uptime), ctx.getString(R.string.look_uptime_value, (int) (minutes / 60), (int) (minutes % 60)));
        fact(b, ctx.getString(R.string.terminal_theme), p.name);
        b.delete(b.length() - 1, b.length());
        facts.setText(b);
        // Ancho de la línea más larga: sin esto el TextView se queda con el ancho de la primera medida y corta.
        float w0 = 0;
        for (String line : b.toString().split("\n")) w0 = Math.max(w0, facts.getPaint().measureText(line));
        final float widest = w0;
        final int need = (int) Math.ceil(widest * 1.1f) + dp(8);   // +10 %: las claves van en negrita, más anchas
        // Ancho fijo en los parámetros: con wrap_content se quedaba en el de la primera medida.
        facts.post(() -> {
            ViewGroup.LayoutParams lp = facts.getLayoutParams();
            if (lp != null && lp.width != need) { lp.width = need; facts.setLayoutParams(lp); }
        });
    }

    /** "key      value": keys padded to one width in the monospaced font, so the values line up. */
    private void fact(SpannableStringBuilder b, String key, String value) {
        int start = b.length();
        b.append(String.format(Locale.ROOT, "%-10s", key));
        b.setSpan(new ForegroundColorSpan(p.accent), start, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), start, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.append(value == null ? "" : value).append('\n');
    }

    private void renderCommand() {
        if (command == null) return;
        SpannableStringBuilder b = new SpannableStringBuilder("> ");
        b.setSpan(new ForegroundColorSpan(p.green), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.append("open ");
        int a = b.length();
        b.append('█');
        b.setSpan(new ForegroundColorSpan(cursorOn ? p.fg : 0), a, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        a = b.length();
        b.append(target);
        b.setSpan(new ForegroundColorSpan(p.muted), a, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        command.setText(b);
    }

    private void renderUsage() {
        if (usage == null) return;
        SpannableStringBuilder b = new SpannableStringBuilder();
        usage(b, ctx.getString(R.string.terminal_ram), memoryUsed());
        b.append("   ");
        usage(b, ctx.getString(R.string.terminal_disk), storageUsed());
        usage.setText(b);
    }

    /** "ram ████░░░░░░ 58%": ten blocks, the used ones in the green. */
    private void usage(SpannableStringBuilder b, String label, int percent) {
        b.append(label).append(' ');
        int full = Math.round(percent / 10f);
        int a = b.length();
        for (int i = 0; i < 10; i++) b.append(i < full ? '█' : '░');
        b.setSpan(new ForegroundColorSpan(p.green), a, a + full, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.setSpan(new ForegroundColorSpan(p.border), a + full, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.append(' ').append(String.valueOf(percent)).append('%');
    }

    private void tick(View root) {
        Runnable minute = new Runnable() {
            @Override public void run() {
                if (!root.isAttachedToWindow()) return;
                renderFacts();
                renderUsage();
                root.postDelayed(this, MINUTE_MS);
            }
        };
        root.postDelayed(minute, MINUTE_MS);
        if (!blink) return;
        Runnable cursor = new Runnable() {
            @Override public void run() {
                if (!root.isAttachedToWindow()) return;
                cursorOn = !cursorOn;
                renderCommand();
                root.postDelayed(this, BLINK_MS);
            }
        };
        root.postDelayed(cursor, BLINK_MS);
    }

    // ---- The TV's facts --------------------------------------------------------------------------------------

    private String screen() {
        try {
            Display d = ((android.hardware.display.DisplayManager) ctx.getSystemService(Context.DISPLAY_SERVICE))
                    .getDisplay(Display.DEFAULT_DISPLAY);
            Display.Mode m = d.getMode();
            return m.getPhysicalWidth() + "×" + m.getPhysicalHeight();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private int memoryUsed() {
        try {
            ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            return mi.totalMem > 0 ? (int) Math.round(100.0 * (mi.totalMem - mi.availMem) / mi.totalMem) : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private static int storageUsed() {
        try {
            StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
            long total = fs.getTotalBytes();
            return total > 0 ? (int) Math.round(100.0 * (total - fs.getAvailableBytes()) / total) : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /** The TV's name as it gives it ("Salón"), or "tv" when it has none. */
    static String deviceName(Context ctx) {
        String name = null;
        try {
            name = Settings.Global.getString(ctx.getContentResolver(), Settings.Global.DEVICE_NAME);
        } catch (RuntimeException ignored) {
            // Some boxes don't let apps read it.
        }
        return name == null || name.trim().isEmpty() ? "tv" : name.trim();
    }

    /** The TV's name as a host name ("Habitación 2" → habitacion-2), or "home" when it has none. */
    static String hostName(Context ctx) {
        String name = null;
        try {
            name = Settings.Global.getString(ctx.getContentResolver(), Settings.Global.DEVICE_NAME);
        } catch (RuntimeException ignored) {
            // Some boxes don't let apps read it.
        }
        return slug(name);
    }

    static String slug(String name) {
        if (name == null) return "home";
        String s = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+]+", "-").replaceAll("^-+|-+$", "");
        if (s.length() > 20) s = s.substring(0, 20).replaceAll("-+$", "");
        return s.isEmpty() ? "home" : s;
    }

    /** A prompt segment: filled, its right end an arrow, its left end notched unless it is the first. */
    private final class Chevron extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int tip;
        private final boolean first;

        Chevron(int color, int tip, boolean first) {
            this.tip = tip;
            this.first = first;
            paint.setColor(color);
        }

        @Override public void draw(Canvas canvas) {
            Rect r = getBounds();
            float mid = r.exactCenterY();
            path.reset();
            path.moveTo(r.left, r.top);
            path.lineTo(r.right - tip, r.top);
            path.lineTo(r.right, mid);
            path.lineTo(r.right - tip, r.bottom);
            path.lineTo(r.left, r.bottom);
            if (!first) path.lineTo(r.left + tip, mid);
            path.close();
            canvas.drawPath(path, paint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
