package dev.gbppimentel.zzz;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/** One immutable private document per confirmed import. Access is serialized by CompilerFile. */
final class CompilerDocument {
    static final long LIFETIME_MS = 60000;
    private final File backing;
    private byte[] bytes;
    private long expires;
    private String token;
    private boolean written;

    CompilerDocument(File cacheDir) {
        backing = new File(cacheDir, "compiler-zod-current.json");
        clear(); // Discard any leftover from an abruptly terminated browser process.
    }

    String stage(byte[] json, long now) {
        clear();
        bytes = json;
        token = UUID.randomUUID().toString();
        expires = now + LIFETIME_MS;
        return token;
    }

    int size(String key, long now) {
        if (token == null || !token.equals(key)) return -1;
        if (now >= expires) { clear(); return -1; }
        return bytes.length;
    }

    File file(String key, long now) throws IOException {
        if (size(key, now) < 0) throw new FileNotFoundException("Import expired");
        // WebView may open a file multiple times, first for metadata, then
        // for its contents. Keep the very same inode and timestamp for both.
        if (!written) {
            try {
                Files.write(backing.toPath(), bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                written = true;
            } catch (IOException e) {
                clear();
                throw e;
            }
        }
        return backing;
    }

    void clear() {
        token = null;
        written = false;
        bytes = null;
        expires = 0;
        backing.delete();
    }
}
