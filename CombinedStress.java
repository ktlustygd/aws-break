/**
 * CombinedStress - runs CPU, memory, and disk stress concurrently.
 * This is the most aggressive test in this repo and the most likely to
 * wedge an instance to the point where a stop/start (not just reboot)
 * is needed to recover. Test on a throwaway instance; snapshot first.
 *
 * Usage:
 *   javac CpuStress.java MemoryStress.java DiskStress.java CombinedStress.java
 *   java CombinedStress
 */
public class CombinedStress {
    public static void main(String[] args) throws Exception {
        Thread cpu = new Thread(() -> {
            try { CpuStress.main(new String[]{}); } catch (Exception ignored) {}
        });
        Thread mem = new Thread(() -> {
            try { MemoryStress.main(new String[]{}); } catch (Exception ignored) {}
        });
        Thread disk = new Thread(() -> {
            try { DiskStress.main(new String[]{}); } catch (Exception ignored) {}
        });

        cpu.start();
        mem.start();
        disk.start();

        cpu.join();
        mem.join();
        disk.join();
    }
}
