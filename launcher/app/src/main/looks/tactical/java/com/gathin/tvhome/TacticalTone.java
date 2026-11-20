package com.gathin.tvhome;

/**
 * The colours of Tactical (Aspect.TACTICAL): a military shooter's menu in two weathers, a dark blue night lit by an
 * orange fire, or a sea-green storm crossed by a red and orange band of light. Picked in Launcher settings or from the
 * phone (settings.json "tactical_tone"). A mood, not anyone's world: no names, logos, soldiers or pictures of a game.
 * Kept free of Android so it is unit-tested.
 */
final class TacticalTone {
    static final String KEY = "tactical_tone";
    static final String NIGHT = "night";
    static final String STORM = "storm";
    /** In Launcher settings' order; the first is the default. */
    static final String[] ALL = {NIGHT, STORM};

    final String name;
    /** The sky at the top and at the bottom, the fire's glow low down, the accent, the light's colour (rgb). */
    final int top, bottom, fire, accent, light;
    /** Storm: a diagonal band of light crosses the sky. */
    final boolean band;

    private TacticalTone(String name, int top, int bottom, int fire, int accent, int light, boolean band) {
        this.name = name;
        this.top = top;
        this.bottom = bottom;
        this.fire = fire;
        this.accent = accent;
        this.light = light;
        this.band = band;
    }

    static boolean valid(String name) {
        for (String n : ALL) if (n.equals(name)) return true;
        return false;
    }

    /** The tone by name; an unknown or missing one is night. */
    static TacticalTone of(String name) {
        if (STORM.equals(name)) return new TacticalTone(STORM, 0xFF1F6F6C, 0xFF04181A, 0x33FF5A2E, 0xFFFF5A2E, 0xFF6E3C, true);
        return new TacticalTone(NIGHT, 0xFF0D1C33, 0xFF05080F, 0x662A1608, 0xFFFF7A1A, 0xFF8028, false);
    }

    /** The light's colour at [alpha] (0..255). */
    int light(int alpha) {
        return (alpha << 24) | (light & 0xFFFFFF);
    }

    static int withAlpha(int argb, int alpha) {
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
