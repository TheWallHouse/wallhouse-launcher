package com.gathin.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Remote-friendly settings owned by the launcher; system settings stay one row away. */
public final class LauncherSettingsActivity extends Activity {
    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // locale
    }

    static final String EXTRA_REORDER = "com.gathin.tvhome.extra.REORDER_FROM_SETTINGS";
    private SharedPreferences choices;
    private final TextView[] columnChoices = new TextView[4];
    private final TextView[] rowChoices = new TextView[4];
    private static final int[] DOCK_OPACITIES = {100, 70, 50, 30};
    private final TextView[] dockChoices = new TextView[DOCK_OPACITIES.length];
    private static final String[] CLOCK_FORMATS = {"system", "12", "24"};
    private final TextView[] clockChoices = new TextView[CLOCK_FORMATS.length];
    private TextView wallpaperChoice;
    // WallHouse Launcher: the look and its tone, Apps style (Nothing), Your name and Language, set from the remote.
    private TextView appsStyleChoice;
    private TextView yourNameChoice;
    private TextView languageChoice;
    private TextView aspectChoice;
    private TextView paletteChoice;
    private TextView animationsChoice;
    private TextView advancedChoice;
    private TextView followThemeChoice;
    private TextView openOnStartChoice;
    private int columns;
    private int rowsBelowDock;
    private int dockOpacity;
    private String clockFormat;
    private boolean animations;
    private boolean advancedEffects;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_launcher_settings);
        choices = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        Config config = Config.load(this);
        View reorderChoice = findViewById(R.id.reorderChoice);
        reorderChoice.setVisibility(config.launcherSettingsButton ? View.VISIBLE : View.GONE);
        reorderChoice.setOnClickListener(v -> {
            setResult(RESULT_OK, new Intent().putExtra(EXTRA_REORDER, true));
            finish();
        });
        columns = config.columns;
        rowsBelowDock = config.rowsBelowDock;
        dockOpacity = config.dockOpacity;
        clockFormat = config.clockFormat;
        animations = config.animations;
        advancedEffects = config.animations && config.advancedEffects;

        int[] ids = {R.id.columns4, R.id.columns5, R.id.columns6, R.id.columns7};
        for (int i = 0; i < ids.length; i++) {
            final int value = i + 4;
            columnChoices[i] = findViewById(ids[i]);
            columnChoices[i].setOnClickListener(v -> {
                if (columns == value) return;
                columns = value;
                choices.edit().putInt("columns", value).apply();
                changed();
                refresh();
            });
        }
        int[] rowIds = {R.id.rows0, R.id.rows1, R.id.rows2, R.id.rows3};
        for (int i = 0; i < rowIds.length; i++) {
            final int value = i;
            rowChoices[i] = findViewById(rowIds[i]);
            rowChoices[i].setOnClickListener(v -> {
                if (rowsBelowDock == value) return;
                rowsBelowDock = value;
                choices.edit().putInt(Config.ROWS_BELOW_DOCK_KEY, value).apply();
                changed();
                refresh();
            });
        }
        int[] dockIds = {R.id.dock100, R.id.dock70, R.id.dock50, R.id.dock30};
        for (int i = 0; i < dockIds.length; i++) {
            final int value = DOCK_OPACITIES[i];
            dockChoices[i] = findViewById(dockIds[i]);
            dockChoices[i].setOnClickListener(v -> {
                if (dockOpacity == value) return;
                dockOpacity = value;
                choices.edit().putInt(Config.DOCK_OPACITY_KEY, value).apply();
                changed();
                refresh();
            });
        }
        int[] clockIds = {R.id.clockSystem, R.id.clock12, R.id.clock24};
        for (int i = 0; i < clockIds.length; i++) {
            final String value = CLOCK_FORMATS[i];
            clockChoices[i] = findViewById(clockIds[i]);
            clockChoices[i].setOnClickListener(v -> {
                if (value.equals(clockFormat)) return;
                clockFormat = value;
                choices.edit().putString(Config.CLOCK_FORMAT_KEY, value).apply();
                changed();
                refresh();
            });
        }
        // Mirror text alignment without globally opting the launcher into RTL. Numeric rows
        // still need explicit ordering in Android's no-supportsRtl compatibility mode.
        if (getResources().getBoolean(R.bool.rtl_menu_bar))
            findViewById(android.R.id.content).setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (getResources().getBoolean(R.bool.rtl_app_grid)) {
            reverseRow(columnChoices);
            reverseRow(rowChoices);
            reverseRow(dockChoices);
            reverseRow(clockChoices);
        }
        wallpaperChoice = findViewById(R.id.wallpaperChoice);
        wallpaperChoice.setOnClickListener(v -> showWallpaperPicker());
        appsStyleChoice = findViewById(R.id.appsStyleChoice);
        appsStyleChoice.setOnClickListener(v -> showAppsStylePicker());
        yourNameChoice = findViewById(R.id.yourNameChoice);
        yourNameChoice.setOnClickListener(v -> showYourNameEditor());
        aspectChoice = findViewById(R.id.aspectChoice);
        aspectChoice.setOnClickListener(v -> showAspectPicker());
        paletteChoice = findViewById(R.id.paletteChoice);
        paletteChoice.setOnClickListener(v -> {
            String look = Aspect.mode(this);
            if (toned(look)) showTonePicker(look);
            else showPalettePicker();
        });
        languageChoice = findViewById(R.id.languageChoice);
        languageChoice.setOnClickListener(v -> showLanguagePicker());
        animationsChoice = findViewById(R.id.animationsChoice);
        animationsChoice.setOnClickListener(v -> {
            animations = !animations;
            if (!animations) advancedEffects = false;
            choices.edit().putBoolean("animations", animations)
                    .putBoolean("advanced_effects", advancedEffects).apply();
            changed();
            refresh();
        });
        advancedChoice = findViewById(R.id.advancedChoice);
        advancedChoice.setOnClickListener(v -> {
            if (advancedEffects) {
                setAdvanced(false);
            } else {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.advanced_effects)
                        .setMessage(R.string.advanced_effects_warning)
                        .setPositiveButton(R.string.enable, (dialog, which) -> setAdvanced(true))
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }
        });
        openOnStartChoice = findViewById(R.id.openOnStartChoice);
        if (config.openOnStartChoice) {
            openOnStartChoice.setVisibility(View.VISIBLE);
            openOnStartChoice.setOnClickListener(v -> showOpenOnStartPicker());
        }
        followThemeChoice = findViewById(R.id.followThemeChoice);
        followThemeChoice.setOnClickListener(v -> {
            if (!hasOnTvChoices()) return;
            choices.edit().remove("columns").remove(Config.ROWS_BELOW_DOCK_KEY).remove("animations")
                    .remove("advanced_effects").remove(Config.WALLPAPER_CHOICE_KEY)
                    .remove(Config.DOCK_OPACITY_KEY).remove(Config.CLOCK_FORMAT_KEY).remove(OpenOnStart.KEY)
                    .remove(NothingTone.KEY).remove(Config.GREETING_NAME_KEY).commit();
            Config current = Config.load(this);
            columns = current.columns;
            rowsBelowDock = current.rowsBelowDock;
            dockOpacity = current.dockOpacity;
            clockFormat = current.clockFormat;
            animations = current.animations;
            advancedEffects = current.animations && current.advancedEffects;
            changed();
            refresh();
        });
        findViewById(R.id.defaultHomeChoice).setOnClickListener(v ->
                open(new Intent(this, HomeSettingsActivity.class)));
        findViewById(R.id.tvSettingsChoice).setOnClickListener(v ->
                open(SystemSettings.intent(this, Settings.ACTION_SETTINGS)));
        findViewById(R.id.removeNothingChoice).setOnClickListener(v -> showRemoveNothing());
        refresh();
        if (config.launcherSettingsButton) reorderChoice.requestFocus();
        else columnChoices[Math.max(0, Math.min(columns - 4, 3))].requestFocus();
    }

    private void reverseRow(TextView[] views) {
        LinearLayout row = (LinearLayout) views[0].getParent();
        row.removeAllViews();
        for (int i = views.length - 1; i >= 0; i--) row.addView(views[i]);
    }

    private void showWallpaperPicker() {
        File dir = Config.dir(this);
        List<File> images = new java.util.ArrayList<>(WallpaperRotation.images(
                dir == null ? null : new File(dir, "wallpapers")));
        // A theme with a single wallpaper.jpg offers that picture too (Config maps the choice back to it).
        File single = dir == null ? null : new File(dir, Config.WALLPAPER_NAME);
        if (single != null && single.isFile()) images.add(0, single);
        String[] labels = new String[images.size() + 1];
        for (int i = 0; i < images.size(); i++) labels[i] = images.get(i).getName();
        labels[images.size()] = getString(R.string.wallpaper_none);
        String current = choices.getString(Config.WALLPAPER_CHOICE_KEY, null);
        int checked = "none".equals(current) ? images.size()
                : indexOf(images, current);
        new AlertDialog.Builder(this)
                .setTitle(R.string.wallpaper_label)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == images.size()) {
                        choices.edit().putString(Config.WALLPAPER_CHOICE_KEY, "none").apply();
                    } else {
                        choices.edit().putString(Config.WALLPAPER_CHOICE_KEY,
                                images.get(which).getName()).apply();
                    }
                    changed();
                    Toast.makeText(this, R.string.wallpaper_applied, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNeutralButton(R.string.wallpaper_theme_default, (dialog, which) -> {
                    choices.edit().remove(Config.WALLPAPER_CHOICE_KEY).apply();
                    changed();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // The Nothing look's apps style ---------------------------------------------------------------------------

    private static final String[] APPS_STYLES = {NothingTone.MONO_RED, NothingTone.MONO, NothingTone.OFF};

    private String appsStyleLabel(String mode) {
        if (NothingTone.MONO.equals(mode)) return getString(R.string.nothing_apps_style_mono);
        if (NothingTone.OFF.equals(mode)) return getString(R.string.nothing_apps_style_colour);
        return getString(R.string.nothing_apps_style_mono_red);
    }

    private void showAppsStylePicker() {
        String[] labels = new String[APPS_STYLES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = appsStyleLabel(APPS_STYLES[i]);
        String current = NothingTone.mode(this);
        int checked = 0;
        for (int i = 0; i < APPS_STYLES.length; i++) if (APPS_STYLES[i].equals(current)) checked = i;
        new AlertDialog.Builder(this)
                .setTitle(R.string.nothing_apps_style)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    choices.edit().putString(NothingTone.KEY, APPS_STYLES[which]).apply();
                    changed();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String aspectLabel(String aspect) {
        switch (aspect) {
            case Aspect.TERMINAL: return getString(R.string.aspect_terminal);
            case Aspect.CRT: return getString(R.string.aspect_crt);
            case Aspect.PULSE: return getString(R.string.aspect_pulse);
            case Aspect.TACTICAL: return getString(R.string.aspect_tactical);
            case Aspect.CYBERPUNK: return getString(R.string.aspect_cyberpunk);
            case Aspect.DUNE: return getString(R.string.aspect_dune);
            case Aspect.MAP: return getString(R.string.aspect_map);
            case Aspect.ORBIT: return getString(R.string.aspect_orbit);
            default: return getString(R.string.aspect_nothing);
        }
    }

    /** WallHouse Launcher's looks; a pick is a choice like the others, kept through a theme push. */
    private void showAspectPicker() {
        String current = Aspect.mode(this);
        String[] labels = new String[Aspect.ALL.length];
        int checked = 0;
        for (int i = 0; i < Aspect.ALL.length; i++) {
            labels[i] = aspectLabel(Aspect.ALL[i]);
            if (Aspect.ALL[i].equals(current)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.aspect)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    choices.edit().putString(Aspect.KEY, Aspect.ALL[which]).apply();
                    changed();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String toneLabel(String aspect, String tone) {
        if (Aspect.CRT.equals(aspect)) {
            return getString(CrtTone.AMBER.equals(tone) ? R.string.crt_amber : CrtTone.ICE.equals(tone) ? R.string.crt_ice : R.string.crt_green);
        }
        if (Aspect.PULSE.equals(aspect)) {
            return getString(PulseTone.PEARL.equals(tone) ? R.string.pulse_pearl : PulseTone.AURORA.equals(tone) ? R.string.pulse_aurora : R.string.pulse_night);
        }
        if (Aspect.TACTICAL.equals(aspect)) {
            return getString(TacticalTone.STORM.equals(tone) ? R.string.tactical_storm : R.string.tactical_night);
        }
        switch (tone) {
            case CyberpunkTone.PINK: return getString(R.string.cyberpunk_pink);
            case CyberpunkTone.CYAN: return getString(R.string.cyberpunk_cyan);
            case DuneTone.DUSK: return getString(R.string.dune_dusk);
            case DuneTone.NOON: return getString(R.string.dune_noon);
            case DuneTone.NIGHT: return getString(R.string.dune_night);
            case MapTone.PARCHMENT: return getString(R.string.map_parchment);
            case MapTone.EMBERS: return getString(R.string.map_embers);
            case OrbitTone.SUNRISE: return getString(R.string.orbit_sunrise);
            case OrbitTone.MARS: return getString(R.string.orbit_mars);
            default: return getString(R.string.cyberpunk_yellow);
        }
    }

    /** The looks with a tone of their own (in the palette's row). */
    private static boolean toned(String aspect) {
        return Aspect.CYBERPUNK.equals(aspect) || Aspect.DUNE.equals(aspect) || Aspect.MAP.equals(aspect)
                || Aspect.ORBIT.equals(aspect) || Aspect.CRT.equals(aspect) || Aspect.PULSE.equals(aspect)
                || Aspect.TACTICAL.equals(aspect);
    }

    private String toneKey(String aspect) {
        if (Aspect.ORBIT.equals(aspect)) return OrbitTone.KEY;
        if (Aspect.CRT.equals(aspect)) return CrtTone.KEY;
        if (Aspect.PULSE.equals(aspect)) return PulseTone.KEY;
        if (Aspect.TACTICAL.equals(aspect)) return TacticalTone.KEY;
        return Aspect.DUNE.equals(aspect) ? DuneTone.KEY : Aspect.MAP.equals(aspect) ? MapTone.KEY : CyberpunkTone.KEY;
    }

    private String[] tones(String aspect) {
        if (Aspect.ORBIT.equals(aspect)) return OrbitTone.ALL;
        if (Aspect.CRT.equals(aspect)) return CrtTone.ALL;
        if (Aspect.PULSE.equals(aspect)) return PulseTone.ALL;
        if (Aspect.TACTICAL.equals(aspect)) return TacticalTone.ALL;
        return Aspect.DUNE.equals(aspect) ? DuneTone.ALL : Aspect.MAP.equals(aspect) ? MapTone.ALL : CyberpunkTone.ALL;
    }

    private String currentTone(String aspect) {
        String chosen = choices.getString(toneKey(aspect), null);
        if (Aspect.DUNE.equals(aspect)) return DuneTone.of(chosen).name;
        if (Aspect.MAP.equals(aspect)) return MapTone.of(chosen).name;
        if (Aspect.ORBIT.equals(aspect)) return OrbitTone.of(chosen).name;
        if (Aspect.CRT.equals(aspect)) return CrtTone.of(chosen).name;
        if (Aspect.PULSE.equals(aspect)) return PulseTone.of(chosen).name;
        if (Aspect.TACTICAL.equals(aspect)) return TacticalTone.of(chosen).name;
        return CyberpunkTone.of(chosen).name;
    }

    /** Cyberpunk's and Dune's colours, in the row the terminal looks use for their palette. */
    private void showTonePicker(String aspect) {
        String[] all = tones(aspect);
        String[] labels = new String[all.length];
        for (int i = 0; i < labels.length; i++) labels[i] = toneLabel(aspect, all[i]);
        new AlertDialog.Builder(this)
                .setTitle(R.string.cyberpunk_tone)
                .setSingleChoiceItems(labels, Math.max(0, java.util.Arrays.asList(all).indexOf(currentTone(aspect))), (dialog, which) -> {
                    dialog.dismiss();
                    choices.edit().putString(toneKey(aspect), all[which]).apply();
                    changed();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showPalettePicker() {
        String current = TerminalPalette.of(choices.getString(TerminalPalette.KEY, null)).name;
        int checked = java.util.Arrays.asList(TerminalPalette.ALL).indexOf(current);
        new AlertDialog.Builder(this)
                .setTitle(R.string.terminal_palette)
                .setSingleChoiceItems(TerminalPalette.ALL, Math.max(0, checked), (dialog, which) -> {
                    dialog.dismiss();
                    choices.edit().putString(TerminalPalette.KEY, TerminalPalette.ALL[which]).apply();
                    changed();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** The languages Launcher settings offers, as tags; "" follows the TV (or the theme's locale). */
    private static final String[] LANGUAGES = {"", "es-ES", "en-US", "gl"};

    /** Each language in its own words, as language pickers name them; the TV's own in the current language. */
    private String languageLabel(String tag) {
        switch (tag) {
            case "es-ES": return "Castellano (España)";
            case "en-US": return "English (US)";
            case "gl": return "Galego";
            default: return getString(R.string.launcher_language_tv);
        }
    }

    /** The flag beside each language, or the TV for its own language. */
    static int languageMark(String tag) {
        switch (tag) {
            case "es-ES": return R.drawable.flag_es;
            case "en-US": return R.drawable.flag_us;
            case "gl": return R.drawable.flag_gl;
            default: return R.drawable.ic_lang_tv;
        }
    }

    /** The picker's rows: the dialog's own single-choice row, with the language's flag before its name. */
    private final class LanguageAdapter extends android.widget.ArrayAdapter<String> {
        LanguageAdapter(String[] labels) {
            super(LauncherSettingsActivity.this, android.R.layout.select_dialog_singlechoice, labels);
        }

        @Override
        public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
            TextView row = (TextView) super.getView(position, convertView, parent);
            android.graphics.drawable.Drawable mark = getDrawable(languageMark(LANGUAGES[position]));
            int h = Math.round(20 * getResources().getDisplayMetrics().density);
            if (mark != null) mark.setBounds(0, 0, h * 3 / 2, h);
            row.setCompoundDrawablesRelative(mark, null, null, null);
            row.setCompoundDrawablePadding(Math.round(14 * getResources().getDisplayMetrics().density));
            return row;
        }
    }

    private void showLanguagePicker() {
        String current = choices.getString(Config.LOCALE_KEY, "");
        String[] labels = new String[LANGUAGES.length];
        int checked = 0;
        for (int i = 0; i < LANGUAGES.length; i++) {
            labels[i] = languageLabel(LANGUAGES[i]);
            if (LANGUAGES[i].equals(current)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.launcher_language)
                .setSingleChoiceItems(new LanguageAdapter(labels), checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (LANGUAGES[which].isEmpty()) choices.edit().remove(Config.LOCALE_KEY).apply();
                    else choices.edit().putString(Config.LOCALE_KEY, LANGUAGES[which]).apply();
                    changed();
                    // This screen too: its context took the language when it opened.
                    recreate();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showYourNameEditor() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setSingleLine(true);
        input.setText(Config.load(this).greetingName);
        input.setSelection(input.getText().length());
        input.setHint(R.string.your_name_hint);
        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        android.widget.FrameLayout box = new android.widget.FrameLayout(this);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);
        new AlertDialog.Builder(this)
                .setTitle(R.string.your_name)
                .setMessage(R.string.your_name_help)
                .setView(box)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    choices.edit().putString(Config.GREETING_NAME_KEY, input.getText().toString().trim()).apply();
                    changed();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** The two steps that put the TV back as it was: its own home again, then this launcher uninstalled. */
    private void showRemoveNothing() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.remove_launcher)
                .setMessage(R.string.remove_launcher_steps)
                .setPositiveButton(R.string.home_settings, (dialog, which) ->
                        open(new Intent(this, HomeSettingsActivity.class)))
                .setNeutralButton(R.string.remove_launcher_uninstall, (dialog, which) ->
                        open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.fromParts("package", getPackageName(), null))))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Off, then every app with a TV entry point by name. Saved at once; it is read on the next boot. */
    private void showOpenOnStartPicker() {
        PackageManager pm = getPackageManager();
        List<String[]> apps = new ArrayList<>();
        Intent tv = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(tv, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            boolean seen = false;
            for (String[] a : apps) seen |= a[1].equals(pkg);
            if (!seen) apps.add(new String[]{r.loadLabel(pm).toString(), pkg});
        }
        Collections.sort(apps, (a, b) -> a[0].compareToIgnoreCase(b[0]));
        String[] labels = new String[apps.size() + 1];
        labels[0] = getString(R.string.off);
        String current = choices.getString(OpenOnStart.KEY, "");
        int checked = 0;
        for (int i = 0; i < apps.size(); i++) {
            labels[i + 1] = apps.get(i)[0];
            if (apps.get(i)[1].equals(current)) checked = i + 1;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.open_on_start_label)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == 0) choices.edit().remove(OpenOnStart.KEY).apply();
                    else {
                        OpenOnStart.skipThisBoot(this);
                        choices.edit().putString(OpenOnStart.KEY, apps.get(which - 1)[1]).apply();
                    }
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** The picked app's name, its package when it is gone, or Off. */
    private String openOnStartLabel() {
        String pkg = choices.getString(OpenOnStart.KEY, "");
        if (pkg.isEmpty()) return getString(R.string.off);
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    private static int indexOf(List<File> images, String name) {
        if (name == null) return -1;
        for (int i = 0; i < images.size(); i++) {
            if (images.get(i).getName().equals(name)) return i;
        }
        return -1;
    }

    /**
     * A choice was saved. Home rebuilds when it next resumes because the change count moved, whether these
     * settings are left with Back or with the remote's Home button (which cancels the activity result).
     */
    private void changed() {
        setResult(RESULT_OK);
        choices.edit().putLong(Config.SETTINGS_REVISION_KEY,
                choices.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1).apply();
    }

    private void setAdvanced(boolean enabled) {
        advancedEffects = enabled;
        choices.edit().putBoolean("advanced_effects", enabled).apply();
        changed();
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < columnChoices.length; i++) {
            columnChoices[i].setSelected(columns == i + 4);
        }
        for (int i = 0; i < rowChoices.length; i++) {
            rowChoices[i].setSelected(rowsBelowDock == i);
        }
        for (int i = 0; i < dockChoices.length; i++) {
            dockChoices[i].setSelected(dockOpacity == DOCK_OPACITIES[i]);
        }
        for (int i = 0; i < clockChoices.length; i++) {
            clockChoices[i].setSelected(CLOCK_FORMATS[i].equals(clockFormat));
        }
        animationsChoice.setText(getString(R.string.animations_state,
                getString(animations ? R.string.on : R.string.off)));
        advancedChoice.setText(getString(R.string.advanced_effects_state,
                getString(advancedEffects ? R.string.on : R.string.off)));
        advancedChoice.setEnabled(animations);
        advancedChoice.setAlpha(animations ? 1f : 0.5f);
        String wallpaperCurrent = choices.getString(Config.WALLPAPER_CHOICE_KEY, null);
        wallpaperChoice.setText(getString(R.string.wallpaper_state,
                "none".equals(wallpaperCurrent) ? getString(R.string.wallpaper_none)
                        : wallpaperCurrent != null ? wallpaperCurrent
                        : getString(R.string.wallpaper_theme_default)));
        openOnStartChoice.setText(getString(R.string.open_on_start_state, openOnStartLabel()));
        appsStyleChoice.setText(getString(R.string.nothing_apps_style_state, appsStyleLabel(NothingTone.mode(this))));
        appsStyleChoice.setVisibility(Aspect.NOTHING.equals(Aspect.mode(this)) ? View.VISIBLE : View.GONE);
        // Each look shows only its own choices: the grid's (columns, rows under the dock, the dock bar's opacity)
        // for the looks drawn over Home's tiles, the wallpaper for Nothing, whose wallpaper it is.
        String look = Aspect.mode(this);
        boolean grid = Aspect.grid(look);
        for (int first : new int[]{R.id.columns4, R.id.rows0, R.id.dock100}) showChoiceRow(first, grid);
        wallpaperChoice.setVisibility(Aspect.NOTHING.equals(look) ? View.VISIBLE : View.GONE);
        String name = Config.load(this).greetingName;
        yourNameChoice.setText(getString(R.string.your_name_state,
                name.isEmpty() ? getString(R.string.your_name_none) : name));
        String aspect = Aspect.mode(this);
        aspectChoice.setText(getString(R.string.aspect_state, aspectLabel(aspect)));
        boolean toned = toned(aspect);
        paletteChoice.setVisibility(Aspect.terminal(aspect) || toned ? View.VISIBLE : View.GONE);
        paletteChoice.setText(toned
                ? getString(R.string.cyberpunk_tone_state, toneLabel(aspect, currentTone(aspect)))
                : getString(R.string.terminal_palette_state, TerminalPalette.of(choices.getString(TerminalPalette.KEY, null)).name));
        languageChoice.setText(getString(R.string.launcher_language_state, languageLabel(choices.getString(Config.LOCALE_KEY, ""))));
        followThemeChoice.setSelected(!hasOnTvChoices());
    }

    /** Shows or hides a row of choices (the row holding [firstChoice]) together with its title just above it. */
    private void showChoiceRow(int firstChoice, boolean show) {
        View row = (View) findViewById(firstChoice).getParent();
        ViewGroup list = (ViewGroup) row.getParent();
        int at = list.indexOfChild(row);
        row.setVisibility(show ? View.VISIBLE : View.GONE);
        if (at > 0) list.getChildAt(at - 1).setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private boolean hasOnTvChoices() {
        return choices.contains("columns") || choices.contains(Config.ROWS_BELOW_DOCK_KEY)
                || choices.contains("animations") || choices.contains("advanced_effects")
                || choices.contains(Config.WALLPAPER_CHOICE_KEY) || choices.contains(Config.DOCK_OPACITY_KEY)
                || choices.contains(Config.CLOCK_FORMAT_KEY) || choices.contains(OpenOnStart.KEY)
                || choices.contains(NothingTone.KEY) || choices.contains(Config.GREETING_NAME_KEY);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.not_available, Toast.LENGTH_LONG).show();
        }
    }
}
