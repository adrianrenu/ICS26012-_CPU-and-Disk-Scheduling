package algorithms;

import core.CpuScheduler;
import java.util.ArrayList;
import java.util.Arrays;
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

        int[] remaining = new int[n];
        for (int i = 0; i < n; i++) {
            remaining[i] = jobs.get(i).burst;
        }

        Queue<Integer> readyQueue = new LinkedList<>();
        List<GanttSlice> gantt = new ArrayList<>();

        int time = 0;
        int completed = 0;

        // Sort processes according to arrival time (same arrival: lower PID first)
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> {
            if (jobs.get(a).arrival != jobs.get(b).arrival) {
                return Integer.compare(jobs.get(a).arrival, jobs.get(b).arrival);
            }
            return Integer.compare(jobs.get(a).pid, jobs.get(b).pid);
        });

        int next = 0;

        while (completed < n) {

            // Add arrived processes to queue
            next = addArrived(jobs, order, next, time, readyQueue);

            // If queue is empty, CPU is idle until the next arrival
            if (readyQueue.isEmpty()) {
                int nextArrival = jobs.get(order[next]).arrival;
                gantt.add(new GanttSlice(GanttSlice.IDLE, time, nextArrival));
                time = nextArrival;
                continue;
            }

            // Get first process in queue
            int current = readyQueue.poll();

            // Execute process for one quantum, or less if it finishes
            int execute = Math.min(quantum, remaining[current]);
            gantt.add(new GanttSlice(jobs.get(current).pid, time, time + execute));
            time += execute;
            remaining[current] -= execute;

            // Add newly arrived processes during execution (they go before the preempted one)
            next = addArrived(jobs, order, next, time, readyQueue);

            if (remaining[current] == 0) {
                completed++;
            } else {
                readyQueue.add(current);
            }
        }
        return gantt;
    }

    /** Adds every process that has arrived by 'time' to the ready queue; returns the new 'next'. */
    private int addArrived(List<Job> jobs, Integer[] order, int next, int time, Queue<Integer> readyQueue) {
        while (next < order.length && jobs.get(order[next]).arrival <= time) {
            readyQueue.add(order[next]);
            next++;
        }
        return next;
    }
}
