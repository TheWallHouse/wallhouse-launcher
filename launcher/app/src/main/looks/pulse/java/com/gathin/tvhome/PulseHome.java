package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.Random;

/**
 * Pulse (Aspect.PULSE): Home as a game console's menu, with none of a console's names, symbols or sounds. A row of
 * rounded tiles across the top, every app and then the inputs and the settings; the focused one grows, takes a white
 * ring and its name beside it. Under the row the focused app large with its Open button, and behind it a soft glow in
 * the app's own colour. The sky is a gradient with waves of light moving slowly and specks drifting up.
 */
final class PulseHome extends ListLook {
    private static final float TILE = 64f, TILE_ON = 92f;

    private final PulseTone p;
    private final Typeface light, medium;
    private final String clockFormat;
    private TextView heroName, heroSub, network;
    private View glow;
    /** The tile focused last: ▼ from the top bar goes back to it, not to whatever tile lies under the icon. */
    private View lastTile;

    private PulseHome(Context ctx, PulseTone p, AppAdapter adapter, LookActions actions, String clockFormat, boolean motion) {
        super(ctx, adapter, actions, motion);
        this.p = p;
        this.clockFormat = clockFormat;
        light = ctx.getResources().getFont(R.font.outfit_light);
        medium = ctx.getResources().getFont(R.font.outfit_medium);
    }

    static PulseHome attach(Context ctx, PulseTone p, FrameLayout root, AppAdapter adapter, TextView wifi, String clockFormat,
                            boolean motion, LookActions actions) {
        PulseHome h = new PulseHome(ctx, p, adapter, actions, clockFormat, motion);
        h.attachTo(root, wifi);
        return h;
    }

    @Override
    protected boolean tabbed() {
        return false;
    }

    private TextView text(Typeface face, float sp, int color) {
        TextView t = new TextView(ctx);
        t.setTypeface(face);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setFocusable(false);
        return t;
    }

    @Override
    protected void build() {
        view.setBackgroundColor(p.bottom);
        view.addView(new Sky(ctx), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        glow = new View(ctx);
        glow.setAlpha(0.45f);
        FrameLayout.LayoutParams gl = new FrameLayout.LayoutParams(dp(520), dp(380), Gravity.END | Gravity.BOTTOM);
        gl.rightMargin = -dp(90);
        gl.bottomMargin = -dp(60);
        view.addView(glow, gl);

        // The top bar: the TV as the user, the network and the time.
        FrameLayout bar = new FrameLayout(ctx);
        LinearLayout me = new LinearLayout(ctx);
        me.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = text(medium, 11, 0xFFFFFFFF);
        avatar.setGravity(Gravity.CENTER);
        avatar.setText(host.isEmpty() ? "?" : upper(host.substring(0, 1)));
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColors(new int[]{p.wave(0xFF), p.top});
        avatar.setBackground(ring);
        me.addView(avatar, new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView who = text(light, 13, 0xFFFFFFFF);
        who.setText(host);
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wl.leftMargin = dp(9);
        me.addView(who, wl);
        bar.addView(me, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL));
        LinearLayout status = new LinearLayout(ctx);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setClipChildren(false);
        // Entradas y ajustes como iconos redondos en la barra, como en una consola: se llega con ▲ desde la fila.
        status.addView(roundButton(R.drawable.ic_input, R.string.look_inputs, actions::inputs, null));
        LinearLayout.LayoutParams sbl = new LinearLayout.LayoutParams(dp(34), dp(34));
        sbl.leftMargin = dp(10);
        sbl.rightMargin = dp(22);
        status.addView(roundButton(R.drawable.ic_settings, R.string.look_settings, () -> Overlay.openTvSettings(ctx), actions::launcherSettings), sbl);
        network = text(light, 12, 0xB3FFFFFF);
        status.addView(network);
        TextClock clock = new TextClock(ctx);
        clock.setTypeface(light);
        clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        clock.setTextColor(0xFFFFFFFF);
        clock.setFormat24Hour("12".equals(clockFormat) ? "h:mm a" : "HH:mm");
        clock.setFormat12Hour("24".equals(clockFormat) ? "HH:mm" : "h:mm a");
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.leftMargin = dp(18);
        status.addView(clock, cl);
        bar.addView(status, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.CENTER_VERTICAL));
        bar.setClipChildren(false);
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36), Gravity.TOP);
        bl.topMargin = dp(14);
        bl.leftMargin = bl.rightMargin = dp(40);
        view.addView(bar, bl);

        // The row of tiles.
        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setClipChildren(false);
        scroll.setPadding(dp(40), dp(8), dp(40), dp(16));
        list = new LinearLayout(ctx);
        list.setGravity(Gravity.TOP);
        list.setClipChildren(false);
        scroll.addView(list, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams sl = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(130), Gravity.TOP);
        sl.topMargin = dp(58);
        view.addView(scroll, sl);
        scroller = scroll;

        // The focused app, large.
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.VERTICAL);
        heroName = text(light, 40, 0xFFFFFFFF);
        heroName.setSingleLine(true);
        heroName.setEllipsize(TextUtils.TruncateAt.END);
        hero.addView(heroName);
        heroSub = text(light, 14, 0xB8FFFFFF);
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hl.topMargin = dp(10);
        hl.bottomMargin = 0;
        hero.addView(heroSub, hl);
        FrameLayout.LayoutParams hel = new FrameLayout.LayoutParams(dp(480), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.TOP);
        hel.leftMargin = dp(40);
        hel.topMargin = dp(236);
        view.addView(hero, hel);

        TextView hint = text(light, 11, 0x80FFFFFF);
        hint.setText(ctx.getString(R.string.pulse_hint));
        FrameLayout.LayoutParams hil = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.BOTTOM);
        hil.leftMargin = dp(40);
        hil.bottomMargin = dp(22);
        view.addView(hint, hil);
    }

    /** Only the apps: the inputs and the settings are icons in the top bar. */
    @Override
    protected java.util.List<Row> rows() {
        java.util.List<Row> out = new java.util.ArrayList<>();
        for (Row r : super.rows()) if (r.position >= 0) out.add(r);
        return out;
    }

    /** A round icon in the top bar: white when focused, with its name in the hero; [longRun] on a long press. */
    private View roundButton(int icon, int name, Runnable run, Runnable longRun) {
        ImageView b = new ImageView(ctx);
        b.setImageResource(icon);
        b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0x1FFFFFFF);
        b.setBackground(bg);
        b.setColorFilter(0xFFFFFFFF);
        b.setFocusable(true);
        b.setClickable(true);
        b.setContentDescription(ctx.getString(name));
        b.setOnClickListener(v -> run.run());
        if (longRun != null) b.setOnLongClickListener(v -> { longRun.run(); return true; });
        b.setOnKeyListener((v, keyCode, e) -> {
            if (keyCode != android.view.KeyEvent.KEYCODE_DPAD_DOWN || lastTile == null || !lastTile.isAttachedToWindow()) return false;
            if (e.getAction() == android.view.KeyEvent.ACTION_DOWN) lastTile.requestFocus();
            return true;
        });
        b.setOnFocusChangeListener((v, focused) -> {
            bg.setColor(focused ? 0xFFFFFFFF : 0x1FFFFFFF);
            b.setColorFilter(focused ? 0xFF111111 : 0xFFFFFFFF);
            v.animate().scaleX(focused ? 1.15f : 1f).scaleY(focused ? 1.15f : 1f).setDuration(motion ? 160 : 0).start();
            if (focused) {
                heroName.setText(ctx.getString(name));
                heroSub.setText(ctx.getString(R.string.pulse_system));
                glow.setBackground(null);   // sin el color de la última app
            }
        });
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        return b;
    }

    @Override
    protected View row(Row r, int index, int count) {
        LinearLayout item = new LinearLayout(ctx);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setClipChildren(false);
        FrameLayout tile = new FrameLayout(ctx);
        int color = r.position >= 0 ? adapter.ambientColorAt(r.position) : 0xFF5A6270;
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{color, darker(color)});
        bg.setCornerRadius(dp(14));
        tile.setBackground(bg);
        tile.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) { o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(14)); }
        });
        tile.setClipToOutline(true);
        Drawable art = r.position >= 0 ? adapter.iconAt(r.position) : null;   // cuadrada: el banner salía cortado
        if (art != null) {
            ImageView img = new ImageView(ctx);
            img.setImageDrawable(art);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            tile.addView(img, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            TextView initial = text(medium, 24, 0xFFFFFFFF);
            initial.setGravity(Gravity.CENTER);
            initial.setText(r.label.isEmpty() ? "?" : upper(r.label.substring(0, 1)));
            tile.addView(initial, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        View ringView = new View(ctx);
        GradientDrawable ring = new GradientDrawable();
        ring.setCornerRadius(dp(14));
        ring.setStroke(dp(3), 0xFFFFFFFF);
        ringView.setBackground(ring);
        ringView.setVisibility(View.INVISIBLE);
        tile.addView(ringView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        item.addView(tile, new LinearLayout.LayoutParams(dp(TILE), dp(TILE)));
        TextView label = text(light, 17, 0xFFFFFFFF);
        label.setText(r.label);
        label.setSingleLine(true);
        label.setVisibility(View.GONE);
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ll.leftMargin = dp(12);
        ll.rightMargin = dp(8);
        item.addView(label, ll);
        prepare(item, r);
        item.setOnFocusChangeListener((v, focused) -> {
            ringView.setVisibility(focused ? View.VISIBLE : View.INVISIBLE);
            label.setVisibility(focused ? View.VISIBLE : View.GONE);
            tile.setElevation(focused ? dp(10) : 0);
            size(tile, focused ? TILE_ON : TILE);
            if (focused) {
                lastTile = v;
                heroName.setText(r.label);
                heroSub.setText(ctx.getString(r.position >= 0 ? R.string.pulse_app : R.string.pulse_system));
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setGradientType(GradientDrawable.RADIAL_GRADIENT);
                g.setGradientRadius(dp(260));
                g.setColors(new int[]{color, 0x00000000 | (color & 0xFFFFFF)});
                glow.setBackground(g);
            }
        });
        LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(TILE_ON + 8));
        il.rightMargin = dp(14);
        item.setLayoutParams(il);
        return item;
    }

    /** The tile grows to [to] dp (or shrinks back), smoothly when motion is on. */
    private void size(View tile, float to) {
        ViewGroup.LayoutParams l = tile.getLayoutParams();
        int target = dp(to);
        if (!motion) {
            l.width = l.height = target;
            tile.setLayoutParams(l);
            return;
        }
        ValueAnimator a = ValueAnimator.ofInt(l.width, target);
        a.setDuration(260);
        a.setInterpolator(new android.view.animation.DecelerateInterpolator());
        a.addUpdateListener(an -> {
            l.width = l.height = (int) an.getAnimatedValue();
            tile.setLayoutParams(l);
        });
        a.start();
    }

    private static int darker(int c) {
        return 0xFF000000 | (((c >> 16) & 0xFF) * 55 / 100 << 16) | (((c >> 8) & 0xFF) * 55 / 100 << 8) | ((c & 0xFF) * 55 / 100);
    }

    @Override
    protected void onMinute() {
        if (network != null) network.setText(networkText);
    }

    /**
     * The waves: five lines of light across the lower half, each a sum of two slow sines, and specks drifting up.
     * Shared with the screensaver (PulseDream); [t] in ms, [base] the first line's height as a share of [h].
     */
    static void waves(Canvas c, float w, float h, float t, PulseTone p, float base, Paint paint, Path path, float[][] specks) {
        paint.setStyle(Paint.Style.STROKE);
        float s = w / 1280f;
        for (int k = 0; k < 5; k++) {
            path.reset();
            for (float x = 0; x <= w; x += 8 * s) {
                float y = h * base + k * 22 * s + (float) Math.sin(x / (210 * s) + t / 2600 + k * 0.9) * (40 + k * 8) * s
                        + (float) Math.sin(x / (90 * s) - t / 1900 + k) * 10 * s;
                if (x == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            paint.setColor(p.wave(Math.round(255 * (0.10f + k * 0.035f))));
            paint.setStrokeWidth((1.4f + k * 0.5f) * s);
            c.drawPath(path, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(p.wave(0x73));
        for (float[] sp : specks) {
            sp[1] -= sp[3];
            if (sp[1] < 0) {
                sp[1] = 1f;
                sp[0] = (float) Math.random();
            }
            c.drawCircle(sp[0] * w, sp[1] * h, sp[2] * s, paint);
        }
    }

    static float[][] specks(int n) {
        Random r = new Random(3);
        float[][] out = new float[n][4];
        for (float[] sp : out) {
            sp[0] = r.nextFloat();
            sp[1] = r.nextFloat();
            sp[2] = r.nextFloat() * 1.8f + 0.4f;
            sp[3] = (r.nextFloat() * 0.25f + 0.05f) / 720f * 2;
        }
        return out;
    }

    /** The sky's gradient and the waves; it redraws itself about thirty times a second while motion is on. */
    private final class Sky extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint();
        private final Path path = new Path();
        private final float[][] specks = specks(60);
        private final long start = android.os.SystemClock.uptimeMillis();

        Sky(Context c) {
            super(c);
            setFocusable(false);
        }

        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            fill.setShader(new RadialGradient(w * 0.3f, 0, w * 0.9f, p.top, p.bottom, Shader.TileMode.CLAMP));
        }

        @Override protected void onDraw(Canvas c) {
            c.drawRect(0, 0, getWidth(), getHeight(), fill);
            waves(c, getWidth(), getHeight(), android.os.SystemClock.uptimeMillis() - start, p, 0.66f, paint, path, specks);
            if (motion && isAttachedToWindow()) postInvalidateDelayed(33);
        }
    }
}
