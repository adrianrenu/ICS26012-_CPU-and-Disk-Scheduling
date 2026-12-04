package core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.CpuResult;
import model.GanttSlice;
import model.Job;

/** Shared, single source of truth for the CPU formulas in section 4.3 of the project sheet. */
public final class CpuMetrics {
    private CpuMetrics() { }

    public static CpuResult compute(List<Job> original, List<GanttSlice> raw) {
        if (raw == null || raw.isEmpty()) {
            throw new IllegalStateException("The scheduler returned an empty Gantt chart.");
        }
        List<GanttSlice> slices = merge(raw);

        List<Job> jobs = new ArrayList<>();
        Map<Integer, Job> byPid = new HashMap<>();
        for (Job j : original) {
            Job c = j.copy();
            jobs.add(c);
            byPid.put(c.pid, c);
        }

        Map<Integer, Integer> ran = new HashMap<>();
        int busy = 0;
        int expectedStart = 0;
        for (GanttSlice s : slices) {
            if (s.start != expectedStart || s.end <= s.start) {
                throw new IllegalStateException("Gantt chart must start at 0 and have no gaps/overlaps (problem near t=" + s.start + ").");
            }
            expectedStart = s.end;
            if (s.isIdle()) continue;
            Job j = byPid.get(s.pid);
            if (j == null) throw new IllegalStateException("Unknown process P" + s.pid + " in Gantt chart.");
            if (s.start < j.arrival) {
                throw new IllegalStateException(j.label() + " was scheduled at t=" + s.start + " before it arrived (t=" + j.arrival + ").");
            }
            if (j.firstStart < 0) j.firstStart = s.start;
            j.completion = s.end;
            busy += s.end - s.start;
            ran.merge(s.pid, s.end - s.start, Integer::sum);
        }

        double sumW = 0, sumT = 0, sumR = 0;
        for (Job j : jobs) {
            int got = ran.getOrDefault(j.pid, 0);
            if (got != j.burst) {
                throw new IllegalStateException(j.label() + " received " + got + " time units but needs " + j.burst + ".");
            }
            j.turnaround = j.completion - j.arrival;
            j.waiting = j.turnaround - j.burst;
            j.response = j.firstStart - j.arrival;
            sumW += j.waiting;
            sumT += j.turnaround;
            sumR += j.response;
        }

        int total = slices.get(slices.size() - 1).end;
        int n = jobs.size();
        CpuResult r = new CpuResult();
        r.slices = slices;
        r.jobs = jobs;
        r.avgWaiting = sumW / n;
        r.avgTurnaround = sumT / n;
        r.avgResponse = sumR / n;
        r.totalTime = total;
        r.busyTime = busy;
        r.utilization = busy * 100.0 / total;
        r.throughput = (double) n / total;
        return r;
    }

    /** Joins back-to-back slices of the same process (e.g. RR re-dispatching the same job). */
    private static List<GanttSlice> merge(List<GanttSlice> raw) {
        List<GanttSlice> out = new ArrayList<>();
        for (GanttSlice s : raw) {
            if (!out.isEmpty()) {
                GanttSlice last = out.get(out.size() - 1);
                if (last.pid == s.pid && last.end == s.start) {
                    out.set(out.size() - 1, new GanttSlice(s.pid, last.start, s.end));
                    continue;
                }
            }
            out.add(s);
        }
        return out;
    }
}
