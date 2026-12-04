package model;

import java.util.List;

public class DiskResult {
    public List<Integer> path;          // every position the head visits, starting at the initial head
    public List<DiskStep> steps;
    public List<Integer> serviceOrder;  // requests only, in the order they were serviced
    public int totalMovement;
    public double averageSeek;          // totalMovement / number of requests
}
