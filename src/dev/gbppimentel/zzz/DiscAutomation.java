package dev.gbppimentel.zzz;

import android.graphics.Bitmap;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Explicit inventory run only. No stage, resource, equipment, lock or discard commands. */
final class DiscAutomation {
    private static final Pattern COUNT = Pattern.compile("(\\d{1,4})\\s*/\\s*3000(?!\\d)");
    private final DailyAutomation a;
    private final int[] pixels = new int[1920 * 1080];
    private final JSONArray rows = new JSONArray(), issues = new JSONArray();
    private int storageCount, originalOrder = -1;
    private boolean reversed;

    DiscAutomation(DailyAutomation automation) { a = automation; }

    private Bitmap capture() throws Exception {
        a.check();
        Bitmap frame = a.capture.frame();
        try {
            frame.getPixels(pixels, 0, 1920, 0, 0, 1920, 1080);
            if (!a.foreground.gameVisible()) throw new InterruptedException("Game Left The Foreground");
            return frame;
        } catch (Exception e) { frame.recycle(); throw e; }
    }

    private void key(String key, int settle) throws Exception {
        a.check();
        a.input = key;
        a.inputAt = System.currentTimeMillis();
        String detail = a.step;
        if ("Reading Drive Discs".equals(a.step) && rows.length() > 0) {
            JSONObject last = rows.getJSONObject(rows.length() - 1);
            detail = last.getString("set") + " · Slot " + last.getInt("slot") + " · +" + last.getInt("level");
        }
        a.publish("running", detail);
        a.controller.press(key, 85);
        Thread.sleep(settle);
    }

    private String label(Bitmap frame, int x, int y, int width, int height, boolean bright) {
        String text = bright ? a.ocr.brightLine(frame, x, y, width, height)
                : a.ocr.readLine(frame, x, y, width, height);
        return DailyPolicy.clean(text).replace(" ", "");
    }

    private void openStorage() throws Exception {
        a.task("Checking City Controls");
        a.waitFor("The City In Controller Mode", f -> f.world() && !f.touch, 12000);
        a.task("Opening Storage");
        a.openGameMenu();
        for (int i = 0; i < 14; i++) {
            Bitmap frame = capture();
            int focus;
            try {
                focus = DiscGrid.menuFocus(pixels);
                if (focus < 0) { Thread.sleep(200); continue; }
                // The focused caption is black on yellow, so verify its cube icon.
                if (Math.abs(focus - 1125) < 55) {
                    if (!DiscGrid.storageIcon(pixels, focus)) { Thread.sleep(180); continue; }
                    key("A", 1100);
                    return;
                }
            } finally { frame.recycle(); }
            key(focus > 1125 ? "LEFT" : "RIGHT", 480);
        }
        throw new IOException("Could Not Focus Storage");
    }

    private void openDiscTab() throws Exception {
        a.task("Finding Drive Discs");
        boolean moved = false;
        for (int attempt = 0; attempt < 14; attempt++) {
            Bitmap frame = capture();
            try {
                String text = label(frame, 66, 117, 510, 44, false);
                if (DiscGrid.discTab(pixels) && text.contains("drivedisc")) {
                    Matcher matcher = COUNT.matcher(text);
                    if (matcher.find()) storageCount = Integer.parseInt(matcher.group(1));
                    return;
                }
                if (!moved && text.contains("engine") && DiscGrid.highlights(pixels,1412,134,80,75) > 420) {
                    moved = true;
                    key("R1", 780);
                    continue;
                }
            } finally { frame.recycle(); }
            Thread.sleep(300);
        }
        throw new IOException("Could Not Verify Drive Disc Storage");
    }

    private void verifyFilter(int selected) throws Exception {
        for (int attempt = 0; attempt < 6; attempt++) {
            Bitmap frame = capture();
            try {
                String title = label(frame, 1306, 38, 320, 46, true);
                if (title.contains("discfilter") && DiscGrid.sortChoice(pixels) == selected) return;
            } finally { frame.recycle(); }
            Thread.sleep(300);
        }
        throw new IOException("Drive Disc Filter Not Confirmed");
    }

    private int order() throws Exception {
        key("L3", 450);
        for (int attempt = 0; attempt < 6; attempt++) {
            Bitmap frame = capture();
            int current = DiscGrid.sortChoice(pixels);
            frame.recycle();
            if (current >= 0) { verifyFilter(current); return current; }
            Thread.sleep(250);
        }
        throw new IOException("Sort Menu Not Confirmed");
    }

    private void selectOrder(int current, int wanted) throws Exception {
        for (int i = 0; i < Math.abs(current - wanted); i++) {
            int next = current + (i + 1) * Integer.signum(wanted - current);
            key(wanted > current ? "DOWN" : "UP", 400);
            verifyFilter(next);
        }
        key("A", 550);
        verifyFilter(-1);
        if (wanted == 1) {
            Bitmap frame = capture();
            try {
                if (!label(frame, 1368, 139, 224, 52, true).contains("level")
                        && !label(frame, 1368, 139, 224, 52, false).contains("level"))
                    throw new IOException("Level Sort Not Confirmed");
            } finally { frame.recycle(); }
        }
    }

    private void sort() throws Exception {
        a.task("Sorting By Level");
        key("SELECT", 620);
        verifyFilter(-1);
        // Only the filter dialog has Reset in this position. Never send Y in the grid.
        Bitmap frame = capture();
        try {
            if (!label(frame, 1370, 1006, 150, 50, true).contains("reset"))
                throw new IOException("Filter Reset Not Confirmed");
        } finally { frame.recycle(); }
        key("Y", 450);
        verifyFilter(-1);
        originalOrder = order();
        selectOrder(originalOrder, 1);
        key("B", 620);
    }

    private void reverse() throws Exception {
        key("SELECT", 600);
        verifyFilter(-1);
        key("R3", 520);
        verifyFilter(-1);
        key("B", 650);
        reversed = !reversed;
    }

    private void returnToCity() throws Exception {
        a.task("Returning To The City");
        Bitmap frame = capture();
        frame.recycle();
        if (DiscGrid.cursor(pixels) == null) throw new IOException("Storage No Longer Visible");
        if (originalOrder != 1 || reversed) {
            key("SELECT", 650);
            verifyFilter(-1);
            if (reversed) { key("R3", 500); verifyFilter(-1); }
            if (originalOrder != 1) selectOrder(order(), originalOrder);
            key("B", 750);
            frame = capture();
            frame.recycle();
            if (!DiscGrid.discTab(pixels)) throw new IOException("Could Not Verify Storage");
        }
        key("B", 1000);
        DailyScreen back = a.waitFor("The Game Menu", f -> f.gameMenu || f.world(), 10000);
        if (back.gameMenu) key("B", 1000);
        a.waitFor("The City", DailyScreen::world, 12000);
    }

    private Bitmap next(DiscGrid.Cursor previous, boolean down) throws Exception {
        if (previous != null) key(down ? "DOWN" : "RIGHT", down ? 410 : 205);
        for (int attempt = 0; attempt < 12; attempt++) {
            Bitmap frame = capture();
            DiscGrid.Cursor pos = DiscGrid.cursor(pixels);
            if (pos != null && pos.moved(previous, down)) return frame;
            frame.recycle();
            Thread.sleep(180);
        }
        throw new IOException("Disc " + (rows.length() + issues.length() + 1) + " · Check Controller Selection");
    }

    private void read(Bitmap first, DiscGrid.Cursor pos, int index) throws Exception {
        String reason = "Details Unreadable";
        for (int attempt = 0; attempt < 3; attempt++) {
            if (attempt > 0) Thread.sleep(250);
            Bitmap frame = attempt == 0 ? first : capture();
            try {
                if (!pos.same(DiscGrid.cursor(pixels))) throw new IOException("Disc Selection Changed");
                int level = DiscTile.level(pixels, pos.cx(), pos.cy);
                int slot = DiscTile.slot(pixels, pos.cx(), pos.cy);
                if (level < DiscTile.UPGRADED || level == 0) continue;
                boolean locked = DiscTile.locked(pixels, pos.cx(), pos.cy);
                boolean trash = DiscTile.trash(pixels, pos.cx(), pos.cy);
                JSONObject row;
                try { row = DiscReader.read(frame, a.ocr, slot, level, locked); }
                catch (IOException error) { reason = error.getMessage(); continue; }
                if (locked != row.optBoolean("locked") || trash != row.optBoolean("trash")) {
                    reason = "Marker And Details Differ";
                    continue;
                }
                rows.put(row);
                a.stageIndex = rows.length();
                return;
            } finally { if (frame != first) frame.recycle(); }
        }
        issues.put("Disc " + index + " · " + reason);
        a.discFailed = issues.length();
    }

    private void scan() throws Exception {
        a.task("Reading Drive Discs");
        DiscGrid.Cursor previous = null;
        boolean down = false;
        int index = 0;
        while (index < DiscInventory.MAX_COUNT) {
            Bitmap frame = next(previous, down);
            DiscGrid.Cursor pos = DiscGrid.cursor(pixels);
            try {
                // Right wraps inside a row on Thor. Confirm the wrap before moving down.
                if (previous != null && previous.col == 8) {
                    previous = pos;
                    down = true;
                    continue;
                }
                down = false;
                int level = DiscTile.level(pixels, pos.cx(), pos.cy);
                if (level == 0) {
                    if (DiscReader.level(frame, a.ocr) != 0) throw new IOException("Check The First Level Zero Disc");
                    if (index == 0 && !reversed) {
                        reverse();
                        previous = null;
                        continue;
                    }
                    // A zero in the grid and on the selected card ends the level-sorted list.
                    a.discSkipped = storageCount > index ? storageCount - index : 1;
                    break;
                }
                read(frame, pos, ++index);
                if (issues.length() >= 5 && rows.length() == 0)
                    throw new IOException("Check English Disc Details · Previous Scan Kept");
                if (pos.col < 8 && DiscTile.level(pixels, DiscGrid.center(pos.col + 1), pos.cy) == DiscTile.EMPTY) {
                    if (storageCount != index) throw new IOException("Could Not Confirm The Last Disc");
                    break;
                }
                if (index == storageCount && pos.col == 8) {
                    // A completely upgraded inventory may end on a full ninth column.
                    if (pos.row == 3 && (pos.scroll < 0 || DiscGrid.thumbPixel(pixels[866 * 1920 + 1365]))) break;
                    if (pos.row < 3 && DiscTile.level(pixels, DiscGrid.center(0), pos.cy + 174) == DiscTile.EMPTY) break;
                }
                previous = pos;
            } finally { frame.recycle(); }
        }
        a.stageTotal = index + a.discSkipped;
    }

    void run() throws Exception {
        DiscInventory.filename(a.uid);
        openStorage();
        openDiscTab();
        sort();
        scan();
        a.check();
        JSONObject snapshot = DiscInventory.snapshot(a.uid, a.runId, rows, issues, a.discSkipped,
                System.currentTimeMillis() - a.started, System.currentTimeMillis());
        a.write(DiscInventory.filename(a.uid), snapshot);
        returnToCity();
    }
}
