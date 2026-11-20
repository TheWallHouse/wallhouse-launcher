package com.gathin.tvhome;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SettingsFileTest {

    private static Object v(String key, Object value) {
        return SettingsFile.valid(key, value, false);
    }

    @Test
    public void onlyLauncherSettingsKeysAreAccepted() {
        assertNull(v("dock_apps", "x"));            // a theme key: config.json, not settings.json
        assertNull(v("theme_signature", "x"));      // bookkeeping the launcher keeps for itself
        assertNull(v(Config.SETTINGS_REVISION_KEY, 3));
        assertTrue(SettingsFile.KEYS.containsKey(NothingTone.KEY));
    }

    @Test
    public void numbersKeepToWhatTheTvOffers() {
        assertEquals(5, v("columns", 5));
        assertEquals(7, v("columns", 7.0));
        assertNull(v("columns", 8));
        assertNull(v("columns", 5.5));
        assertNull(v("columns", "5"));
        assertEquals(0, v(Config.ROWS_BELOW_DOCK_KEY, 0));
        assertNull(v(Config.ROWS_BELOW_DOCK_KEY, 4));
        assertEquals(70, v(Config.DOCK_OPACITY_KEY, 70));
        assertNull(v(Config.DOCK_OPACITY_KEY, 60));
    }

    @Test
    public void choicesKeepToTheirValues() {
        assertEquals("24", v(Config.CLOCK_FORMAT_KEY, "24"));
        assertNull(v(Config.CLOCK_FORMAT_KEY, "25"));
        assertEquals(NothingTone.MONO, v(NothingTone.KEY, "mono"));
        assertNull(v(NothingTone.KEY, "sepia"));
        assertEquals("none", v(Config.WALLPAPER_CHOICE_KEY, "none"));
        assertEquals("dusk.jpg", v(Config.WALLPAPER_CHOICE_KEY, "dusk.jpg"));
        assertNull(v(Config.WALLPAPER_CHOICE_KEY, "../config.json"));
        assertEquals(Boolean.FALSE, v("animations", false));
        assertNull(v("animations", "false"));
    }

    @Test
    public void theGreetingNameIsOneShortLine() {
        assertEquals("amado líder", v(Config.GREETING_NAME_KEY, "  amado\nlíder "));
        assertEquals("", v(Config.GREETING_NAME_KEY, ""));
        assertNull(v(Config.GREETING_NAME_KEY, "x".repeat(SettingsFile.NAME_MAX + 1)));
    }

    @Test
    public void openOnStartIsAPackageAndEmptyTurnsItOff() {
        assertEquals("org.jellyfin.androidtv", v(OpenOnStart.KEY, "org.jellyfin.androidtv"));
        assertSame(SettingsFile.REMOVE, v(OpenOnStart.KEY, ""));
        assertNull(v(OpenOnStart.KEY, "rm -rf /"));
    }

    @Test
    public void theAspectIsOneThisBuildDraws() {
        for (String aspect : Aspect.ALL) assertEquals(aspect, v(Aspect.KEY, aspect));
        assertNull(v(Aspect.KEY, "winamp"));
        assertNull(v(Aspect.KEY, ""));
    }

    @Test
    public void theAspectFallsBackFromTheChoiceToTheThemeToNothing() {
        assertEquals(Aspect.NOTHING, Aspect.of(null, null));
        assertEquals(Aspect.NOTHING, Aspect.of("winamp", "winamp"));
        assertEquals(Aspect.NOTHING, Aspect.of(null, Aspect.NOTHING));
    }

    @Test
    public void theOldTerminalLooksAreTerminalNow() {
        assertEquals(Aspect.TERMINAL, Aspect.of("windows", null));
        assertEquals(Aspect.TERMINAL, Aspect.of("console", Aspect.ORBIT));
        assertEquals(Aspect.TERMINAL, Aspect.of(null, "windows"));
        assertEquals(Aspect.TERMINAL, v(Aspect.KEY, "windows"));
        assertEquals(Aspect.TERMINAL, v(Aspect.KEY, "console"));
        assertTrue(Aspect.grid(Aspect.TERMINAL));
        assertFalse(Aspect.grid(Aspect.CRT));
    }

    @Test
    public void thePaletteIsOneOfTheFour() {
        for (String name : TerminalPalette.ALL) {
            assertEquals(name, v(TerminalPalette.KEY, name));
            assertEquals(name, TerminalPalette.of(name).name);
        }
        assertNull(v(TerminalPalette.KEY, "solarized"));
        assertEquals(TerminalPalette.TOKYO_NIGHT, TerminalPalette.of("solarized").name);
        assertEquals(TerminalPalette.TOKYO_NIGHT, TerminalPalette.of(null).name);
        // Catppuccin is gone (pinks and purples): a TV that had it gets Tokyo Night, on the same black.
        assertNull(v(TerminalPalette.KEY, "catppuccin"));
        assertEquals(TerminalPalette.TOKYO_NIGHT, TerminalPalette.of("catppuccin").name);
        for (String name : TerminalPalette.ALL) assertEquals(0xFF0A0B0C, TerminalPalette.of(name).bg);
    }

    @Test
    public void theNewLooksTonesAreTheirOwn() {
        for (String name : CrtTone.ALL) {
            assertEquals(name, v(CrtTone.KEY, name));
            assertEquals(name, CrtTone.of(name).name);
        }
        assertEquals(CrtTone.GREEN, CrtTone.of("pink").name);
        assertNull(v(CrtTone.KEY, "pink"));
        for (String name : PulseTone.ALL) {
            assertEquals(name, v(PulseTone.KEY, name));
            assertEquals(name, PulseTone.of(name).name);
        }
        assertEquals(PulseTone.NIGHT, PulseTone.of(null).name);
        for (String name : TacticalTone.ALL) {
            assertEquals(name, v(TacticalTone.KEY, name));
            assertEquals(name, TacticalTone.of(name).name);
        }
        assertEquals(TacticalTone.NIGHT, TacticalTone.of("day").name);
        assertTrue(TacticalTone.of(TacticalTone.STORM).band);
    }

    @Test
    public void theTvsNameBecomesAHostName() {
        assertEquals("habitacion-2", TerminalSkin.slug("Habitación 2"));
        assertEquals("salon", TerminalSkin.slug("  Salón! "));
        assertEquals("home", TerminalSkin.slug(null));
        assertEquals("home", TerminalSkin.slug("★★★"));
        assertEquals(20, TerminalSkin.slug("a very long name for the living room tv").length() <= 20 ? 20 : 0);
    }

    @Test
    public void nullRemovesAKnownChoiceOnly() {
        assertSame(SettingsFile.REMOVE, SettingsFile.valid("columns", null, true));
        assertNull(SettingsFile.valid("dock_apps", null, true));
    }

    @Test
    public void theCyberpunkToneIsOneOfItsThree() {
        for (String name : CyberpunkTone.ALL) {
            assertEquals(name, v(CyberpunkTone.KEY, name));
            assertEquals(name, CyberpunkTone.of(name).name);
        }
        assertNull(v(CyberpunkTone.KEY, "green"));
        assertEquals(CyberpunkTone.YELLOW, CyberpunkTone.of("green").name);
        assertEquals(CyberpunkTone.YELLOW, CyberpunkTone.of(null).name);
    }

    @Test
    public void theDuneToneIsOneOfItsThree() {
        for (String name : DuneTone.ALL) {
            assertEquals(name, v(DuneTone.KEY, name));
            assertEquals(name, DuneTone.of(name).name);
        }
        assertNull(v(DuneTone.KEY, "dawn"));
        assertEquals(DuneTone.DUSK, DuneTone.of("dawn").name);
        assertEquals(DuneTone.DUSK, DuneTone.of(null).name);
    }

    @Test
    public void theMapToneIsOneOfItsThree() {
        for (String name : MapTone.ALL) {
            assertEquals(name, v(MapTone.KEY, name));
            assertEquals(name, MapTone.of(name).name);
        }
        assertNull(v(MapTone.KEY, "gold"));
        assertEquals(MapTone.PARCHMENT, MapTone.of("gold").name);
        assertEquals(MapTone.PARCHMENT, MapTone.of(null).name);
    }

    @Test
    public void theMapIsTheSameEveryTime() {
        MapDrawing.Rng a = new MapDrawing.Rng(11), b = new MapDrawing.Rng(11);
        for (int i = 0; i < 100; i++) assertEquals(a.next(), b.next(), 0f);
        // mulberry32's first draws for seed 11, as the approved mock-up (JavaScript) makes them.
        MapDrawing.Rng r = new MapDrawing.Rng(11);
        assertEquals(0.511587f, r.next(), 1e-6f);
        assertEquals(0.5299464f, r.next(), 1e-6f);
        assertEquals(0.6081186f, r.next(), 1e-6f);
    }

    @Test
    public void theOrbitToneIsOneOfItsThree() {
        for (String name : OrbitTone.ALL) {
            assertEquals(name, v(OrbitTone.KEY, name));
            assertEquals(name, OrbitTone.of(name).name);
        }
        assertNull(v(OrbitTone.KEY, "moon"));
        assertEquals(OrbitTone.NIGHT, OrbitTone.of("moon").name);
        assertEquals(OrbitTone.NIGHT, OrbitTone.of(null).name);
    }
}
