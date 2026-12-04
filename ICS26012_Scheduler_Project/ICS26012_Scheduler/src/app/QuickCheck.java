package app;

import core.*;
import java.util.*;
import model.*;

/**
 * Console test runner - NO GUI. Lets each member test their own algorithm quickly:
 *   java -cp out app.QuickCheck
 */
public class QuickCheck {
    public static void main(String[] args) {
        List<Job> jobs = new ArrayList<>();
        for (int[] r : SampleData.CPU) jobs.add(new Job(r[0], r[1], r[2], r[3]));

        for (CpuScheduler s : AlgorithmRegistry.cpu()) {
            System.out.println("== " + s.getName());
            try {
                List<Job> copies = new ArrayList<>();
                for (Job j : jobs) copies.add(j.copy());
                CpuResult r = CpuMetrics.compute(jobs, s.schedule(copies, SampleData.CPU_QUANTUM));
                StringBuilder sb = new StringBuilder();
                for (GanttSlice g : r.slices) {
                    sb.append('|').append(g.isIdle() ? "Idle" : "P" + g.pid).append(' ').append(g.end);
                }
                System.out.println("Gantt (starts at 0): " + sb);
                System.out.printf("avgWT=%.2f avgTAT=%.2f avgRT=%.2f util=%.1f%% thr=%.3f%n",
                        r.avgWaiting, r.avgTurnaround, r.avgResponse, r.utilization, r.throughput);
            } catch (UnsupportedOperationException e) {
                System.out.println("(not implemented yet)");
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }

        List<Integer> req = new ArrayList<>();
        for (int x : SampleData.DISK_REQUESTS) req.add(x);
        for (DiskScheduler s : AlgorithmRegistry.disk()) {
            System.out.println("== " + s.getName());
            try {
                List<Integer> path = s.schedule(new ArrayList<>(req), SampleData.DISK_HEAD,
                        SampleData.DISK_SIZE, SampleData.DISK_DIRECTION);
                DiskResult r = DiskMetrics.compute(req, SampleData.DISK_HEAD, path);
                System.out.println("Path: " + r.path);
                System.out.printf("total=%d avgSeek=%.2f%n", r.totalMovement, r.averageSeek);
            } catch (UnsupportedOperationException e) {
                System.out.println("(not implemented yet)");
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }
}
