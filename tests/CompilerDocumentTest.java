package dev.gbppimentel.zzz;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.Objects;

public final class CompilerDocumentTest {
    private static int count;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Compiler document check " + (count + 1));
        count++;
    }
    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("compiler-zod-").toFile();
        CompilerDocument document = new CompilerDocument(dir);
        try {
            byte[] json = DiscFormat.compiler(DiscFormatTest.sampleRows()).toString().getBytes("UTF-8");
            long start = 1000;
            String key = document.stage(json, start);
            check(document.size(key, start) == json.length);
            check(document.size("stale", start) == -1);
            check(dir.list().length == 0);
            File first = document.file(key, start);
            BasicFileAttributes initial = Files.readAttributes(first.toPath(), BasicFileAttributes.class);
            Thread.sleep(25);
            try (RandomAccessFile reader = new RandomAccessFile(first,"r")) {
                check(reader.read() == '{');
                File next = document.file(key, start + 100);
                BasicFileAttributes repeated = Files.readAttributes(next.toPath(), BasicFileAttributes.class);
                check(Objects.equals(initial.fileKey(),repeated.fileKey()));
                check(initial.lastModifiedTime().equals(repeated.lastModifiedTime()));
                check(Arrays.equals(json,Files.readAllBytes(next.toPath())));
                check(reader.getFilePointer()==1);
                String fresh = document.stage(new byte[] {1,2},start + 150);
                check(!fresh.equals(key));
                check(document.size(key,start + 200) == -1);
                check(document.file(fresh,start + 210).length() == 2);
                check(reader.length() == json.length);
                check(document.size(fresh,start + 150 + CompilerDocument.LIFETIME_MS) == -1);
                check(!first.exists());
                try {
                    document.file(fresh,start + 160 + CompilerDocument.LIFETIME_MS);
                    throw new AssertionError("Expired URI resolved");
                } catch (FileNotFoundException expected) { check(true); }
            }
            File leftover = document.file(document.stage(json, start),start);
            new CompilerDocument(dir);
            check(!leftover.exists());
        } finally {
            document.clear();
            Files.delete(dir.toPath());
        }
        System.out.println(count + " Compiler document checks passed");
    }
}
