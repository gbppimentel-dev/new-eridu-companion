package dev.gbppimentel.zzz;

/** English Drive Disc grid in a 1920 x 1080 ARGB capture. Anchors are the centers of Lv. labels. */
final class DiscTile {
    private DiscTile() {}
    private static final int WIDTH = 1920, HEIGHT = 1080;
    static final int UPGRADED = -1, EMPTY = -2, UNREADABLE = -3;

    // Each hex digit represents a 3 x 3 cell's mean green intensity, quantized to 16 shades.
    // The badge is 18 x 18 and shaded vertically, so a global white threshold loses strokes.
    private static final String[] SLOT = {
            "16972115be31119f31117c31116a31115821",
            "6899945888dc389aec8a9994784443377776",
            "6999955777dc19aaed19a9ba455588577774",
            "1499812bccc16f7bc2bc4993999998222662",
            "4899a7bc6665bebba32898a9455587466663",
            "6999a5cb5553dea994cb7797985687466663"
    };

    private static final class Label {
        int x, y;
    }

    private static int green(int color) {
        return color >>> 8 & 255;
    }

    private static int mean(int[] pixels, int x, int y, int width, int height) {
        int sum = 0;
        for (int r = y; r < y + height; r++) {
            int i = WIDTH * r + x;
            for (int c = 0; c < width; c++) sum += green(pixels[i + c]);
        }
        return sum / (width * height);
    }

    /** Normalize the anchor after scrolling. Reject clipped, dimmed and transitional labels. */
    private static int classify(int[] pixels, int cx, int cy, Label label) {
        if (pixels == null || pixels.length != WIDTH * HEIGHT ||
                cx < 60 || cx >= WIDTH - 60 || cy < 145 || cy >= HEIGHT - 14) return UNREADABLE;
        int left = cx + 36, right = cx - 36, top = cy + 12, bottom = cy - 12, count = 0;
        for (int y = cy - 12; y <= cy + 12; y++) {
            for (int x = cx - 36; x <= cx + 36; x++) {
                // A selected tile's yellow focus outline can touch the search area.
                int p = pixels[y * WIDTH + x];
                if (green(p) <= 145 || (p & 255) <= 145 || (p >>> 16 & 255) <= 145) continue;
                count++;
                if (x < left) left = x;
                if (x > right) right = x;
                if (y < top) top = y;
                if (y > bottom) bottom = y;
            }
        }
        if (count == 0) {
            // A missing label on a visible card is not evidence of a vacant slot.
            for (int y = cy - 122; y <= cy - 30; y += 4) {
                for (int x = cx - 48; x <= cx + 48; x += 4) {
                    int p = pixels[y * WIDTH + x];
                    if ((p >>> 16 & 255) > 95 || green(p) > 95 || (p & 255) > 95) return UNREADABLE;
                }
            }
            return EMPTY;
        }
        int w = right - left + 1, h = bottom - top + 1;
        int x = (left + right + 1) / 2, y = (top + bottom) / 2;
        if (count < 190 || count > 470 || w < 39 || w > 62 || h < 14 || h > 17 ||
                Math.abs(x - cx) > 4 || Math.abs(y - cy) > 4 ||
                mean(pixels, left + 1, y - 5, 3, 10) < 205 ||
                mean(pixels, left + 7, y - 5, 4, 10) > 75) return UNREADABLE;
        label.x = x;
        label.y = y;
        // A single zero has a tall hollow center bounded by two uninterrupted strokes.
        if (w >= 45 && w <= 48 && mean(pixels, right - 6, y - 2, 2, 6) < 80 &&
                mean(pixels, right - 10, y - 2, 3, 6) > 195 &&
                mean(pixels, right - 3, y - 2, 3, 6) > 195 &&
                mean(pixels, right - 7, y - 6, 4, 2) > 195 &&
                mean(pixels, right - 7, y + 5, 4, 2) > 195) return 0;
        // For a two-digit label confirm the upper-left stem and middle bar of the 5.
        if (w >= 56 && w <= 59 && mean(pixels, right - 9, y - 4, 3, 3) > 205 &&
                mean(pixels, right - 4, y - 4, 3, 2) < 155 &&
                mean(pixels, right - 8, y + 2, 3, 1) < 145 &&
                mean(pixels, right - 8, y - 1, 6, 2) > 210) return 15;
        return UPGRADED;
    }

    static int level(int[] pixels, int cx, int cy) {
        return classify(pixels, cx, cy, new Label());
    }

    static int slot(int[] pixels, int cx, int cy) {
        Label label = new Label();
        if (classify(pixels, cx, cy, label) < UPGRADED) return -1;
        int[] errors = new int[SLOT.length];
        for (int i = 0; i < 36; i++) {
            int x = label.x - 52 + 3 * (i % 6), y = label.y - 132 + 3 * (i / 6);
            int value = mean(pixels, x, y, 3, 3);
            for (int n = 0; n < SLOT.length; n++) {
                int delta = value - 17 * Character.digit(SLOT[n].charAt(i), 16);
                errors[n] += delta * delta;
            }
        }
        int best = Integer.MAX_VALUE, next = Integer.MAX_VALUE, slot = -1;
        for (int i = 0; i < errors.length; i++) {
            if (errors[i] < best) {
                next = best;
                best = errors[i];
                slot = i + 1;
            } else if (errors[i] < next) next = errors[i];
        }
        return best <= 60000 && next - best >= 12000 ? slot : -1;
    }

    // Sample the ring around the black lock or bin, clear of the S/A/B rank icon.
    private static final int[] RING = {10,0, -10,0, 0,10, -7,-7, 7,-7, -7,7, 7,7, -3,10, 3,10};
    private static boolean badge(int[] pixels, int cx, int cy, boolean trash) {
        Label label = new Label();
        if (classify(pixels, cx, cy, label) < UPGRADED) return false;
        int hits = 0;
        for (int i = 0; i < RING.length; i += 2) {
            int p = pixels[(label.y - 57 + RING[i + 1]) * WIDTH + label.x + 41 + RING[i]];
            int r = p >>> 16 & 255, g = green(p), b = p & 255;
            if (trash ? r >= 135 && g < 70 && b < 70 :
                    r >= 125 && g >= 125 && b >= 125 && Math.abs(r - g) < 10 && Math.abs(g - b) < 10) hits++;
        }
        return hits >= 8;
    }

    static boolean locked(int[] pixels, int cx, int cy) {
        return badge(pixels, cx, cy, false);
    }

    static boolean trash(int[] pixels, int cx, int cy) {
        return badge(pixels, cx, cy, true);
    }
}
