package core;

import java.util.List;
import model.GanttSlice;
import model.Job;

/**
 * Contract every CPU algorithm must follow.
 *
 * schedule() receives private copies of the jobs and returns the Gantt chart as a
 * list of slices IN TIME ORDER, starting at time 0 with no gaps. If the CPU is idle,
 * add an idle slice: new GanttSlice(GanttSlice.IDLE, from, to).
 * Do NOT compute waiting/turnaround/etc. - core.CpuMetrics does that for everybody,
 * so every module reports identical formulas.
 */
public interface CpuScheduler {
    String getName();
    boolean isPreemptive();
    boolean usesPriority();
    boolean usesQuantum();
    List<GanttSlice> schedule(List<Job> jobs, int quantum);
}
