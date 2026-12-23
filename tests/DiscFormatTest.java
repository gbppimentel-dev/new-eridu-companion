package dev.gbppimentel.zzz;

import org.json.JSONArray;
import org.json.JSONObject;

/** Synthetic only. --sample and --compiler-sample generate files for empty test databases. */
public final class DiscFormatTest {
    static int checks;
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Disc format check " + (checks + 1));
        checks++;
    }
    static JSONObject sub(String key, double value) {
        return new JSONObject().put("key", key).put("value", value);
    }
    static JSONObject row() {
        return new JSONObject().put("set", "Woodpecker Electro").put("slot", 1)
                .put("rarity", "S").put("level", 15).put("main", "HP")
                .put("subs", new JSONArray().put(sub("CRIT Rate", 4.8))
                        .put(sub("CRIT DMG", 14.4)).put(sub("ATK%", 6)).put(sub("PEN", 9)));
    }
    static JSONArray sampleRows() {
        JSONArray rows = new JSONArray();
        String[] mains = {"HP", "ATK", "DEF", "Anomaly Proficiency", "Wind DMG Bonus", "Energy Regen"};
        int index = 0;
        for (String set : DiscFormat.setNames()) {
            int slot = index++ % 6 + 1;
            JSONObject test = row().put("slot", slot).put("main", mains[slot - 1]).put("set", set);
            if (index <= 6) test.put("location", "Koleda").put("locked", true);
            rows.put(test);
        }
        return rows;
    }
    static JSONObject sample() {
        return DiscFormat.export(sampleRows());
    }
    static void reject(JSONObject row) {
        check(DiscFormat.validate(row) != null);
        rejectExport(new JSONArray().put(row()).put(row));
    }
    static void rejectExport(JSONArray rows) {
        try {
            DiscFormat.export(rows);
            throw new AssertionError("Unexpectedly exported invalid snapshot");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage() != null);
        }
        try {
            DiscFormat.compiler(rows);
            throw new AssertionError("Unexpectedly exported invalid Compiler snapshot");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage() != null);
        }
    }
    public static void main(String[] args) {
        if (args.length == 1 && "--sample".equals(args[0])) {
            System.out.println(sample());
            return;
        }
        if (args.length == 1 && "--compiler-sample".equals(args[0])) {
            System.out.println(DiscFormat.compiler(sampleRows()));
            return;
        }
        check(DiscFormat.canonicalSet("Branch & Blade Song").equals("Branch & Blade Song"));
        check(DiscFormat.canonicalSet("  BRANCH-and-BLADE   SONG  ").equals("Branch & Blade Song"));
        check(DiscFormat.canonicalSet("Phaethon’s Melody").equals("Phaethon's Melody"));
        check(DiscFormat.canonicalSet("DawnsBloom").equals("Dawn's Bloom"));
        check(DiscFormat.canonicalSet("Unknown").isEmpty());
        check(DiscFormat.canonicalStat("hp_").equals("HP%"));
        check(DiscFormat.canonicalStat("HP").equals("HP"));
        check(DiscFormat.canonicalStat("Crit. Rate%").equals("CRIT Rate"));
        check(DiscFormat.canonicalStat("crit_dmg_").equals("CRIT DMG"));
        check(DiscFormat.canonicalStat("Shatter").isEmpty());
        check(DiscFormat.rollValue("DEF%", "A") == 3.2);
        check(DiscFormat.rollValue("Energy Regen", "S") == 0);
        check(DiscFormat.rollValue("ATK", "?") == 0);

        JSONObject test = row().put("set", "Branch & Blade Song").put("locked", true)
                .put("location", "Nangong Yu").put("scannerMetadata", "private");
        check(DiscFormat.validate(test) == null);
        JSONObject result = DiscFormat.export(new JSONArray().put(test));
        check(result.length() == 4 && !result.toString().contains("private"));
        check(result.getString("format").equals("ZOOD") && result.getInt("version") == 1);
        check(result.getString("source").equals("New Eridu Companion"));
        JSONObject disc = result.getJSONArray("discs").getJSONObject(0);
        check(disc.getString("id").equals("disc_1") && disc.getString("slotKey").equals("1"));
        check(disc.getString("setKey").equals("BranchBladeSong") && disc.getString("mainStatKey").equals("hp"));
        check(disc.getString("location").equals("NangongYu") && disc.getBoolean("lock") && !disc.getBoolean("trash"));
        JSONArray substats = disc.getJSONArray("substats");
        check(substats.length() == 4 && substats.getJSONObject(0).getString("key").equals("crit_"));
        check(substats.getJSONObject(0).getInt("upgrades") == 2 && substats.getJSONObject(1).getInt("upgrades") == 3);
        check(substats.getJSONObject(2).getString("key").equals("atk_") && substats.getJSONObject(3).getInt("upgrades") == 1);
        check(test.has("scannerMetadata") && test.getJSONArray("subs").getJSONObject(1).getDouble("value") == 14.4);
        check(sample().getJSONArray("discs").length() == 30);
        JSONObject compiler = DiscFormat.compiler(new JSONArray().put(test.put("uid", "private")
                .put("wengine", "private").put("id", "private").put("agent", "private"))
                .put(row().put("trash", true)).put(row()));
        check(compiler.getString("format").equals("ZOD") && compiler.getInt("version") == 1);
        check(compiler.length() == 4 && !compiler.toString().contains("private")
                && !compiler.toString().contains("Nangong"));
        JSONArray bag = compiler.getJSONArray("discs");
        check(bag.length() == 3 && bag.getJSONObject(0).getString("location").isEmpty());
        check(bag.getJSONObject(0).getBoolean("lock") && bag.getJSONObject(1).getBoolean("trash"));
        check(bag.getJSONObject(0).getString("setKey").equals("BranchBladeSong")
                && bag.getJSONObject(0).getJSONArray("substats").getJSONObject(1).getInt("upgrades") == 3);
        check(!bag.getJSONObject(1).get("id").equals(bag.getJSONObject(2).get("id")));
        check(test.getString("location").equals("Nangong Yu") && disc.getString("location").equals("NangongYu"));
        JSONArray duplicates = DiscFormat.export(new JSONArray().put(row()).put(row())).getJSONArray("discs");
        check(duplicates.length() == 2 && !duplicates.getJSONObject(0).get("id").equals(duplicates.getJSONObject(1).get("id")));

        JSONObject partial = row().put("level", 2).put("subs", new JSONArray()
                .put(sub("HP%", 3)).put(sub("DEF", 15)).put(sub("PEN", 9)));
        check(DiscFormat.validate(partial) == null);
        check(DiscFormat.compiler(new JSONArray().put(partial)).getJSONArray("discs").getJSONObject(0).getInt("level") == 2);
        reject(partial.put("level", 3));
        partial.put("level", 2).getJSONArray("subs").put(0, sub("HP%", 6));
        reject(partial);
        JSONObject a = row().put("rarity", "A").put("level", 12).put("subs", new JSONArray()
                .put(sub("DEF%", 6.4)).put(sub("DEF", 20)).put(sub("ATK%", 2)).put(sub("Anomaly Proficiency", 6)));
        check(DiscFormat.validate(a) == null);
        check(DiscFormat.compiler(new JSONArray().put(a)).getJSONArray("discs").getJSONObject(0).getString("rarity").equals("A"));
        reject(a.put("level", 13));
        JSONObject b = row().put("rarity", "B").put("level", 9).put("subs", new JSONArray()
                .put(sub("DEF%", 1.6)).put(sub("DEF", 5)).put(sub("CRIT Rate", 0.8)).put(sub("ATK", 7)));
        check(DiscFormat.validate(b) == null);
        check(DiscFormat.compiler(new JSONArray().put(b)).getJSONArray("discs").getJSONObject(0).getString("rarity").equals("B"));
        reject(b.put("level", 10));
        JSONObject max = row().put("subs", new JSONArray()
                .put(sub("CRIT Rate", 14.4).put("upgrades", 6)).put(sub("ATK", 19))
                .put(sub("ATK%", 3)).put(sub("PEN", 9)));
        check(DiscFormat.validate(max) == null);
        max.getJSONArray("subs").getJSONObject(0).put("upgrades", 5);
        reject(max);
        for (JSONObject bad : new JSONObject[]{sub("HP", 224), sub("PEN", 18), sub("ATK", 3),
                sub("DEF", 15.2), sub("CRIT Rate", 0.048), sub("CRIT Rate", 0),
                sub("CRIT Rate", -4.8), sub("PEN Ratio", 4.8), sub("CRIT DMG", 9.6),
                sub("Energy Regen", 6), sub("ATK%", 6), sub("Unknown", 10), new JSONObject()}) {
            JSONObject row = row();
            row.getJSONArray("subs").put(0, bad);
            reject(row);
        }
        for (Object bad : new Object[]{0, -1, 16, 1.5, 11, "15", JSONObject.NULL}) reject(row().put("level", bad));
        for (int slot : new int[]{0, 2, 3, 4, 5, 6, 7}) reject(row().put("slot", slot));
        reject(row().put("set", "Woodpecker"));
        reject(row().put("locked", "unknown"));
        reject(row().put("rarity", "SS"));
        reject(row().put("location", "Unknown"));
        reject(row().put("subs", new JSONArray()));
        rejectExport(new JSONArray());
        rejectExport(new JSONArray().put(test).put(test));
        System.out.println(checks + " disc export checks passed");
    }
}
