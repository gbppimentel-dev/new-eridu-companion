"""Optional local replay of English controller Storage PNGs. No screenshots belong in Git.

After tests/native-checks.py fetches the test JAR, run with private PNG paths as
arguments. Accepts full 1920x1080 frames and 440x670 panel crops from (1400,220).
Checks the fast path with OCR disabled. It prints counts and failing sample
indices only, and does not write any disc data.
"""
from pathlib import Path
import argparse
import os
import subprocess
import tempfile


ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'src/dev/gbppimentel/zzz'
JAR = ROOT / 'reference/json-test.jar'
JAVA_HOME = os.environ.get('JAVA_HOME')


def tool(name):
    return str(Path(JAVA_HOME) / 'bin' / name) if JAVA_HOME else name


BITMAP = """package android.graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public final class Bitmap {
    private final BufferedImage image;
    public Bitmap(String path) throws Exception {
        image = ImageIO.read(new File(path));
        if (image == null || !(image.getWidth() == 1920 && image.getHeight() == 1080
                || image.getWidth() == 440 && image.getHeight() == 670)) {
            throw new IllegalArgumentException("Unexpected replay resolution");
        }
    }
    public int getWidth() { return 1920; }
    public int getHeight() { return 1080; }
    public void getPixels(int[] out, int offset, int stride, int x, int y, int w, int h) {
        int dx = image.getWidth() == 440 ? 1400 : 0;
        int dy = image.getHeight() == 670 ? 220 : 0;
        image.getRGB(x - dx, y - dy, w, h, out, offset, stride);
    }
}
"""

REPLAY = """package dev.gbppimentel.zzz;
import android.graphics.Bitmap;
import java.io.IOException;
import java.util.HashSet;
import org.json.JSONObject;

final class OcrEngine {
    String readLine(Bitmap b, int x, int y, int w, int h) { return ""; }
    String brightLine(Bitmap b, int x, int y, int w, int h) { return ""; }
}

public final class Replay {
    public static void main(String[] paths) throws Exception {
        int kept = 0, zero = 0, failed = 0;
        OcrEngine ocr = new OcrEngine();
        HashSet<String> sets = new HashSet<>();
        for (int i = 0; i < paths.length; i++) {
            Bitmap b = new Bitmap(paths[i]);
            try {
                int level = DiscReader.level(b, ocr);
                if (level == 0) {
                    try {
                        DiscReader.read(b, ocr, -1, -1, false);
                        throw new AssertionError("Unupgraded disc accepted");
                    } catch (IOException expected) { zero++; }
                    continue;
                }
                JSONObject row = DiscReader.read(b, ocr, -1, level, false);
                if (DiscFormat.validate(row) != null || row.getInt("level") != level
                        || row.getBoolean("locked") && row.getBoolean("trash")) {
                    throw new AssertionError("Invalid disc accepted");
                }
                try {
                    DiscReader.read(b, ocr, row.getInt("slot") % 6 + 1, level, false);
                    throw new AssertionError("Mismatched grid selection accepted");
                } catch (IOException expected) { /* selected tile changed */ }
                sets.add(row.getString("set"));
                kept++;
            } catch (IOException failure) {
                failed++;
                System.out.println("Sample " + (i + 1) + " failed. " + failure.getMessage());
            }
        }
        System.out.printf("Read %d upgraded across %d sets, excluded %d level-zero, failed %d.%n",
                kept, sets.size(), zero, failed);
        if (failed > 0) throw new AssertionError("Replay needs review");
    }
}
"""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('panels', nargs='+', type=Path)
    args = parser.parse_args()
    if not JAR.is_file():
        parser.error('Run tests/native-checks.py first to fetch the test dependency.')
    with tempfile.TemporaryDirectory() as folder:
        out = Path(folder)
        (out / 'Bitmap.java').write_text(BITMAP)
        (out / 'Replay.java').write_text(REPLAY)
        sources = [SRC / 'DiscFormat.java', SRC / 'DiscReader.java', SRC / 'DiscAmount.java']
        subprocess.run([tool('javac'), '-cp', JAR, '-d', out, *sources,
                        out / 'Bitmap.java', out / 'Replay.java'], check=True)
        subprocess.run([tool('java'), '-Djava.awt.headless=true', '-cp',
                        str(out) + os.pathsep + str(JAR), 'dev.gbppimentel.zzz.Replay',
                        *args.panels], check=True)


if __name__ == '__main__':
    main()
