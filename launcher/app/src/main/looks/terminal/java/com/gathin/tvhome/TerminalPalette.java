package com.gathin.tvhome;

/**
 * The colours of Terminal (Aspect.TERMINAL): always a terminal's black ground, and four well-known palettes for the
 * text and the accents, picked in Launcher settings or from the phone (settings.json "terminal_palette"). No purples or
 * pinks: the accents are blues, cyans, greens and ambers. Kept free of Android so it is unit-tested.
 */
final class TerminalPalette {
    static final String KEY = "terminal_palette";
    static final String TOKYO_NIGHT = "tokyo-night";
    static final String GREEN = "green";
    static final String GRUVBOX = "gruvbox";
    static final String NORD = "nord";
    /** In Launcher settings' order; the first is the default. A palette no longer here (catppuccin) is Tokyo Night. */
    static final String[] ALL = {TOKYO_NIGHT, GREEN, GRUVBOX, NORD};

    final String name;
    /**
     * Ground, the bars' ground, tiles, hairlines, text, dimmed text, the main accent (keys, the logo, the focus), the
     * second (the prompt's middle segment), the prompt's green (arrows, the cursor's line) and the warm one.
     */
    final int bg, panel, tile, border, fg, muted, accent, accent2, green, warm;

    private TerminalPalette(String name, int fg, int muted, int accent, int accent2, int green, int warm) {
        this.name = name;
        this.bg = 0xFF0A0B0C;
        this.panel = 0xFF0A0B0C;
        this.tile = 0xFF0E0F11;
        this.border = 0xFF23262A;
        this.fg = fg;
        this.muted = muted;
        this.accent = accent;
        this.accent2 = accent2;
        this.green = green;
        this.warm = warm;
    }

    static boolean valid(String name) {
        for (String n : ALL) if (n.equals(name)) return true;
        return false;
    }

    /** The palette by name; an unknown or missing one is Tokyo Night. */
    static TerminalPalette of(String name) {
        switch (name == null ? "" : name) {
            case GREEN:
                return new TerminalPalette(GREEN, 0xFFD4F5DC, 0xFF6B8A73, 0xFF50FA7B, 0xFF8BE9FD, 0xFF50FA7B, 0xFFF1FA8C);
            case GRUVBOX:
                return new TerminalPalette(GRUVBOX, 0xFFEBDBB2, 0xFF928374, 0xFFFABD2F, 0xFF83A598, 0xFFB8BB26, 0xFFFE8019);
            case NORD:
                return new TerminalPalette(NORD, 0xFFE5E9F0, 0xFF7B88A1, 0xFF88C0D0, 0xFF8FBCBB, 0xFFA3BE8C, 0xFFEBCB8B);
            default:
                return new TerminalPalette(TOKYO_NIGHT, 0xFFD4D8DE, 0xFF6B727C, 0xFF7AA2F7, 0xFF7DCFFF, 0xFF9ECE6A, 0xFFE0AF68);
        }
    }

    /** [argb] at [alpha] (0..255), for panels laid over a wallpaper. */
    static int withAlpha(int argb, int alpha) {
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
