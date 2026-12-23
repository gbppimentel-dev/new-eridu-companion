package dev.gbppimentel.zzz;

/** English, 16:9 controller layout, captured at 1920 x 1080 by GameCapture.
 * Coordinates refer to the focus border and level tag, never the disc artwork. */
final class DiscGrid {
    static final int WIDTH = 1920, COLUMNS = 9;
    static final class Cursor {
        final int col, row, cy, scroll;
        Cursor(int col, int row, int cy, int scroll) {
            this.col = col;
            this.row = row;
            this.cy = cy;
            this.scroll = scroll;
        }
        int cx() { return center(col); }
        boolean same(Cursor other) {
            return other != null && col == other.col && row == other.row
                    && Math.abs(cy - other.cy) < 3 && scroll == other.scroll;
        }
        boolean first() { return row == 0 && col == 0 && scroll <= 1; }
        boolean moved(Cursor old, boolean down) {
            if (old == null) return first();
            if (!down) return row == old.row && scroll == old.scroll
                    && col == (old.col + 1) % COLUMNS;
            if (col != old.col) return false;
            if (old.row < 3) return row == old.row + 1;
            return row == 3 && old.scroll >= 0 && scroll > old.scroll;
        }
    }
    static int center(int col) { return 167 + (int)Math.round(135.2 * col); }
    static boolean yellow(int c) {
        return (c >> 16 & 255) > 100 && (c >> 8 & 255) > 95 && (c & 255) < 85;
    }
    static boolean thumbPixel(int c) {
        return (c >> 16 & 255) > 90 && (c >> 8 & 255) > 90 && (c & 255) > 90;
    }
    static int highlights(int[] p, int x, int y, int w, int h) {
        int n = 0;
        for (int j = y; j < y + h; j += 2)
            for (int i = x; i < x + w; i += 2) if (yellow(p[WIDTH * j + i])) n++;
        return n;
    }
    static boolean discTab(int[] p) {
        return highlights(p, 1505, 130, 86, 77) > 390
                && highlights(p, 1420, 130, 60, 70) < 100;
    }
    static int scroll(int[] p) {
        for (int y = 238; y < 867; y++)
            if (thumbPixel(p[y * WIDTH + 1365]) && thumbPixel(p[(y + 4) * WIDTH + 1365])) return y;
        return -1;
    }
    static Cursor cursor(int[] p) {
        if (!discTab(p)) return null;
        Cursor found = null;
        for (int row = 0; row < 4; row++) {
            int cy = 355 + (int)Math.round(row * 174.2);
            for (int col = 0; col < COLUMNS; col++) {
                int x = center(col), left = 0, right = 0;
                for (int y = cy - 124; y < cy - 40; y += 3) {
                    if (yellow(p[y * WIDTH + x - 63])) left++;
                    if (yellow(p[y * WIDTH + x + 62])) right++;
                }
                if (left < 23 || right < 23) continue;
                if (found != null) return null;
                int thumb = scroll(p);
                found = new Cursor(col, row, cy, thumb < 0 ? -1 : Math.max(0, thumb - 239));
            }
        }
        return found;
    }
    // A confirmation in the sort popup is allowed only on the second entry (Level).
    static int sortChoice(int[] p) {
        for (int i = 0; i < 3; i++)
            if (highlights(p, 1630, 226 + i * 67, 64, 30) > 350) return i;
        return -1;
    }
    // The Storage cube inverts to dark strokes when selected. Check both
    // sides of the cutout and the yellow backing before allowing A.
    static boolean storageIcon(int[] p, int focus) {
        if (Math.abs(focus - 1124) > 9) return false;
        int[][] ink = {{1124,951},{1104,969},{1144,969},{1123,966},{1127,979}};
        int[][] fill = {{1118,976},{1136,964},{1127,960},{1090,959},{1160,968}};
        for (int[] point : fill) if (!yellow(p[point[1] * WIDTH + point[0]])) return false;
        for (int[] point : ink) if ((p[point[1] * WIDTH + point[0]] >> 8 & 255) > 65) return false;
        return true;
    }
    static int menuFocus(int[] p) {
        int start = -1;
        for (int x = 208; x < 1720; x++) {
            if (yellow(p[936 * WIDTH + x]) && yellow(p[1010 * WIDTH + x])) {
                if (start < 0) start = x;
            } else if (start >= 0) {
                if (x - start >= 88 && x - start <= 175) return (x + start) / 2;
                start = -1;
            }
        }
        return -1;
    }
}
