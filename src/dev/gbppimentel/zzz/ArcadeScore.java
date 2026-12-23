package dev.gbppimentel.zzz;

/** Reads the fifteen illuminated digits in the live Snake Duel score strip. */
public final class ArcadeScore {
    private ArcadeScore() {}

    public static long read(int[] argb, int width, int height) {
        if (argb == null || width < 480 || height < 270 ||
            (long) width * height > argb.length) return -1;

        // Require the "S", "O" and colon. This rejects paused and results screens.
        if (segments(argb, width, height, 525) != 0x6d ||
            segments(argb, width, height, 614) != 0x3f ||
            !lit(argb, width, height, 734, 76) ||
            !lit(argb, width, height, 734, 94)) return -1;

        long score = 0;
        for (int i = 0; i < 15; i++) {
            // Glyph centers run from 786.5 to 1396.5 on a 1920 x 1080 capture.
            int x = 787 + (610 * i) / 14;
            int digit;
            switch (segments(argb, width, height, x)) {
                case 0x3f: digit = 0; break;
                case 0x06: digit = 1; break;
                case 0x5b: digit = 2; break;
                case 0x4f: digit = 3; break;
                case 0x66: digit = 4; break;
                case 0x6d: digit = 5; break;
                case 0x7d: digit = 6; break;
                case 0x07: digit = 7; break;
                case 0x7f: digit = 8; break;
                case 0x6f: digit = 9; break;
                default: return -1;
            }
            score = score * 10 + digit;
        }
        return score;
    }

    // Clockwise from the top, then the center bar.
    private static int segments(int[] pixels, int w, int h, int x) {
        return (lit(pixels, w, h, x,      61) ?  1 : 0) |
               (lit(pixels, w, h, x + 16, 72) ?  2 : 0) |
               (lit(pixels, w, h, x + 16, 97) ?  4 : 0) |
               (lit(pixels, w, h, x,     109) ?  8 : 0) |
               (lit(pixels, w, h, x - 16, 97) ? 16 : 0) |
               (lit(pixels, w, h, x - 16, 72) ? 32 : 0) |
               (lit(pixels, w, h, x,      85) ? 64 : 0);
    }

    private static boolean lit(int[] pixels, int w, int h, int x, int y) {
        int color = pixels[(y * h / 1080) * w + (x * w / 1920)];
        int r = (color >>> 16) & 255, g = (color >>> 8) & 255, b = color & 255;
        return g >= 145 && b >= 145 && g - r >= 55 && b - r >= 55;
    }
}
