package algorithms;

import core.CpuScheduler;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.GanttSlice;
import model.Job;

/**
 * Shortest Job First (non-preemptive).
 * Owner: Adrian Renu B. Carrillo
 *
 * Whenever the CPU is free, run the arrived job with the smallest burst time.
 * Ties: earlier arrival first, then lower PID. If nobody has arrived, the CPU
 * idles until the next arrival.
 */
public class SjfScheduler implements CpuScheduler {

    @Override public String getName() { return "Shortest Job First (SJF)"; }
    @Override public boolean isPreemptive() { return false; }
    @Override public boolean usesPriority() { return false; }
    @Override public boolean usesQuantum() { return false; }

    @Override
    public List<GanttSlice> schedule(List<Job> jobs, int quantum) {
        List<Job> waiting = new ArrayList<>(jobs);     // jobs that have not run yet
        List<GanttSlice> gantt = new ArrayList<>();    // the answer we build
        int time = 0;                                  // the clock

        while (!waiting.isEmpty()) {

            // Step 1: which waiting jobs have already arrived?
            List<Job> ready = new ArrayList<>();
            for (Job j : waiting) {
                if (j.arrival <= time) ready.add(j);
            }

            // Step 2: nobody has arrived -> CPU idles until the earliest arrival
            if (ready.isEmpty()) {
                int nextArrival = Integer.MAX_VALUE;
                for (Job j : waiting) nextArrival = Math.min(nextArrival, j.arrival);
                gantt.add(new GanttSlice(GanttSlice.IDLE, time, nextArrival));
                time = nextArrival;
                continue;
            }

            // Step 3: sort ready jobs by burst, then arrival, then PID; take the first
            ready.sort(Comparator.comparingInt((Job j) -> j.burst)
                                 .thenComparingInt(j -> j.arrival)
                                 .thenComparingInt(j -> j.pid));
            Job shortest = ready.get(0);

            // Step 4: run it to completion (non-preemptive), then remove it
            gantt.add(new GanttSlice(shortest.pid, time, time + shortest.burst));
            time += shortest.burst;
            waiting.remove(shortest);
        }
        return gantt;
    }
}
