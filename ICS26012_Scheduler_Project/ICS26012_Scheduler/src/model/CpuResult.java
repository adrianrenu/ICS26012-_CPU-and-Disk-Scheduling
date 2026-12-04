package model;

import java.util.List;

public class CpuResult {
    public List<GanttSlice> slices;
    public List<Job> jobs;            // with completion/turnaround/waiting/response filled in
    public double avgWaiting, avgTurnaround, avgResponse;
    public double utilization;        // percent
    public double throughput;         // processes per time unit
    public int totalTime, busyTime;
}
