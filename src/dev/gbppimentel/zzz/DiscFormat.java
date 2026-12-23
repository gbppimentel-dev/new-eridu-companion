package dev.gbppimentel.zzz;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Disc-only scanner exports for Zenless Optimizer (ZOOD) and Compiler (ZOD). */
final class DiscFormat {
    private DiscFormat() {}

    private static final Map<String, String> SET_KEYS = new LinkedHashMap<>();
    private static final Map<String, String> SET_NAMES = new HashMap<>();
    private static final Map<String, String> AGENTS = new HashMap<>();
    private static final Map<String, Stat> STATS = new HashMap<>();

    static {
        // English labels and keys used by Zenless Optimizer 1.15.0+zo.
        set("Woodpecker Electro", "WoodpeckerElectro");
        set("Puffer Electro", "PufferElectro");
        set("Shockstar Disco", "ShockstarDisco");
        set("Freedom Blues", "FreedomBlues");
        set("Hormone Punk", "HormonePunk");
        set("Soul Rock", "SoulRock");
        set("Swing Jazz", "SwingJazz");
        set("Chaos Jazz", "ChaosJazz");
        set("Proto Punk", "ProtoPunk");
        set("Inferno Metal", "InfernoMetal");
        set("Chaotic Metal", "ChaoticMetal");
        set("Thunder Metal", "ThunderMetal");
        set("Polar Metal", "PolarMetal");
        set("Fanged Metal", "FangedMetal");
        set("Branch & Blade Song", "BranchBladeSong");
        SET_NAMES.put("branchandbladesong", "Branch & Blade Song");
        set("Astral Voice", "AstralVoice");
        set("Shadow Harmony", "ShadowHarmony");
        set("Phaethon's Melody", "PhaethonsMelody");
        set("Yunkui Tales", "YunkuiTales");
        set("King of the Summit", "KingOfTheSummit");
        set("Dawn's Bloom", "DawnsBloom");
        set("Moonlight Lullaby", "MoonlightLullaby");
        set("White Water Ballad", "WhiteWaterBallad");
        set("Shining Aria", "ShiningAria");
        set("Bunny in Wonderland", "BunnyInWonderland");
        set("Notes From the Chained", "NotesFromTheChained");
        set("Wuthering Salon", "WutheringSalon");
        set("The Sky Ablaze", "TheSkyAblaze");
        set("Feathered Fate", "FeatheredFate");
        set("Thorned Rose", "ThornedRose");

        String agents = "Alice Anby Anton Aria AstraYao Banyue Ben Billy Burnice Caesar Cissia Claret "
                + "Corin Dialyn Ellen Evelyn Grace Harumasa Hugo Jane JuFufu Koleda Lighter Lucia Lucy "
                + "Lycaon Manato Miyabi NangongYu Nekomata Nicole Norma OrphieMagus PanYinhu Phoenix "
                + "Piper Promeia Pulchra Pyrois Qingyi Remielle Rina Roxy Seed Seth Severian Sigrid "
                + "Soldier0Anby Soldier11 Soukaku StarlightBilly Sunna Trigger Velina Vivian Yanagi "
                + "YeShunguang Yidhari Yixuan Yuzuha Zhao ZhuYuan";
        for (String agent : agents.split(" ")) AGENTS.put(normalize(agent), agent);

        // Allowed main slots followed by displayed substat value per roll for S, A, B.
        stat("HP", "hp", "1", 112, 79, 39);
        stat("ATK", "atk", "2", 19, 15, 7);
        stat("DEF", "def", "3", 15, 10, 5);
        stat("HP%", "hp_", "456", 3, 2, 1);
        stat("ATK%", "atk_", "456", 3, 2, 1);
        stat("DEF%", "def_", "456", 4.8, 3.2, 1.6);
        stat("CRIT Rate", "crit_", "4", 2.4, 1.6, 0.8);
        stat("CRIT DMG", "crit_dmg_", "4", 4.8, 3.2, 1.6);
        stat("Anomaly Proficiency", "anomProf", "4", 9, 6, 3);
        stat("PEN", "pen", "", 9, 6, 3);
        stat("PEN Ratio", "pen_", "5");
        stat("Anomaly Mastery", "anomMas_", "6");
        stat("Impact", "impact_", "6");
        stat("Energy Regen", "enerRegen_", "6");
        for (String element : new String[]{"Electric", "Fire", "Ice", "Physical", "Ether", "Wind"}) {
            stat(element + " DMG Bonus", element.toLowerCase(Locale.ROOT) + "_dmg_", "5");
        }
    }

    private static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9%_]", "");
    }

    private static void set(String name, String key) {
        SET_KEYS.put(name, key);
        SET_NAMES.put(normalize(name), name);
        SET_NAMES.put(normalize(key), name);
    }

    private static final class Stat {
        final String name, key, slots;
        final double[] rolls;
        Stat(String name, String key, String slots, double[] rolls) {
            this.name = name;
            this.key = key;
            this.slots = slots;
            this.rolls = rolls;
        }
    }

    private static void stat(String name, String key, String slots, double... rolls) {
        Stat stat = new Stat(name, key, slots, rolls);
        STATS.put(normalize(name), stat);
        STATS.put(normalize(key), stat);
        if (key.endsWith("_") && !name.endsWith("%")) STATS.put(normalize(name) + "%", stat);
    }

    static String[] setNames() {
        return SET_KEYS.keySet().toArray(new String[0]);
    }

    static String canonicalSet(String text) {
        String name = SET_NAMES.get(normalize(text));
        return name == null ? "" : name;
    }

    static String canonicalStat(String text) {
        Stat stat = STATS.get(normalize(text));
        return stat == null ? "" : stat.name;
    }

    private static int rank(String rarity) {
        String letter = rarity == null ? "" : rarity.trim().toUpperCase(Locale.ROOT);
        return letter.length() == 1 ? "SAB".indexOf(letter) : -1;
    }

    static double rollValue(String name, String rarity) {
        Stat stat = STATS.get(normalize(name));
        int rank = rank(rarity);
        return stat == null || stat.rolls.length == 0 || rank < 0 ? 0 : stat.rolls[rank];
    }

    private static double number(JSONObject obj, String field) {
        Object value = obj.opt(field);
        if (value instanceof Number) {
            double v = ((Number) value).doubleValue();
            if (!Double.isNaN(v) && !Double.isInfinite(v)) return v;
        }
        throw new IllegalArgumentException("Missing or unreadable " + field);
    }

    private static int integer(JSONObject obj, String field) {
        double v = number(obj, field);
        if (v != (int) v) throw new IllegalArgumentException("Invalid " + field);
        return (int) v;
    }

    private static boolean flag(JSONObject row, String field) {
        if (!row.has(field)) return false;
        Object value = row.opt(field);
        if (!(value instanceof Boolean)) throw new IllegalArgumentException("Unreadable " + field);
        return (Boolean) value;
    }

    private static JSONObject convert(JSONObject row, int id) throws JSONException {
        if (row == null) throw new IllegalArgumentException("Missing disc");
        String set = SET_KEYS.get(canonicalSet(row.optString("set")));
        if (set == null) throw new IllegalArgumentException("Unknown disc set");
        int rank = rank(row.optString("rarity"));
        if (rank < 0) throw new IllegalArgumentException("Unknown rarity");
        int level = integer(row, "level");
        if (level < 1 || level > 15 - rank * 3) {
            throw new IllegalArgumentException("Expected an upgraded disc within its level cap");
        }
        int slot = integer(row, "slot");
        Stat main = STATS.get(normalize(row.optString("main")));
        if (slot < 1 || slot > 6 || main == null || !main.slots.contains(String.valueOf(slot))) {
            throw new IllegalArgumentException("Main stat does not match slot " + slot);
        }

        JSONArray subs = row.optJSONArray("subs");
        if (subs == null || subs.length() < 1 || subs.length() > 4) {
            throw new IllegalArgumentException("Missing or extra substats");
        }
        JSONArray stats = new JSONArray();
        Set<Stat> seen = new HashSet<>();
        seen.add(main);
        int total = 0;
        for (int i = 0; i < subs.length(); i++) {
            JSONObject sub = subs.optJSONObject(i);
            Stat stat = sub == null ? null : STATS.get(normalize(sub.optString("key")));
            if (stat == null || stat.rolls.length == 0) throw new IllegalArgumentException("Unknown substat " + (i + 1));
            if (!seen.add(stat)) throw new IllegalArgumentException("Duplicate " + stat.name);
            double value = number(sub, "value");
            double base = stat.rolls[rank];
            int rolls = (int) Math.round(value / base);
            if (rolls < 1 || rolls > 6 || Math.abs(value - rolls * base) > 0.0001
                    || (sub.has("upgrades") && integer(sub, "upgrades") != rolls)) {
                throw new IllegalArgumentException("Inconsistent " + stat.name + " rolls");
            }
            total += rolls;
            stats.put(new JSONObject().put("key", stat.key).put("upgrades", rolls));
        }
        // Until all four lines exist, each upgrade must unlock a new one.
        int minRolls = 3 - rank + level / 3;
        if (total < minRolls || total > minRolls + 1 || subs.length() != Math.min(total, 4)) {
            throw new IllegalArgumentException("Substat rolls do not match the disc level");
        }

        String location = row.optString("location", "").trim();
        if (!location.isEmpty()) {
            location = AGENTS.get(normalize(location));
            if (location == null) throw new IllegalArgumentException("Unknown equipped agent");
        }
        return new JSONObject().put("id", "disc_" + id).put("setKey", set).put("slotKey", String.valueOf(slot))
                .put("level", level).put("rarity", "SAB".substring(rank, rank + 1))
                .put("mainStatKey", main.key).put("substats", stats)
                .put("location", location).put("lock", flag(row, "locked")).put("trash", flag(row, "trash"));
    }

    /** Returns null for a valid upgraded disc, otherwise a displayable reason. */
    static String validate(JSONObject row) {
        try {
            convert(row, 1);
            return null;
        } catch (IllegalArgumentException | JSONException e) {
            return e.getMessage();
        }
    }

    /** Validates the entire snapshot before returning it. Equal stats can belong to distinct discs. */
    static JSONObject export(JSONArray rows) {
        return export(rows, false);
    }

    /** Compiler accepts ZOD only. Export the bag without any equipped agent names.
     * Compiler keeps the full bag but only considers S-rank +15 discs for optimization.
     */
    static JSONObject compiler(JSONArray rows) {
        return export(rows, true);
    }

    private static JSONObject export(JSONArray rows, boolean compiler) {
        if (rows == null || rows.length() == 0) throw new IllegalArgumentException("No upgraded discs");
        JSONArray discs = new JSONArray();
        Set<String> equipped = new HashSet<>();
        try {
            for (int i = 0; i < rows.length(); i++) {
                JSONObject disc;
                try {
                    disc = convert(rows.optJSONObject(i), i + 1);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Disc " + (i + 1) + " — " + e.getMessage(), e);
                }
                String agent = disc.getString("location");
                if (!agent.isEmpty() && !equipped.add(agent + "/" + disc.getString("slotKey"))) {
                    throw new IllegalArgumentException("Two discs in the same slot on " + agent);
                }
                if (compiler) disc.put("location", "");
                discs.put(disc);
            }
            return new JSONObject().put("format", compiler ? "ZOD" : "ZOOD").put("version", 1)
                    .put("source", "New Eridu Companion").put("discs", discs);
        } catch (JSONException e) {
            throw new IllegalArgumentException("Unreadable disc data", e);
        }
    }
}
