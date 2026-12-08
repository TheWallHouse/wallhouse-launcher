# WallHouse Launcher's looks

The launcher has nine looks. Each is its own: none carries another's font, colours or touches. Pick one in
**Launcher settings → Look** (a long press on Settings), or from the phone with
[WallHouse TV](https://github.com/TheWallHouse/wallhouse-tv) (**Customize**), which writes `aspect` in the launcher's
settings.json. Most have three tones. Everything is drawn on the TV: no pictures fetched, no blur, no video.

In every look, **Settings** works the same: a press opens the TV's settings, a long press the launcher's.
Launcher settings shows only the choices the current look uses.

| Look | Key | Home | Tones | Font |
|---|---|---|---|---|
| [Nothing](#nothing) | `nothing` | The grid of app banners | Apps style: colour, greyscale, greyscale with reds | Doto |
| [Terminal](#terminal) | `terminal` | A tuned terminal over a dock of apps | tokyo-night, green, gruvbox, nord | JetBrains Mono |
| [Cyberpunk](#cyberpunk) | `cyberpunk` | A game menu of slanted bars | yellow, pink, cyan | Chakra Petch |
| [Dune](#dune) | `dune` | A row of monoliths on the dunes | dusk, noon, night | Michroma |
| [Map](#map) | `legend` | A hand-drawn map, apps as castles | parchment, night, embers | Cinzel |
| [Orbit](#orbit) | `orbit` | The grid over the Earth seen from orbit | night, sunrise, Mars | Barlow |
| [CRT](#crt) | `crt` | An old phosphor terminal's menu | green, amber, ice | VT323 |
| [Pulse](#pulse) | `pulse` | A console's row of rounded tiles | night, pearl, aurora | Outfit |
| [Tactical](#tactical) | `tactical` | A shooter's menu, striped capitals and light rays | night, storm | Big Shoulders, Saira Condensed |

The looks are moods, not anyone's world: no names, logos or pictures from a film, a game or a book.

## Nothing

![Nothing](docs/looks/nothing.jpg)

Pure black, a dot-matrix font, one red, white lines.

- **Font:** [Doto](https://github.com/oliverlalan/Doto) for the clock, greeting, date, top buttons and the focused
  app's name; a Latin subset with round dots, the colon's crosses moved up one dot to line up with the digits.
- **Red** `#D71921`: the clock, the custom message after the greeting, a dot beside the focused app's name, and the network
  icon while online (grey without a connection).
- **Apps style** (`nothing_tiles`): banners in greyscale with their reds kept (YouTube and Netflix stay red), plain
  greyscale, or colour.
- **Wallpaper:** a soft light behind the clock and a sphere of fading dots in the opposite corner, built in, so the
  APK alone is enough.
- **Screensaver:** the clock in red dots and, under the date, the day as 24 dots: hours gone by in white, the hours
  to come in grey, the current hour pulsing red.

![The Nothing screensaver](docs/looks/nothing-screensaver.jpg)

## Terminal

![Terminal](docs/looks/terminal.jpg)

A modern Linux terminal, tuned, on black. A tab bar along the top (home, all, system) and a status line along the
bottom with memory and storage bars and the date. The header is a prompt in coloured segments running `fastfetch`: the
WallHouse logo in ASCII beside the TV's facts (its name, Android, the screen, the network, the time on, the palette)
and the time large; under it `> open █app` names the focused app. The apps sit in a dock of dark glass tiles at the
bottom, the rest of them below it. Four well-known terminal palettes, always on a terminal's black.

**Remote:** the dock as in the grid looks; ▼ goes on to every app.

It takes the place of Terminal · Windows and Terminal · Console: a TV that had either (`windows`, `console`) moves
to it, and the catppuccin palette to tokyo-night.

**Screensaver:** a black hole drawn in characters, centred and large: its disc of light turns, bright patches go round
the ring bent about its shadow and two hot clumps ride the disc, among faint turning stars. The prompt
`blackhole --ascii`, the time and the date sit in a clear corner at the top left.

![The Terminal screensaver](docs/looks/terminal-screensaver.jpg)

## Cyberpunk

![Cyberpunk](docs/looks/cyberpunk.jpg)

A game menu. A status panel on the left with a glitching clock, the date and the TV's details; the apps as slanted,
numbered bars, the focused one filled in neon with a hard shadow; tabs at the top (Home, All, System); a slanted band,
the launcher's name in outline and scanlines behind; a neon help bar along the bottom.

**Remote:** ▲▼ choose, ◀▶ tabs, OK opens.

**Screensaver:** the clock huge with its glitch, jerking to new offsets now and then, and the day as 24 neon
segments: the hours gone lit, this one blinking.

![The Cyberpunk screensaver](docs/looks/cyberpunk-screensaver.jpg)

## Dune

![Dune](docs/looks/dune.jpg)

A row of monoliths on a sea of dunes under a low sun (or a white sun at noon, or two moons at night). The focused
app's name stands huge and widely spaced across the sky; the cards grow smaller and fainter towards the edges.

**Remote:** ◀▶ walk the row, OK opens. ▼ goes down to the menu bar, with icons: **Home** and **All** choose which apps
the row shows, **Inputs** shows the TV's inputs as monoliths too, **Settings** as everywhere. ▲ goes back up.

**Screensaver:** the sun crosses the sky with the real hour, rising on the left at six and setting on the right at
eight; at night the two moons cross it instead. The time stands on the dunes, where the sun never passes.

![The Dune screensaver](docs/looks/dune-screensaver.jpg)

## Map

![Map](docs/looks/map.jpg)

A made-up hand-drawn map: a ragged coast with islands, mountain ranges and a volcano, forests, hills, rivers and a lake,
region names, a compass rose and a scale in leagues. The dock's apps are castles joined by dotted roads, with one more
for Settings; a cartouche holds the greeting, the clock and the date; a ribbon names the focused place.

**All apps** is a port on the coast. Sail from it and the map gives way to an isle where every other app is a village,
fourteen to an isle; an isle's own port sails on to the next, and **Back** sails home.

![The isles](docs/looks/map-isles.jpg)

**Remote:** the D-pad jumps to the nearest place that way, OK opens. ▼ past the last place lights the ribbon: OK
there sails straight to the isles. **Inputs**, at the top right, opens on a parchment scroll between wooden rollers;
Back rolls it up.

Its key stays `legend`, the name it had while it was being designed, so a TV that chose it keeps its choice.

**Screensaver:** a sea chart with the time in a cartouche, lit by the hour: the morning sun comes from the east, the
evening's from the west, moonlight at night. A ship sails a lane marked with the hours from one midnight port to the
other, the hours sailed in colour.

![The Map screensaver](docs/looks/map-screensaver.jpg)

## Orbit

![Orbit](docs/looks/orbit.jpg)

The grid of apps over the Earth's rim seen from orbit: its glow, the night side's city lights, the stars and a faint
orbit with a satellite that goes along it through the day. The tiles are dark glass with the app's icon in grey and its name spaced out; the focused
tile's banner lights up in colour. In place of the greeting, the focused app as the "mission in progress", with its
place in the list as a progress line; a telemetry strip shows the local time, the date, the network and the time on.
Inputs open on a mission-control panel.

**Screensaver:** the same planet with a satellite that goes once round the orbit a day, so where it is tells the
time; the time thin with its seconds, the date and the time on as telemetry.

![The Orbit screensaver](docs/looks/orbit-screensaver.jpg)

## CRT

![CRT](docs/looks/crt.jpg)

An old phosphor terminal. A pixel font, glowing, over scanlines, a band that rolls slowly down the tube and a faint
flicker. The header types itself in; the apps are a menu of `[ NAME ]` lines in three tabs (home, all, system), the
chosen one inverted; a box beside it holds the time, the date, the network, the time on and how many apps there are.
Green, amber or ice phosphor.

**Remote:** ▲▼ choose, ◀▶ tabs, OK opens.

**Screensaver:** the tube on standby: the time huge with the cursor blinking after it, and a log underneath that adds a
line every few seconds.

![The CRT screensaver](docs/looks/crt-screensaver.jpg)

## Pulse

![Pulse](docs/looks/pulse.jpg)

A game console's home. A row of rounded tiles across the top with each app's icon; the focused one grows, takes a white
ring and its name beside it, and stands large below the row. Behind it, a soft glow in the app's own colour, waves of
light moving slowly and specks drifting up. **Inputs** and **Settings** are round icons in the top bar, beside the
network and the time.

**Remote:** ◀▶ choose, OK opens. ▲ goes up to Inputs and Settings, ▼ back to the app you were on.

**Screensaver:** the time and the date over the same sky and waves.

![The Pulse screensaver](docs/looks/pulse-screensaver.jpg)

## Tactical

![Tactical](docs/looks/tactical.jpg)

A shooter's main menu. The launcher's name in very condensed, striped capitals, cut across, that glitch now and then
into orange and cyan; the TV's name under it in the accent; the apps as a menu of tall capitals, the chosen one on a
slanted bar, its name decoding letter by letter. Light rays from behind a panel with the local time, streaks and
embers across the scene, the keys along the bottom.

**Remote:** ▲▼ choose, ◀▶ tabs, OK opens.

**Screensaver:** the time huge in the striped, cut capitals, glitching now and then and decoding itself every minute,
over the rays, with a radar blip.

![The Tactical screensaver](docs/looks/tactical-screensaver.jpg)

## How the looks are built

Each look lives in its own folder, with everything it needs:

```
launcher/app/src/main/looks/
├── nothing/     NothingLook, NothingTone, NothingWallpaper, DayDots, Doto, the wallpaper and the red dots
├── terminal/    TerminalSkin, TerminalDream, TerminalPalette, JetBrains Mono
├── cyberpunk/   CyberpunkHome, CyberpunkTone, Chakra Petch
├── dune/        DuneHome, DuneTone, Michroma
├── map/         MapHome, MapDrawing, MapTone, Cinzel
├── orbit/       OrbitSkin, OrbitTone, Barlow
├── crt/         CrtHome, CrtDream, CrtTone, VT323
├── pulse/       PulseHome, PulseDream, PulseTone (Outfit, the base's font)
├── tactical/    TacticalHome, TacticalScene, TacticalDream, TacticalTone, Big Shoulders, Saira Condensed
└── shared/      what more than one look uses: ListLook, LookDream, Overlay and the shared texts (look_*, the language…)
```

Inside each: `java/` (the code), `res/` (fonts, pictures, and `values*/strings.xml` with its texts in English, Spanish
and Galician; other languages show them in English) and its fonts' licences. Every folder is in the launcher's
package, `com.gathin.tvhome`, and `launcher/app/build.gradle` adds them to the build.

The base, `launcher/app/src/main/java` and `res`, is the launcher as CleanYourTV ships it: plain, with no look of its
own. A look either draws over the base's grid of tiles (Nothing, Terminal, Orbit) or covers Home with a view of its
own that lists and opens the same apps, in the same order, with the same dock and hidden apps (Cyberpunk, Dune, Map,
CRT, Pulse, Tactical; the list looks start from `ListLook`). Every screensaver but Nothing's is a `LookDream`: a
1280×720 scene that drifts slowly against burn-in.

**To add a look:** give it a folder under `looks/` (and its name in `build.gradle`'s list), a key in `Aspect.ALL`,
its label in Launcher settings, and the line in `MainActivity` that puts it on Home. Start from the base, never from
another look. A tone, if it has some, is its own key in `SettingsFile`, so the phone can set it too.

## Staying up to date with CleanYourTV

This repo keeps only the launcher and what installs it, listed in [`.wallhouse-keep`](.wallhouse-keep). CleanYourTV's
debloat lists, add-ons, themes and docs live in [its own repo](https://github.com/Gathin23/cleanyourtv).

`tools/sync-cleanyourtv.sh` brings in what CleanYourTV has changed since the last time: its launcher fixes arrive,
the rest of its repo stays out. When a change of theirs and one of ours touch the same lines, it stops and names the
files to settle by hand. Then build and test the launcher (in `launcher/`:
`./gradlew testReleaseUnitTest lintRelease assembleRelease`) before a release.

## App ID

`io.github.thewallhouse.nothingtv`, set in `launcher/gradle.properties`. It never passes itself off as CleanYourTV,
and the two can be installed side by side. It stays as it is: a new ID would be a new app, which could not update the
launcher already on a TV. The code keeps CleanYourTV's `com.gathin.tvhome` package, so its screens are named like
`io.github.thewallhouse.nothingtv/com.gathin.tvhome.MainActivity`.

## Credits

- [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin23 and its contributors, MIT: the launcher at the
  core of this one.
- Fonts, all under the SIL Open Font License 1.1 and subset to Latin; each licence sits in its look's folder:
  [Doto](https://github.com/oliverlalan/Doto) by Oliver Lalan (with the colon adjusted),
  [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono), [Chakra Petch](https://github.com/cadsondemak/Chakra-Petch),
  [Michroma](https://github.com/googlefonts/Michroma-font), [Cinzel](https://github.com/NDISCOVER/Cinzel),
  [Barlow](https://github.com/jpt/barlow), [VT323](https://github.com/phoikoi/VT323),
  [Big Shoulders](https://github.com/xotypeco/big_shoulders) and [Saira](https://github.com/Omnibus-Type/Saira);
  Outfit comes with CleanYourTV's base.
- Nothing OS is a trademark of Nothing Technology Limited. This launcher is not affiliated with Nothing; its Nothing
  look only borrows the style.
