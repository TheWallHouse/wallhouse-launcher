package com.gathin.tvhome;

/**
 * The colours of Pulse (Aspect.PULSE): a game console's menu over waves of light, in a night blue, a pearl grey or a
 * sea-green aurora. Picked in Launcher settings or from the phone (settings.json "pulse_tone"). A mood, not anyone's
 * world: no names, logos, symbols or sounds of a console. Kept free of Android so it is unit-tested.
 */
final class PulseTone {
    static final String KEY = "pulse_tone";
    static final String NIGHT = "night";
    static final String PEARL = "pearl";
    static final String AURORA = "aurora";
    /** In Launcher settings' order; the first is the default. */
    static final String[] ALL = {NIGHT, PEARL, AURORA};

    final String name;
    /** The light at the top of the sky, the dark at the bottom, and the waves' colour (rgb, no alpha). */
    final int top, bottom, wave;

    private PulseTone(String name, int top, int bottom, int wave) {
        this.name = name;
        this.top = top;
        this.bottom = bottom;
        this.wave = wave;
    }

    static boolean valid(String name) {
        for (String n : ALL) if (n.equals(name)) return true;
        return false;
    }

    /** The tone by name; an unknown or missing one is night. */
    static PulseTone of(String name) {
        switch (name == null ? "" : name) {
            case PEARL:
                return new PulseTone(PEARL, 0xFF3A3F47, 0xFF0D0F12, 0xE6E8F0);
            case AURORA:
                return new PulseTone(AURORA, 0xFF0B4A4A, 0xFF02100F, 0x78F0DC);
            default:
                return new PulseTone(NIGHT, 0xFF0A2A6B, 0xFF020817, 0x78AAFF);
        }
    }

    /** The waves' colour at [alpha] (0..255). */
    int wave(int alpha) {
        return (alpha << 24) | (wave & 0xFFFFFF);
    }
}
