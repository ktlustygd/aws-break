import java.util.ArrayList;
import java.util.List;

/**
 * MemoryStress - allocates memory in chunks until OutOfMemoryError.
 * Intended for testing your own EC2 instance / JVM behavior under memory pressure.
 *
 * IMPORTANT: run with a bounded heap (-Xmx) so you control the blast radius,
 * otherwise you risk the OS OOM killer taking down unrelated processes (e.g. sshd)
 * instead of just this JVM.
 *
 * Usage:
 *   javac MemoryStress.java
 *   java -Xmx512m MemoryStress [chunkSizeMb]   // default 50MB chunks
 */
public class MemoryStress {
    public static void main(String[] args) throws InterruptedException {
        int chunkSizeMb = args.length > 0 ? Integer.parseInt(args[0]) : 50;
        List<byte[]> hog = new ArrayList<>();

        try {
            while (true) {
                byte[] chunk = new byte[chunkSizeMb * 1024 * 1024];
                for (int i = 0; i < chunk.length; i += 4096) {
                    chunk[i] = 1; // touch pages so they're actually committed, not just reserved
                }
                hog.add(chunk);
                System.out.println("Allocated ~" + (hog.size() * chunkSizeMb) + " MB");
                Thread.sleep(200);
            }
        } catch (OutOfMemoryError e) {
            System.out.println("Hit OutOfMemoryError at ~" + (hog.size() * chunkSizeMb) + " MB");
        }
    }
}
