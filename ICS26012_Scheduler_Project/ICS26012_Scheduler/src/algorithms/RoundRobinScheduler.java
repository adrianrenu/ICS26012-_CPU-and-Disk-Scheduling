package algorithms;

import core.CpuScheduler;
import java.util.List;
import model.GanttSlice;
import model.Job;

/**
 * Round Robin (preemptive).
 * Owner: <RR OWNER NAME>
 *
 * TODO - replace the body of schedule(). Rules from the project sheet (4.3):
 *  - time starts at 0; idle CPU gets a GanttSlice(GanttSlice.IDLE, from, to)
 *  - if a new arrival and a preempted process enter the ready queue at the same
 *    instant, the NEW ARRIVAL is queued first
 *  - ties on arrival: earlier arrival, then lower PID
 *  - 'quantum' is the time slice (already validated as >= 1)
 * Do not compute waiting/turnaround - core.CpuMetrics does it for you.
 * Sanity check (quantum 4): P1(0,8) P2(1,4) P3(2,9) P4(3,5) -> run order P1 P2 P3 P4 P1 P3 P4 P3
 */
public class RoundRobinScheduler implements CpuScheduler {

    @Override public String getName() { return "Round Robin (RR)"; }
    @Override public boolean isPreemptive() { return true; }
    @Override public boolean usesPriority() { return false; }
    @Override public boolean usesQuantum() { return true; }

    @Override
    public List<GanttSlice> schedule(List<Job> jobs, int quantum) {
        throw new UnsupportedOperationException("Round Robin is not implemented yet.");
    }
}
