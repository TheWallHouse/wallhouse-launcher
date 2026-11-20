package com.gathin.tvhome;

import android.content.Context;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The common part of the looks that cover Home with a list of their own (CrtHome, PulseHome, TacticalHome): the
 * rows are Home's apps in Home's order (the dock's in the first tab, all of them in the second, the inputs and the
 * settings in the third), kept in step with the hidden tile grid, which still owns the order, the dock, hidden apps
 * and the reloads. OK opens a row, a long press on Settings opens the launcher's, left and right change the tab.
 * A look without tabs ([tabbed] false) lists everything in one row: the apps, then the inputs and the settings.
 * The look itself only draws: its scenery, its rows and what changes when one is focused.
 */
abstract class ListLook {
    static final int TAB_HOME = 0, TAB_ALL = 1, TAB_SYSTEM = 2;
    private static final long MINUTE_MS = 60_000L;

    protected final Context ctx;
    protected final AppAdapter adapter;
    protected final LookActions actions;
    protected final float density;
    protected final boolean motion;
    protected final FrameLayout view;
    protected final Locale locale;
    protected final String host;
    /** The rows' container and what scrolls it; set by build(). */
    protected LinearLayout list;
    protected ViewGroup scroller;
    protected int tab = TAB_HOME;
    protected String networkText = "";
    protected boolean cursorOn = true;

    /** One entry: an app (its position in the grid) or a system action. */
    static final class Row {
        final String label;
        final Runnable run;
        /** The app's position in Home's grid, or -1 for the inputs and the settings. */
        final int position;
        /** A long press's action, or null (Settings: the launcher's). */
        Runnable longRun;

        Row(String label, Runnable run, int position) {
            this.label = label;
            this.run = run;
            this.position = position;
        }
    }

    ListLook(Context ctx, AppAdapter adapter, LookActions actions, boolean motion) {
        this.ctx = ctx;
        this.adapter = adapter;
        this.actions = actions;
        this.motion = motion;
        density = ctx.getResources().getDisplayMetrics().density;
        locale = ctx.getResources().getConfiguration().getLocales().get(0);
        host = TerminalSkin.deviceName(ctx);
        view = new FrameLayout(ctx);
    }

    /** Lays the look over Home's [root], as the last child; [wifi] is the network pill whose text the look repeats. */
    protected final void attachTo(FrameLayout root, TextView wifi) {
        view.setClickable(true);   // touches never fall through to the hidden tiles
        build();
        root.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        Overlay.isolate(root, view);
        if (wifi != null) {
            networkText = String.valueOf(wifi.getText());
            wifi.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int d) {}
                @Override public void afterTextChanged(Editable s) {
                    networkText = s.toString();
                    onMinute();
                }
            });
        }
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override public void onChanged() { fill(false); }
            @Override public void onItemRangeInserted(int start, int count) { fill(false); }
            @Override public void onItemRangeRemoved(int start, int count) { fill(false); }
            @Override public void onItemRangeMoved(int from, int to, int count) { fill(false); }
        });
        fill(false);
        tick();
    }

    /** Builds the scenery and sets [list] and [scroller]. */
    protected abstract void build();

    /** A view for [r], the [index]th of [count] rows; call {@link #prepare} on it. */
    protected abstract View row(Row r, int index, int count);

    /** The tab changed (or the rows were rebuilt): show which one is current. */
    protected void onTab() {}

    /** A minute went by, or the network changed: refresh the time on, the network, the counts. */
    protected void onMinute() {}

    /** The cursor's half-second (with motion on). */
    protected void onBlink() {}

    /** How often onBlink runs. */
    protected long blinkMs() {
        return 550L;
    }

    protected boolean tabbed() {
        return true;
    }

    /** Puts focus on the first row (Home came back, or the list was rebuilt). */
    void focus() {
        if (list != null && list.getChildCount() > 0) list.getChildAt(0).requestFocus();
    }

    boolean hasFocus() {
        return view.hasFocus();
    }

    protected int dp(float v) {
        return Math.round(v * density);
    }

    protected String upper(String s) {
        return s == null ? "" : s.toUpperCase(locale);
    }

    /** How many apps Home shows (the empty dock places left out). */
    protected int appCount() {
        int n = 0;
        for (int i = 0; i < adapter.appCount(); i++) if (!adapter.isEmptyAt(i)) n++;
        return n;
    }

    protected String uptime() {
        long minutes = SystemClock.elapsedRealtime() / MINUTE_MS;
        return ctx.getString(R.string.look_uptime_value, (int) (minutes / 60), (int) (minutes % 60));
    }

    protected String tabName(int t) {
        return ctx.getString(t == TAB_HOME ? R.string.look_home : t == TAB_ALL ? R.string.look_all : R.string.look_system);
    }

    protected List<Row> rows() {
        List<Row> out = new ArrayList<>();
        int n = adapter.appCount();
        if (!tabbed() || tab != TAB_SYSTEM) {
            int end = tabbed() && tab == TAB_HOME ? Math.min(n, Math.max(adapter.dockFilled(), 0)) : n;
            if (tabbed() && tab == TAB_HOME && end == 0) end = n;   // no dock: Home is every app
            for (int i = 0; i < end; i++) {
                if (adapter.isEmptyAt(i)) continue;
                final int pos = i;
                out.add(new Row(adapter.labelAt(i), () -> adapter.launchAt(pos), i));
            }
        }
        if (!tabbed() || tab == TAB_SYSTEM) {
            out.add(new Row(ctx.getString(R.string.look_inputs), actions::inputs, -1));
            Row settings = new Row(ctx.getString(R.string.look_settings), () -> Overlay.openTvSettings(ctx), -1);
            settings.longRun = actions::launcherSettings;
            out.add(settings);
        }
        return out;
    }

    /** Rebuilds the rows for the current tab; [focusFirst] puts focus on the first (a tab change). */
    protected final void fill(boolean focusFirst) {
        boolean had = list.hasFocus();
        int focusedIndex = -1;
        if (had) for (int i = 0; i < list.getChildCount(); i++) if (list.getChildAt(i).hasFocus()) focusedIndex = i;
        list.removeAllViews();
        List<Row> rows = rows();
        for (int i = 0; i < rows.size(); i++) list.addView(row(rows.get(i), i, rows.size()));
        onTab();
        onMinute();
        if (list.getChildCount() == 0) return;
        if (focusFirst || !view.hasFocus() || (had && focusedIndex < 0)) {
            list.getChildAt(0).requestFocus();
            if (scroller instanceof ScrollView || scroller instanceof HorizontalScrollView) scroller.scrollTo(0, 0);
        } else if (had) {
            list.getChildAt(Math.min(focusedIndex, list.getChildCount() - 1)).requestFocus();
        }
    }

    /** Makes [v] a row: focusable, OK opens it, a long press does the long action, left and right change tab. */
    protected final void prepare(View v, Row r) {
        v.setFocusable(true);
        v.setClickable(true);
        v.setOnClickListener(x -> r.run.run());
        if (r.longRun != null) v.setOnLongClickListener(x -> { r.longRun.run(); return true; });
        if (!tabbed()) return;
        v.setOnKeyListener((x, keyCode, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                tab = (tab + (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 2)) % 3;
                fill(true);
                return true;
            }
            return false;
        });
    }

    private void tick() {
        Runnable minute = new Runnable() {
            @Override public void run() {
                if (!view.isAttachedToWindow()) return;
                onMinute();
                view.postDelayed(this, MINUTE_MS - System.currentTimeMillis() % MINUTE_MS + 50);
            }
        };
        view.postDelayed(minute, MINUTE_MS - System.currentTimeMillis() % MINUTE_MS + 50);
        if (!motion) return;
        Runnable blink = new Runnable() {
            @Override public void run() {
                if (!view.isAttachedToWindow()) return;
                cursorOn = !cursorOn;
                onBlink();
                view.postDelayed(this, blinkMs());
            }
        };
        view.postDelayed(blink, blinkMs());
    }
}
