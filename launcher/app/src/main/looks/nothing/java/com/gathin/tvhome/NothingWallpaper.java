package com.gathin.tvhome;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * The Nothing look: its wallpaper ships inside the app, so a TV set up without a computer (only the APK) gets it too.
 * It is copied once to the app's private files and used when no theme put a wallpaper on the TV.
 * The wallpaper is black with a soft grey light behind the clock (top left) and a sphere of dots in the opposite
 * corner; it replaced a grid of dots over the whole screen, which crowded it. The copy has a new name so TVs that
 * kept the old one take the new, and the old copy is removed.
 */
final class NothingWallpaper {
    private static final String NAME = "nothing_wallpaper_v2.jpg";
    private static final String OLD_NAME = "nothing_wallpaper.jpg";

    private NothingWallpaper() {
    }

    static File file(Context ctx) {
        File old = new File(ctx.getFilesDir(), OLD_NAME);
        if (old.exists()) old.delete();
        File out = new File(ctx.getFilesDir(), NAME);
        if (out.isFile() && out.length() > 0) return out;
        try (InputStream in = ctx.getResources().openRawResource(R.raw.nothing_wallpaper_v2);
             OutputStream os = new FileOutputStream(out)) {
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0; ) os.write(buf, 0, n);
            return out;
        } catch (Exception e) {
            out.delete();
            return null;
        }
    }
}
