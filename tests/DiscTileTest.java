package dev.gbppimentel.zzz;

import java.util.Arrays;

/** Synthetic geometry only. No account captures or Android runtime required. */
public final class DiscTileTest {
    private static final int[] FRAME = new int[1920 * 1080];
    private static final int X = 302, Y = 355;
    private static int checks;

    private static void check(boolean value) {
        if (!value) throw new AssertionError("Disc tile check " + (checks + 1));
        checks++;
    }

    private static void box(int x, int y, int w, int h, int color) {
        for (int r = y; r < y + h; r++) {
            int p = (Y + r) * 1920 + X + x;
            Arrays.fill(FRAME, p, p + w, color);
        }
    }

    private static void prefix(int x) {
        box(x, -7, 4, 15, -1);
        box(x, 5, 11, 3, -1);
        box(x + 13, -4, 4, 7, -1);
        box(x + 21, -4, 4, 7, -1);
        box(x + 16, 2, 6, 6, -1);
        box(x + 27, 4, 3, 4, -1);
    }

    private static void checkLevel(int level) {
        for (int x = X - 2; x <= X + 2; x++) {
            for (int y = Y - 2; y <= Y + 2; y++) check(DiscTile.level(FRAME, x, y) == level);
        }
    }

    // Render synthetic anti-aliased characters into a blank 440 x 670 detail panel.
    // Each digit of the pattern is a brightness from 0 to 9.
    private static void glyph(int[] panel, int left, int width, String pattern) {
        for (int i = 0; i < 35; i++) {
            int row = i / 5, col = i % 5;
            int brightness = (pattern.charAt(i) - '0') * 28;
            for (int y = row * 18 / 7; y < (row + 1) * 18 / 7; y++) {
                for (int x = col * width / 5; x < (col + 1) * width / 5; x++) {
                    panel[(579 - 220 + y) * 440 + left - 1400 + x] = brightness * 0x010101;
                }
            }
        }
    }

    private static void amounts() {
        int[] panel = new int[440 * 670];
        check(!DiscAmount.matches(panel, 587, "PEN", 9));
        check(!DiscAmount.matches(null, 587, "PEN", 9));
        glyph(panel, 1800, 14, "14872497866826849788258883748617883");
        check(DiscAmount.matches(panel, 587, "PEN", 9));
        check(!DiscAmount.matches(panel, 587, "PEN", 6));
        check(!DiscAmount.matches(panel, 587, "PEN", 19));
        check(!DiscAmount.matches(panel, 638, "PEN", 9));
        glyph(panel, 1788, 12, "12683379934789511794117941179411794");
        check(DiscAmount.matches(panel, 587, "ATK", 19));
        check(!DiscAmount.matches(panel, 587, "ATK", 9));
        Arrays.fill(panel, 0);
        glyph(panel, 1762, 14, "11484129741599458694997977999911394");
        glyph(panel, 1776, 6, "11111111111111111111111111345536886");
        glyph(panel, 1782, 14, "14972387863968717994496875957827884");
        check(DiscAmount.matches(panel, 587, "CRIT Rate", 4.8));
        check(!DiscAmount.matches(panel, 587, "CRIT Rate", 2.4));
        check(!DiscAmount.matches(panel, 587, "CRIT Rate", 4.6));
        check(!DiscAmount.matches(panel, 587, "HP", 4.8));
    }

    public static void main(String[] args) {
        check(DiscTile.level(null, X, Y) == -3);
        check(DiscTile.level(new int[100], X, Y) == -3);
        check(DiscTile.slot(FRAME, 0, 0) == -1);
        check(!DiscTile.locked(FRAME, 1920, 1080));
        checkLevel(-2);
        box(-48, -36, 96, 9, 0xffffbd00);
        checkLevel(-3);
        prefix(-23);
        checkLevel(-3);
        box(-36, -14, 72, 2, 0xffffff00);
        box(12, -7, 12, 15, -1);
        box(16, -4, 4, 9, 0);
        checkLevel(0);
        check(DiscTile.slot(FRAME, X, Y) == -1);
        box(16, -1, 4, 3, -1);
        checkLevel(-1);

        Arrays.fill(FRAME, 0);
        prefix(-29);
        box(11, -7, 4, 15, -1);
        box(20, -7, 9, 3, -1);
        box(19, -4, 4, 4, -1);
        box(20, -1, 9, 3, -1);
        box(26, 2, 3, 3, -1);
        box(20, 5, 9, 3, -1);
        checkLevel(15);
        check(!DiscTile.locked(FRAME, X, Y) && !DiscTile.trash(FRAME, X, Y));
        box(30, -68, 23, 23, 0xffbbbbbb);
        box(35, -63, 13, 13, 0);
        check(DiscTile.locked(FRAME, X, Y) && !DiscTile.trash(FRAME, X, Y));
        box(30, -68, 23, 23, 0xffbb2519);
        box(35, -63, 13, 13, 0);
        check(!DiscTile.locked(FRAME, X, Y) && DiscTile.trash(FRAME, X, Y));

        // Synthetic slot 1 with a short flag and a darker lower stem.
        box(-52, -132, 18, 18, 0xff161616);
        box(-47, -131, 8, 4, 0xffbbbbbb);
        box(-44, -127, 5, 5, 0xffeeeeee);
        box(-44, -122, 5, 8, 0xffaaaaaa);
        check(DiscTile.slot(FRAME, X, Y) == 1);
        amounts();
        System.out.println(checks + " disc tile and value checks passed");
    }
}
