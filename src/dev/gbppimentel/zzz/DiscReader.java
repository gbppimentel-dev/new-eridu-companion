package dev.gbppimentel.zzz;

import android.graphics.Bitmap;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * English Drive Disc Storage detail panel at 1920 x 1080, controller layout.
 * Binarize only the selected panel. Common labels use small occupancy masks,
 * avoiding dozens of OCR passes per item. There is no cross-frame cache.
 */
final class DiscReader {
    private static final int LEFT = 1400, TOP = 220, WIDTH = 440, HEIGHT = 670;
    private final int[] pixels = new int[WIDTH * HEIGHT];
    private final Bitmap full;
    private final OcrEngine ocr;

    private DiscReader(Bitmap full, OcrEngine ocr) throws IOException {
        if (full.getWidth() != 1920 || full.getHeight() != 1080) {
            throw new IOException("Unexpected Storage Resolution");
        }
        this.full = full;
        this.ocr = ocr;
        full.getPixels(pixels, 0, WIDTH, LEFT, TOP, WIDTH, HEIGHT);
    }

    static JSONObject read(Bitmap full, OcrEngine ocr, int expectedSlot,
                           int expectedLevel, boolean locked) throws Exception {
        return new DiscReader(full, ocr).parse(expectedSlot, expectedLevel, locked);
    }

    static int level(Bitmap full, OcrEngine ocr) throws IOException {
        return new DiscReader(full, ocr).readLevel()[0];
    }

    private JSONObject parse(int expectedSlot, int expectedLevel, boolean locked) throws Exception {
        int[] lv = readLevel();
        if (lv[0] == 0) throw new IOException("Disc Is Not Upgraded");
        int slot = readSlot();
        if ((expectedSlot > 0 && slot != expectedSlot) || (expectedLevel >= 0 && lv[0] != expectedLevel)) {
            throw new IOException("Selection And Details Differ");
        }
        String rarity = lv[1] == 15 ? "S" : lv[1] == 12 ? "A" : "B";
        String main = stat(509);
        JSONArray subs = new JSONArray();
        for (int y : new int[]{587, 638, 690, 741}) {
            Box amount = box(1720, y - 15, 1820, y + 16, false);
            if (amount.width() < 8) {
                if (box(1426, y - 15, 1700, y + 16, false).width() > 0) {
                    throw new IOException("Substat Value Missing");
                }
                break;
            }
            String name = stat(y);
            int rolls = 1 + gain(y);
            double value = Math.round(10 * rolls * DiscFormat.rollValue(name, rarity)) / 10.0;
            if (!DiscAmount.matches(pixels, y, name, value)) {
                throw new IOException("Check " + name + " Value");
            }
            subs.put(new JSONObject().put("key", name).put("value", value).put("upgrades", rolls));
        }

        // The dark active buttons have a full white rim, unlike the unmarked icons.
        Box padlock = box(1500, 810, 1555, 862, false);
        if (padlock.width() > 40) locked = true;
        else if (padlock.width() == 24) locked = false;
        boolean trash = box(1422, 810, 1470, 862, false).width() > 40;
        JSONObject row = new JSONObject().put("set", readSet(slot)).put("slot", slot)
                .put("level", lv[0]).put("rarity", rarity).put("main", main).put("subs", subs)
                .put("locked", locked).put("trash", trash).put("location", "");
        String error = DiscFormat.validate(row);
        if (error != null) throw new IOException(error);
        return row;
    }

    private boolean ink(int x, int y, boolean gold) {
        int c = pixels[(y - TOP) * WIDTH + x - LEFT];
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        return r > 130 && (gold ? g > 80 && b < 90 : g > 130 && b > 130);
    }

    private final class Box {
        final int left, top, right, bottom;
        final boolean gold;
        Box(int l, int t, int r, int b, boolean gold) {
            left = l; top = t; right = r; bottom = b; this.gold = gold;
        }
        int width() { return Math.max(0, right - left); }
        int height() { return Math.max(0, bottom - top); }

        // Row-major 8 by 8 binary mask. Each cell is on if at least half of
        // its source pixels belong to the glyph. No images are persisted.
        long mask() {
            long result = 0;
            for (int y = 0; y < 8; y++) {
                int y1 = top + height() * y / 8, y2 = top + height() * (y + 1) / 8;
                for (int x = 0; x < 8; x++) {
                    int x1 = left + width() * x / 8, x2 = left + width() * (x + 1) / 8;
                    int hits = 0;
                    for (int j = y1; j < y2; j++) for (int i = x1; i < x2; i++) {
                        if (ink(i, j, gold)) hits++;
                    }
                    result = (result << 1) | (hits * 2 >= (x2 - x1) * (y2 - y1) ? 1 : 0);
                }
            }
            return result;
        }
    }

    private Box box(int l, int t, int r, int b, boolean gold) {
        int x1 = r, x2 = l, y1 = b, y2 = t;
        for (int y = t; y < b; y++) for (int x = l; x < r; x++) {
            if (ink(x, y, gold)) {
                x1 = Math.min(x1, x); x2 = Math.max(x2, x + 1);
                y1 = Math.min(y1, y); y2 = Math.max(y2, y + 1);
            }
        }
        return new Box(x1, y1, x2, y2, gold);
    }

    private static final Pattern LEVEL = Pattern.compile("(\\d{1,2})/(15|12|0?9)");
    private int[] readLevel() throws IOException {
        // The game zero-pads both fields. Never treat an OCR failure as 00.
        Box left = box(1514, 406, 1549, 435, false);
        Box right = box(1562, 406, 1601, 435, false);
        if (left.height() >= 17 && right.mask() == 0x6f6fec6e6f616f66L) {
            long digits = left.mask();
            if (digits == 0x6f6fec6e6f6b6f6eL) return new int[]{15, 15};
            if (digits == 0x676fef6363666f6fL) return new int[]{12, 15};
            if (digits == 0x667ffededfddff76L) return new int[]{6, 15};
            if (digits == 0x667ffbd6d6d3ff77L) return new int[]{3, 15};
            if (digits == 0x667fffdfdfd7ff76L) return new int[]{9, 15};
            if (digits == 0x667fffddddddff76L) return new int[]{0, 15};
        }
        for (int mode = 0; mode < 2; mode++) {
            String line = line(mode, 1511, 400, 96, 42).replaceAll("\\s+", "");
            Matcher m = LEVEL.matcher(line);
            if (m.matches()) {
                int v = Integer.parseInt(m.group(1)), cap = Integer.parseInt(m.group(2));
                if (v <= cap) return new int[]{v, cap};
            }
        }
        throw new IOException("Unreadable Disc Level");
    }

    // The hexagonal slot badge moves down one line for wrapped set names.
    private static final long[] BADGES = {
        0xfeff9f9f8f8f8f8fL, 0xfeff077ffee0ff7fL, 0xfeff077f7f07fffeL,
        0x1e3e3676e6ffff06L, 0x7fffe0fe7f037ffeL, 0x7fffe0ffffe37f3eL,
        0xfcffff9f9f8f8f8fL, 0xfefe7f3ffee0e07fL, 0xfeffff3f7f07c7feL,
        0x1e3e3e7666ffff06L, 0x7f7fe2fc7f0303feL, 0x7f7ffefeffe3e37fL
    };

    private int readSlot() throws IOException {
        for (int y : new int[]{355, 328}) {
            Box glyph = box(1425, y, 1443, y + 16, false);
            if (glyph.height() < 13 || glyph.width() < 6) continue;
            long shape = glyph.mask();
            for (int i = 0; i < BADGES.length; i++) {
                if (Long.bitCount(shape ^ BADGES[i]) <= 2) return i % 6 + 1;
            }
        }
        throw new IOException("Unreadable Disc Slot");
    }

    // Signature of the first 112 pixels of a title, independently of slot
    // number, portrait and the line break at the end of longer names.
    private static final class Title {
        final String name;
        final long first, second;
        Title(String n, long a, long b) { name = n; first = a; second = b; }
    }

    private static final Title[] TITLES = {
        new Title("Thorned Rose", 0x0070705b5e575700L, 0x000000ffd7d75500L),
        new Title("Shining Aria", 0x0042727f7f776600L, 0x000000ffffff6b01L),
        new Title("Moonlight Lullaby", 0x0050507f7b7f7500L, 0x000206ff7fffab00L),
        new Title("Dawn's Bloom", 0x0040607f777d6d00L, 0x000000fbebaba300L),
        new Title("Phaethon's Melody", 0x0040707f7e570500L, 0x00020afffbefa600L),
        new Title("Shadow Harmony", 0x0040707f7e776500L, 0x000030ffdffded00L),
        new Title("Branch & Blade Song", 0x0040607f7b736300L, 0x000202eff3feea00L),
        new Title("Astral Voice", 0x0000636f6d6d0d00L, 0x000202fede9e9a00L),
        new Title("Chaos Jazz", 0x0028784d4f7f6900L, 0x000000fcdcfea400L),
        new Title("Woodpecker Electro", 0x0030707f7b7f5400L, 0x000018fe7fffbe04L),
        new Title("Shockstar Disco", 0x0040707f7e776500L, 0x0000187fdbfb6f00L),
        new Title("Freedom Blues", 0x0060607f73531300L, 0x0004047ff7ff6f00L),
        new Title("Hormone Punk", 0x0000606f7f7e0c00L, 0x000000ff7f7f6600L),
        new Title("Soul Rock", 0x0040606e767f6900L, 0x00484ccdcecdc500L),
        new Title("Swing Jazz", 0x0041617f7f7d6d00L, 0x000000fcbcbd3c18L),
        new Title("Chaotic Metal", 0x0028784d4f7f6900L, 0x00000cffd7f7a600L),
        new Title("Thunder Metal", 0x0070705a5e575700L, 0x000404ffffffcd00L),
        new Title("King of the Summit", 0x0020605f5f7f3500L, 0x000101cfc7cdccc0L),
        new Title("Puffer Electro", 0x00416177775d0c00L, 0x004040fefc7c1c00L),
        new Title("Polar Metal", 0x0042627f775f0a00L, 0x000202fb73e3e300L),
        new Title("Proto Punk", 0x0040607f7b530300L, 0x000141f959795900L),
        new Title("Fanged Metal", 0x0060607f765e0e00L, 0x000000fffeffed60L)
    };

    private String line(int mode, int x, int y, int w, int h) {
        return mode == 0 ? ocr.brightLine(full, x, y, w, h) : ocr.readLine(full, x, y, w, h);
    }

    private String readSet(int slot) throws IOException {
        long a = new Box(1416, 273, 1472, 305, false).mask();
        long b = new Box(1472, 273, 1528, 305, false).mask();
        for (Title t : TITLES) {
            if (Long.bitCount(a ^ t.first) + Long.bitCount(b ^ t.second) <= 2) return t.name;
        }
        for (int mode = 0; mode < 2; mode++) {
            String label = line(mode, 1410, 271, 267, 32);
            String first = DiscFormat.canonicalSet(label.replaceAll("\\[.*|\\b" + slot + "$", ""));
            if (!first.isEmpty()) return first;
            label += " " + line(mode, 1410, 302, 259, 32);
            String name = DiscFormat.canonicalSet(label.replaceAll("\\[.*|\\b" + slot + "$", ""));
            if (!name.isEmpty()) return name;
        }
        throw new IOException("Unknown Disc Set");
    }

    // A level upgrade is encoded twice, with an orange +N beside the
    // substat name and a white value. Decode both before accepting a roll.
    private static final long[][] GAINS = {
        {0x1f7fff0f0f0f0f0fL, 0x1fffff1f1f1f1f1fL, 0x0f7fffcf0f0f0f0fL},
        {0x3efff7071f7effffL, 0x3e7ff76f1e3c7f7fL, 0x3effe70f3e7cffffL},
        {0x3effe73e3f67ff7eL, 0x3c7f7f1e3e67ff3eL, 0x7effe73e3e0fff7eL, 0x3e7fff3f3e3fff7fL},
        {0x0e1f3f3fffffff0eL},
        {0x7f7e7cfeff07ff7eL}
    };

    private int gain(int y) throws IOException {
        Box plus = box(1426, y - 15, 1718, y + 16, true);
        if (plus.width() == 0) return 0;
        Box n = box(plus.left + 13, y - 15, 1718, y + 16, true);
        if (n.height() < 14 || n.width() < 8 || n.width() > 14) {
            throw new IOException("Unreadable Substat Upgrades");
        }
        long m = n.mask();
        int best = 64, second = 64, result = 0;
        for (int i = 0; i < GAINS.length; i++) {
            int d = 64;
            for (long g : GAINS[i]) d = Math.min(d, Long.bitCount(m ^ g));
            if (d < best) { second = best; best = d; result = i + 1; }
            else second = Math.min(second, d);
        }
        if (best > 7 || best == second) throw new IOException("Uncertain Substat Upgrades");
        return result;
    }

    private static final class Stat {
        final int width;
        final String name;
        final long mask;
        Stat(String n, int w, long m) { name = n; width = w; mask = m; }
    }

    private static final Stat[] STATS = {
        new Stat("HP", 30, 0xd6f7f7f5f7f7f6d4L),
        new Stat("ATK", 44, 0x5f5f5f4acaebebabL),
        new Stat("DEF", 44, 0xdffffabfbfbafedeL),
        new Stat("PEN", 44, 0xddffffbfffdf9f9dL),
        new Stat("CRIT Rate", 115, 0xf8f8ff6f4fcfcfefL),
        new Stat("CRIT Rate", 115, 0x00f8fa6f4fcfcf81L),
        new Stat("CRIT DMG", 110, 0xffffff6767e7efafL),
        new Stat("CRIT DMG", 110, 0x00ffff6767e7ef83L),
        new Stat("Anomaly Proficiency", 245, 0x0010ffffffefe300L),
        new Stat("Anomaly Mastery", 207, 0x0008fffffffe0400L),
        new Stat("PEN Ratio", 113, 0xc0fafeffffffff6fL),
        new Stat("Physical DMG Bonus", 237, 0x049cfbffffff0100L),
        new Stat("Fire DMG Bonus", 186, 0x80b8f7d7dfff7f5fL),
        new Stat("Ice DMG Bonus", 172, 0x2838b7f7ffffffffL),
        new Stat("Impact", 81, 0x8081fffffdffb200L),
        new Stat("Energy Regen", 162, 0x8088f7fffff79210L),
        new Stat("Ether DMG Bonus", 204, 0x889cdfffffdfdfdfL),
        new Stat("Electric DMG Bonus", 231, 0x808cffffefefffffL)
    };

    private String stat(int y) throws IOException {
        Box text = box(1426, y - 15, 1700, y + 16, false);
        if (text.height() < 14) throw new IOException("Missing Stat Label");
        long m = text.mask();
        String name = "";
        int best = 7;
        for (Stat s : STATS) {
            if (s.width != text.width()) continue;
            int d = Long.bitCount(s.mask ^ m);
            if (d < best) { name = s.name; best = d; }
        }
        for (int mode = 0; mode < 2 && name.isEmpty(); mode++) {
            name = DiscFormat.canonicalStat(line(mode, 1424, y - 16, text.width() + 15, 34));
        }
        if (name.isEmpty()) throw new IOException("Unreadable Stat Label");
        Box suffix = box(1797, y - 15, 1820, y + 16, false);
        boolean pct = suffix.width() == 16 && Long.bitCount(suffix.mask() ^ 0x63f6fc7c1e3f2f6fL) <= 7;
        if (name.equals("ATK") || name.equals("DEF") || name.equals("HP")) return pct ? name + "%" : name;
        if (pct == (name.equals("PEN") || name.equals("Anomaly Proficiency"))) {
            throw new IOException("Unexpected Stat Units");
        }
        return name;
    }
}
