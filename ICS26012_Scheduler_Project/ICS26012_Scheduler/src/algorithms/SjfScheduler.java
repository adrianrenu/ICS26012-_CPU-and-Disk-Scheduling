package algorithms;

import core.CpuScheduler;
import java.util.ArrayList;
import java.util.List;
import model.GanttSlice;
import model.Job;

/**
 * Shortest Job First (non-preemptive).
 * Owner: <SJF OWNER NAME>
 *
 * Whenever the CPU becomes free, pick the arrived job with the smallest burst time.
 * Ties: earlier arrival first, then lower PID.  If nothing has arrived, the CPU idles
 * until the next arrival.
 */
public class SjfScheduler implements CpuScheduler {

    @Override public String getName() { return "Shortest Job First (SJF)"; }
    @Override public boolean isPreemptive() { return false; }
    @Override public boolean usesPriority() { return false; }
    @Override public boolean usesQuantum() { return false; }

    @Override
    public List<GanttSlice> schedule(List<Job> jobs, int quantum) {
        List<Job> pending = new ArrayList<>(jobs);
        List<GanttSlice> gantt = new ArrayList<>();
        int time = 0;

        while (!pending.isEmpty()) {
            Job next = null;
            for (Job j : pending) {
                if (j.arrival <= time && (next == null || isBetter(j, next))) {
                    next = j;
                }
            }

            if (next == null) {                       // nobody ready -> idle until next arrival
                int nextArrival = Integer.MAX_VALUE;
                for (Job j : pending) nextArrival = Math.min(nextArrival, j.arrival);
                gantt.add(new GanttSlice(GanttSlice.IDLE, time, nextArrival));
                time = nextArrival;
                continue;
            }

            gantt.add(new GanttSlice(next.pid, time, time + next.burst));
            time += next.burst;
            pending.remove(next);
        }
        return gantt;
    }

    /** Smaller burst wins; then earlier arrival; then lower PID. */
    private boolean isBetter(Job a, Job b) {
        if (a.burst != b.burst) return a.burst < b.burst;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid < b.pid;
    }
}
