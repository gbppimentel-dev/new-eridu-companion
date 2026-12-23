package dev.gbppimentel.zzz;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/** The last completed pass is the only export source. Never merge OCR runs or deduplicate by stats. */
final class DiscInventory {
    static final int MAX_COUNT = 3000;

    static String filename(String uid) throws IOException {
        if (uid == null || !uid.matches("[1-9][0-9]{7,11}")) throw new IOException("Select Your Linked Account");
        return "discs-" + uid + ".json";
    }

    static JSONObject read(File dir, String uid) throws Exception {
        File file = new File(dir, filename(uid));
        if (!file.exists()) return new JSONObject().put("uid", uid).put("phase", "idle")
                .put("discs", new JSONArray()).put("issues", new JSONArray());
        if (file.length() > 4 * 1024 * 1024) throw new IOException("Invalid Disc Inventory");
        JSONObject snapshot = new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        if (!uid.equals(snapshot.optString("uid")) || snapshot.getJSONArray("discs").length() != snapshot.getInt("scanned"))
            throw new IOException("Disc Inventory Could Not Be Verified");
        return snapshot;
    }

    static JSONObject snapshot(String uid, String run, JSONArray discs, JSONArray issues, int skipped,
                               long elapsed, long now) throws Exception {
        filename(uid);
        int count = discs.length(), failed = issues.length();
        if (skipped < 0 || count + failed + skipped > MAX_COUNT || count == 0 && failed > 0)
            throw new IOException("No Readable Discs · Previous Scan Kept");
        if (count > 0) DiscFormat.export(discs);
        return new JSONObject().put("uid", uid).put("run", run).put("discs", discs)
                .put("complete", failed == 0).put("updated", now).put("running", false)
                .put("phase", failed == 0 ? "complete" : "partial").put("elapsed", elapsed)
                .put("scanned", count).put("skipped", skipped).put("failed", failed)
                .put("total", count + skipped + failed).put("issues", issues);
    }

    static JSONObject state(JSONObject saved, JSONObject job, boolean full) throws Exception {
        if (job == null || !"discs".equals(job.optString("action"))
                || !saved.optString("uid").equals(job.optString("discAccount"))) return saved;
        if (job.optBoolean("running")) {
            JSONObject out = full ? saved : new JSONObject().put("uid", saved.optString("uid"));
            return out.put("phase", job.optString("state")).put("running", true)
                    .put("message", job.optString("message")).put("step", job.optString("step"))
                    .put("elapsed", job.optLong("elapsedMs")).put("input", job.optString("input"))
                    .put("inputAt", job.optLong("inputAt")).put("total", job.optInt("stageTotal"))
                    .put("scanned", job.optInt("stageIndex")).put("skipped", job.optInt("discSkipped"))
                    .put("failed", job.optInt("discFailed"));
        }
        String phase = job.optString("state");
        if (!"complete".equals(phase) && job.optLong("at") >= saved.optLong("updated")) {
            if (job.optString("id").equals(saved.optString("run")) && saved.has("run")) {
                saved.put("returnWarning", "Scan Saved · Return To The City Manually");
            } else {
                saved.put("phase", phase).put("message", "interrupted".equals(phase)
                        ? "Scan Interrupted · Return To The City" : job.optString("message"));
            }
        }
        return saved;
    }
}
