package dev.gbppimentel.zzz;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.OpenableColumns;
import java.io.FileNotFoundException;
import java.io.IOException;
import android.os.Handler;
import android.os.Looper;

/** A temporary read-only JSON document for Compiler's normal file input. */
public final class CompilerFile extends ContentProvider {
    private static CompilerDocument document;
    private static Uri current;
    private static final Handler timeout = new Handler(Looper.getMainLooper());
    private static final Runnable expire = CompilerFile::clear;

    static synchronized Uri stage(byte[] json) {
        String token = document.stage(json, SystemClock.elapsedRealtime());
        current = Uri.parse("content://dev.gbppimentel.zzz.compiler/" + token + "/Drive-Discs.json");
        timeout.removeCallbacks(expire);
        timeout.postDelayed(expire, CompilerDocument.LIFETIME_MS);
        return current;
    }
    static synchronized void clear() {
        timeout.removeCallbacks(expire);
        current = null;
        if (document != null) document.clear();
    }
    private static synchronized int size(Uri uri) {
        if (current == null || !current.equals(uri)) return -1;
        return document.size(uri.getPathSegments().get(0), SystemClock.elapsedRealtime());
    }
    @Override public boolean onCreate() {
        document = new CompilerDocument(getContext().getCacheDir());
        return true;
    }
    @Override public String getType(Uri uri) { return size(uri) < 0 ? null : "application/json"; }
    @Override public Cursor query(Uri uri, String[] fields, String where, String[] args, String order) {
        int length = size(uri);
        if (length < 0) return null;
        if (fields == null) fields = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor cursor = new MatrixCursor(fields, 1);
        MatrixCursor.RowBuilder row = cursor.newRow();
        for (String col : fields) {
            if (OpenableColumns.DISPLAY_NAME.equals(col)) row.add("Drive-Discs.json");
            else if (OpenableColumns.SIZE.equals(col)) row.add(length);
            else row.add(null);
        }
        return cursor;
    }
    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        synchronized (CompilerFile.class) {
            if (!"r".equals(mode) || size(uri) < 0) throw new FileNotFoundException();
            try {
                return ParcelFileDescriptor.open(document.file(uri.getPathSegments().get(0),
                        SystemClock.elapsedRealtime()), ParcelFileDescriptor.MODE_READ_ONLY);
            } catch (IOException e) {
                throw new FileNotFoundException("Scan unavailable");
            }
        }
    }
    @Override public int delete(Uri uri, String selection, String[] args) { return 0; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
}
