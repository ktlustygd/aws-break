/**
 * CpuStress - burns CPU across all available cores for a fixed duration.
 * Intended for testing your own EC2 instance's behavior under sustained CPU load
 * (e.g. autoscaling triggers, CloudWatch alarms, burstable-instance credit drain).
 *
 * Usage:
 *   javac CpuStress.java
 *   java CpuStress [durationSeconds]   // default 60s
 */
public class CpuStress {
    public static void main(String[] args) throws InterruptedException {
        long durationMs = (args.length > 0 ? Long.parseLong(args[0]) : 60) * 1000L;
        int threads = Runtime.getRuntime().availableProcessors();

        System.out.println("Spinning up " + threads + " CPU-burning threads for " + (durationMs / 1000) + "s...");

        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                long end = System.currentTimeMillis() + durationMs;
                double x = 0;
                while (System.currentTimeMillis() < end) {
                    x += Math.sqrt(Math.random()); // busy work, no sleeping
                }
            });
            t.setDaemon(true);
            t.start();
        }

        Thread.sleep(durationMs);
        System.out.println("Done.");
    }
}
