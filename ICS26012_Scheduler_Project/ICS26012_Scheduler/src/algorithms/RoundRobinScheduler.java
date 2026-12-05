package algorithms;

import core.CpuScheduler;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import model.GanttSlice;
import model.Job;

/**
 * Round Robin (preemptive).
 * Owner: <RR OWNER NAME>
 *
 * Rules from the project sheet (4.3):
 *  - time starts at 0; idle CPU gets a GanttSlice(GanttSlice.IDLE, from, to)
 *  - if a new arrival and a preempted process enter the ready queue at the same
 *    instant, the NEW ARRIVAL is queued first
 *  - ties on arrival: earlier arrival, then lower PID
 *  - 'quantum' is the time slice (already validated as >= 1)
 * Sanity check (quantum 4): P1(0,8) P2(1,4) P3(2,9) P4(3,5) -> run order P1 P2 P3 P4 P1 P3 P4 P3
 */
public class RoundRobinScheduler implements CpuScheduler {

    @Override public String getName() { return "Round Robin (RR)"; }
    @Override public boolean isPreemptive() { return true; }
    @Override public boolean usesPriority() { return false; }
    @Override public boolean usesQuantum() { return true; }

    @Override
    public List<GanttSlice> schedule(List<Job> jobs, int quantum) {
        int n = jobs.size();

        // Put the jobs in the order they join the ready queue (insertion sort).
        Job[] order = new Job[n];
        for (int i = 0; i < n; i++) {
            Job job = jobs.get(i);
            int k = i - 1;
            while (k >= 0 && arrivesBefore(job, order[k])) {
                order[k + 1] = order[k];
                k--;
            }
            order[k + 1] = job;
        }

        int[] remaining = new int[n];                 // time each job still needs
        for (int i = 0; i < n; i++) remaining[i] = order[i].burst;

        Queue<Integer> ready = new LinkedList<>();    // indexes into order[]
        List<GanttSlice> gantt = new ArrayList<>();
        int time = 0;
        int next = 0;                                 // first job that has not arrived yet
        int finished = 0;

        while (finished < n) {
            next = addArrivals(order, next, time, ready);

            if (ready.isEmpty()) {                    // nobody ready -> idle until next arrival
                gantt.add(new GanttSlice(GanttSlice.IDLE, time, order[next].arrival));
                time = order[next].arrival;
                continue;
            }

            int i = ready.poll();
            int run = Math.min(quantum, remaining[i]);
            gantt.add(new GanttSlice(order[i].pid, time, time + run));
            time += run;
            remaining[i] -= run;

            // Jobs that arrived during this slice go in line before the job that was just cut off.
            next = addArrivals(order, next, time, ready);
            if (remaining[i] > 0) {
                ready.add(i);
            } else {
                finished++;
            }
        }
        return gantt;
    }

    /** Adds every job that has arrived by 'time' to the ready queue; returns the new 'next'. */
    private int addArrivals(Job[] order, int next, int time, Queue<Integer> ready) {
        while (next < order.length && order[next].arrival <= time) {
            ready.add(next);
            next++;
        }
        return next;
    }

    /** Earlier arrival goes first; on a tie, lower PID. */
    private boolean arrivesBefore(Job a, Job b) {
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid < b.pid;
    }
}
