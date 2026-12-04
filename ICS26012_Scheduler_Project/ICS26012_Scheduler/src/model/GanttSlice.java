package model;

/** One block of the Gantt chart. pid == -1 means the CPU was idle. */
public class GanttSlice {
    public static final int IDLE = -1;
    public final int pid;
    public final int start;
    public final int end;

    public GanttSlice(int pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public boolean isIdle() {
        return pid == IDLE;
    }
}
