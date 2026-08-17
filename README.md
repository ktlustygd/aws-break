# EC2 Stress Test (Java)

Small Java programs for stress-testing **your own** EC2 instance — CPU, memory,
disk I/O, and all three combined. Useful for validating CloudWatch alarms,
autoscaling triggers, OOM behavior, and general resilience testing.

## ⚠️ Before you run these

- **Only run against instances you own and control.** Running load/DoS-style
  tools against systems you don't own or don't have explicit permission to
  test is against AWS's Acceptable Use Policy and is illegal in most
  jurisdictions.
- **Snapshot first.** Take an AMI or EBS snapshot before running `CombinedStress`
  or `MemoryStress` — a wedged instance may need a stop/start from the AWS
  console to recover, not just a reboot.
- **Use a throwaway/isolated instance**, not one running production workloads.
- **Watch burstable-instance credits** (t2/t3/t4g) — sustained load drains CPU
  credits fast and can trigger throttling or extra cost depending on your
  "unlimited mode" billing settings. Same idea applies to gp2 EBS I/O credits.

## Files

| File | What it does |
|---|---|
| `CpuStress.java` | Spins up one thread per core doing busy-work math for a fixed duration. |
| `MemoryStress.java` | Allocates memory in chunks until `OutOfMemoryError`. Run with `-Xmx` to bound the blast radius. |
| `DiskStress.java` | Writes 1MB blocks with forced `fsync` for a fixed duration. |
| `CombinedStress.java` | Runs all three concurrently — the most aggressive option. |

## Build

```bash
javac CpuStress.java MemoryStress.java DiskStress.java CombinedStress.java
```

## Run

```bash
# CPU for 60s (default)
java CpuStress 60

# Memory, bounded heap so you control where OOM hits
java -Xmx512m MemoryStress

# Disk I/O for 60s, writes to /tmp by default
java DiskStress 60

# Everything at once
java CombinedStress
```

## Recovery

If the instance becomes unresponsive:
1. Try a normal reboot first via the AWS console/CLI.
2. If that doesn't recover it, use **Stop** then **Start** (not Reboot) — this
   moves the instance to fresh underlying hardware and clears hung kernel state.
3. Check CloudWatch metrics / system logs afterward to see what triggered.

## License

MIT — use at your own risk, against your own infrastructure only.
