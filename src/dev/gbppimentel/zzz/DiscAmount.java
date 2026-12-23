package dev.gbppimentel.zzz;

import java.util.Locale;

/** Independent white-number verification for the 440 x 670 Storage detail crop. */
final class DiscAmount {
    private DiscAmount() {}
    private static final int LEFT = 1400, TOP = 220, WIDTH = 440;

    // Each hex digit is a cell's mean brightness in a 5 x 7 sample.
    // Glyphs touch at this resolution. Walk from the right-aligned edge using font advances.
    private static final String[] GLYPHS = {
            "16dc44edeb9f69eaf48fbf48fafade29ee7", // 0
            "129d54bff66cdf612af611af611af611ae6",
            "15dd54defd6c5ae125ea14dd33cf955efed",
            "16dd64ecdd276bd13ef8127cd5c9be29ee9",
            "117d612df618ff74ebf6bfcfbceffe224e7",
            "1ceeb3fdb94fa834fefb374ae6d8ce2aee8",
            "16dc35ecdbaf783cfefabf6be9f8ce2bee7",
            "9dddd8bcfe214f811ae212e9125f6127e41",
            "17ec34ebea5f9db1bff66f9db8f7cd3bee7",
            "17db37fceabf3ad7fcee29dde5c7dc2bed5",
            "1111111111211112111131111579975bffb"  // decimal
    };

    private static int green(int[] pixels, int x, int y) {
        return pixels[(y - TOP) * WIDTH + x - LEFT] >>> 8 & 255;
    }

    private static int glyph(int[] pixels, int left, int top, int width, int height) {
        int[] scores = new int[GLYPHS.length];
        for (int row = 0; row < 7; row++) {
            int t = top + row * height / 7, b = top + (row + 1) * height / 7;
            for (int col = 0; col < 5; col++) {
                int l = left + col * width / 5, r = left + (col + 1) * width / 5;
                int sum = 0;
                for (int y = t; y < b; y++) {
                    for (int x = l; x < r; x++) sum += green(pixels, x, y);
                }
                int shade = sum / ((b - t) * (r - l) * 16);
                for (int i = 0; i < scores.length; i++) {
                    int delta = shade - Character.digit(GLYPHS[i].charAt(row * 5 + col), 16);
                    scores[i] += delta * delta;
                }
            }
        }
        int best = Integer.MAX_VALUE, next = Integer.MAX_VALUE, digit = -1;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] < best) {
                next = best;
                best = scores[i];
                digit = i;
            } else if (scores[i] < next) next = scores[i];
        }
        return best <= 750 && next - best >= 60 ? digit : -1;
    }

    /** The stat reader has checked units. Require every visible digit to agree with the roll value. */
    static boolean matches(int[] pixels, int y, String name, double value) {
        if (pixels == null || pixels.length != WIDTH * 670 || y < TOP + 15 || y >= TOP + 655 ||
                name == null || !(value > 0 && value <= 999)) return false;
        boolean percent = name.endsWith("%") || name.startsWith("CRIT");
        int end = percent ? 1796 : 1814, top = y + 16, bottom = y - 16, left = end;
        for (int row = y - 15; row <= y + 15; row++) {
            for (int x = 1720; x < end; x++) {
                if (green(pixels, x, row) <= 130) continue;
                if (row < top) top = row;
                if (row > bottom) bottom = row;
                if (x < left) left = x;
            }
        }
        int height = bottom - top + 1;
        if (height < 16 || height > 19) return false;
        String text = value == (int) value ? Integer.toString((int) value) : String.format(Locale.ROOT, "%.1f", value);
        for (int i = text.length() - 1; i >= 0; i--) {
            char c = text.charAt(i);
            int width = c == '1' ? 12 : c == '.' ? 6 : 14;
            end -= width;
            if (glyph(pixels, end, top, width, height) != (c == '.' ? 10 : c - '0')) return false;
        }
        return Math.abs(left - end) <= 3;
    }
}
