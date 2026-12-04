package model;

/** One process. Input fields are final; result fields are filled in by CpuMetrics. */
public class Job {
    public final int pid;
    public final int arrival;
    public final int burst;
    public final int priority;      // lower number = higher priority

    // results (do NOT set these inside your algorithm - CpuMetrics does it)
    public int firstStart = -1;
    public int completion;
    public int turnaround;
    public int waiting;
    public int response;

    public Job(int pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }

    /** Fresh copy with no results. */
    public Job copy() {
        return new Job(pid, arrival, burst, priority);
    }

    public String label() {
        return "P" + pid;
    }
}
