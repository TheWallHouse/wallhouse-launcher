package com.gathin.tvhome;

import android.content.Context;

/**
 * WallHouse Launcher's looks: how Home is drawn over the same apps, dock and settings. "nothing" is the Nothing
 * edition's own; "terminal" a tuned Linux terminal over Home's tiles (TerminalSkin); "cyberpunk" a night-city game
 * menu (CyberpunkHome); "dune" a row of monoliths on the dunes (DuneHome); "legend" an old hand-drawn map whose
 * places are the apps (MapHome); "orbit" Nothing's tiles over the Earth seen from orbit (OrbitSkin); "crt" a green
 * phosphor terminal of the eighties (CrtHome); "pulse" a game console's menu over waves of light (PulseHome);
 * "tactical" a military shooter's menu with decoding letters (TacticalHome).
 * Chosen in Launcher settings or from the phone (settings.json "aspect"), or by a theme (config.json "aspect").
 * Unlike the other choices it survives a theme push, as the language does: a theme is colours, not the layout.
 */
final class Aspect {
    static final String KEY = "aspect";
    static final String NOTHING = "nothing";
    static final String TERMINAL = "terminal";
    /** The two terminal looks before they were one; a TV that still has either gets Terminal. */
    static final String OLD_WINDOWS = "windows", OLD_CONSOLE = "console";
    static final String CYBERPUNK = "cyberpunk";
    static final String DUNE = "dune";
    static final String MAP = "legend";   // the key stays "legend": TVs keep their choice
    static final String ORBIT = "orbit";
    static final String CRT = "crt";
    static final String PULSE = "pulse";
    static final String TACTICAL = "tactical";

    /**
     * The looks this build can draw, in Launcher settings' order; settings.json lists them ("aspects") so the phone
     * offers only these. One not here yet is refused like any unknown value.
     */
    static final String[] ALL = {NOTHING, TERMINAL, CYBERPUNK, DUNE, MAP, ORBIT, CRT, PULSE, TACTICAL};

    private Aspect() {
    }

    static boolean valid(String aspect) {
        for (String a : ALL) if (a.equals(aspect)) return true;
        return false;
    }

    /** [aspect] as this build names it: the old terminal looks are Terminal now. */
    static String current(String aspect) {
        return OLD_WINDOWS.equals(aspect) || OLD_CONSOLE.equals(aspect) ? TERMINAL : aspect;
    }

    /** The look Home uses: the TV's (or phone's) choice, then the theme's, then Nothing. */
    static String of(String chosen, String themed) {
        chosen = current(chosen);
        themed = current(themed);
        if (valid(chosen)) return chosen;
        return valid(themed) ? themed : NOTHING;
    }

    /** The look Home uses now, as {@link #of} decides it from this TV's choice and its theme. */
    static String mode(Context ctx) {
        String themed = null;
        java.io.File external = Config.dir(ctx) != null ? new java.io.File(Config.dir(ctx), Config.FILE_NAME) : null;
        java.io.File copy = new java.io.File(ctx.getFilesDir(), Config.FILE_NAME);
        for (java.io.File file : new java.io.File[] {external, copy}) {
            if (file == null || !file.isFile()) continue;
            try {
                themed = new org.json.JSONObject(new String(java.nio.file.Files.readAllBytes(file.toPath()),
                        java.nio.charset.StandardCharsets.UTF_8)).optString(KEY, null);
                break;
            } catch (Exception ignored) {
                // An unreadable theme leaves the choice, or Nothing.
            }
        }
        return of(chosen(ctx), themed);
    }

    static String chosen(Context ctx) {
        return ctx.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE).getString(KEY, null);
    }

    /** The looks drawn over Home's own grid of tiles (Nothing, Terminal, Orbit); the others are a view of their own. */
    static boolean grid(String aspect) {
        return NOTHING.equals(aspect) || TERMINAL.equals(aspect) || ORBIT.equals(aspect);
    }

    static boolean terminal(String aspect) {
        return TERMINAL.equals(aspect);
    }
}
