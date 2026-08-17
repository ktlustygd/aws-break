import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * DiskStress - writes large amounts of data to disk with forced fsync,
 * for testing your own EC2 instance's disk I/O / EBS burst-credit behavior.
 *
 * Usage:
 *   javac DiskStress.java
 *   java DiskStress [durationSeconds] [targetPath]
 *   // defaults: 60s, /tmp/disk-stress-test.bin
 */
public class DiskStress {
    public static void main(String[] args) throws Exception {
        long durationMs = (args.length > 0 ? Long.parseLong(args[0]) : 60) * 1000L;
        Path file = Path.of(args.length > 1 ? args[1] : "/tmp/disk-stress-test.bin");

        byte[] buffer = new byte[1024 * 1024]; // 1MB writes
        new Random().nextBytes(buffer);

        long end = System.currentTimeMillis() + durationMs;
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw")) {
            long written = 0;
            while (System.currentTimeMillis() < end) {
                raf.write(buffer);
                raf.getFD().sync(); // force actual disk write, not just page cache
                written += buffer.length;
            }
            System.out.println("Wrote ~" + (written / (1024 * 1024)) + " MB to " + file);
        } finally {
            Files.deleteIfExists(file); // cleanup
        }
    }
}
