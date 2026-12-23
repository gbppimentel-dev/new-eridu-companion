package dev.gbppimentel.zzz;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** WebView actions are fixed. No filenames, arbitrary URLs or inventory data come from JavaScript. */
final class DiscLink {
    private final MainActivity app;
    private String lastStatus = "";
    private final long opened = System.currentTimeMillis();
    private long requested;
    private boolean exporting;

    DiscLink(MainActivity app) { this.app = app; }

    private boolean current(String account) {
        return app.active && app.ready && !app.isDestroyed() && account.equals(app.uid);
    }
    private void toast(String message) {
        if (app.active && app.ready) app.web.evaluateJavascript("toast(" + JSONObject.quote(message) + ")", null);
    }
    private void send(String account, JSONObject value) {
        if (current(account)) app.web.evaluateJavascript("window.discUpdate(" + value + ")", null);
    }

    // Called on the UI thread alongside the existing observer push. No new poll loop.
    void observe(JSONObject job) {
        if (job == null || !"discs".equals(job.optString("action")) || !app.uid.equals(job.optString("discAccount"))) return;
        String key = job.optString("id") + "/" + job.optLong("at") + "/" + job.optString("state");
        if (lastStatus.equals(key) || job.optLong("startedAt") < requested) return;
        lastStatus = key;
        requested = 0;
        if (!job.optBoolean("running")) { refresh(""); return; }
        try { send(app.uid, DiscInventory.state(new JSONObject().put("uid", app.uid), job, false)); }
        catch (Exception ignored) {}
    }

    void paused() {
        requested = 0;
        lastStatus = "";
    }

    private void refresh(String warning) {
        final String account = app.uid;
        if (app.assetWorker.isShutdown()) return;
        app.assetWorker.execute(() -> {
            JSONObject result;
            try {
                JSONObject job = DailyRunLink.status(app.getFilesDir());
                // After reopening the app, keep the saved list without a stale Stop banner.
                if ("stopped".equals(job.optString("state")) && job.optLong("at") < opened) job = null;
                result = DiscInventory.state(DiscInventory.read(app.getFilesDir(), account), job, true);
                if (!warning.isEmpty() && !result.optBoolean("running"))
                    result.put("phase", "attention").put("message", warning);
            } catch (Exception e) {
                result = app.object("{\"phase\":\"attention\",\"message\":\"Could Not Read Saved Discs\",\"discs\":[]}");
            }
            JSONObject value = result;
            app.runOnUiThread(() -> {
                if (!current(account) || requested > 0) return;
                send(account, value);
            });
        });
    }

    void action(String action) {
        if (!app.active || app.uid == null || !app.ready) return;
        try {
            if ("refresh".equals(action)) { refresh(""); return; }
            if ("stop".equals(action)) {
                JSONObject job = DailyRunLink.status(app.getFilesDir());
                if (requested > 0 || "discs".equals(job.optString("action")) && job.optBoolean("running"))
                    DailyRunLink.request(app.getFilesDir(), "stop", app.uid, "{}");
                if (requested > 0) { requested = 0; refresh("Scan Stopped"); }
                return;
            }
            if ("compiler".equals(action) || "teams".equals(action) || "zod".equals(action)) {
                DiscInventory.filename(app.uid);
                if (requested > 0 || exporting || DailyRunLink.busy(app.getFilesDir())) {
                    toast("Wait For The Current Task To Finish");
                    return;
                }
                if ("zod".equals(action)) export(app.uid, true);
                else app.startActivity(new android.content.Intent(app, CompilerActivity.class)
                    .putExtra("account",app.uid).putExtra("import","compiler".equals(action)));
                return;
            }
            if (!"connected".equals(app.state.optString("session"))) {
                refresh("Connect Your Linked Account First");
                return;
            }
            if (requested > 0 || exporting || DailyRunLink.busy(app.getFilesDir())) {
                toast("Wait For The Current Task To Finish");
                refresh("");
                return;
            }
            if ("scan".equals(action)) {
                if (!app.prefs.getBoolean("observer", true)) { refresh("Enable Game Detection First"); return; }
                DiscInventory.filename(app.uid);
                long start = System.currentTimeMillis();
                DailyRunLink.request(app.getFilesDir(), "discs", app.uid, "{}");
                requested = start;
                app.handler.postDelayed(() -> {
                    if (requested == start) {
                        requested = 0;
                        refresh("Scanner Did Not Start · Check Game Detection");
                    }
                }, 12000);
            } else if ("export".equals(action)) export(app.uid, false);
        } catch (Exception e) {
            if ("scan".equals(action)) refresh("Could Not Start Disc Scanner");
            else toast("Disc Action Unavailable");
        }
    }

    private void export(String account, boolean compiler) {
        exporting = true;
        app.assetWorker.execute(() -> {
            String result;
            try {
                JSONArray rows = DiscInventory.read(app.getFilesDir(), account).getJSONArray("discs");
                byte[] data = (compiler ? DiscFormat.compiler(rows) : DiscFormat.export(rows)).toString().getBytes(StandardCharsets.UTF_8);
                String name = (compiler ? "Compiler-ZOD-" : "ZZZ-Discs-") + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".json";
                save(app.getContentResolver(), name, data);
                result = "Saved To Downloads · " + name;
            } catch (Exception e) { result = "Export Failed · Check Saved Discs And Storage"; }
            String notice = result;
            app.runOnUiThread(() -> { exporting = false; if (current(account)) toast(notice); });
        });
    }

    private static void save(ContentResolver resolver, String name, byte[] data) throws Exception {
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("Downloads Unavailable");
        try {
            try (OutputStream output = resolver.openOutputStream(uri)) {
                if (output == null) throw new IOException("Storage Unavailable");
                output.write(data);
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(uri, values, null, null) != 1) throw new IOException("Could Not Publish Export");
        } catch (Exception e) {
            resolver.delete(uri, null, null);
            throw e;
        }
    }
}
