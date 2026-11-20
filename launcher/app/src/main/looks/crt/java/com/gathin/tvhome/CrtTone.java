package com.gathin.tvhome;

/**
 * The colours of CRT (Aspect.CRT): one phosphor on a dark tube, green, amber or a cold white. Picked in Launcher
 * settings or from the phone (settings.json "crt_tone"). A mood, not anyone's world: no names, logos or pictures of a
 * game. Kept free of Android so it is unit-tested.
 */
final class CrtTone {
    static final String KEY = "crt_tone";
    static final String GREEN = "green";
    static final String AMBER = "amber";
    static final String ICE = "ice";
    /** In Launcher settings' order; the first is the default. */
    static final String[] ALL = {GREEN, AMBER, ICE};

    static final int INK = 0xFF000000;

    final String name;
    /** The phosphor, its glow, the dimmed text, the tube's centre (its edge is black). */
    final int fg, glow, dim, tube;

    private CrtTone(String name, int fg, int glow, int dim, int tube) {
        this.name = name;
        this.fg = fg;
        this.glow = glow;
        this.dim = dim;
        this.tube = tube;
    }

    static boolean valid(String name) {
        for (String n : ALL) if (n.equals(name)) return true;
        return false;
    }

    /** The tone by name; an unknown or missing one is green. */
    static CrtTone of(String name) {
        switch (name == null ? "" : name) {
            case AMBER:
                return new CrtTone(AMBER, 0xFFFFB641, 0x8CFFB641, 0xFF9C6B22, 0xFF160E03);
            case ICE:
                return new CrtTone(ICE, 0xFFBFE8FF, 0x80BFE8FF, 0xFF6F8C9C, 0xFF07111A);
            default:
                return new CrtTone(GREEN, 0xFF4DFF88, 0x8C4DFF88, 0xFF2C9A52, 0xFF06140B);
        }
    }

    /** [argb] at [alpha] (0..255). */
    static int withAlpha(int argb, int alpha) {
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
