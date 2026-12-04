package core;

import java.util.List;
import model.Direction;

/**
 * Contract every disk algorithm must follow.
 *
 * schedule() returns the PATH of the head: a list whose first element is the initial
 * head position, followed by every position the head moves to, in order.
 *  - Include end-of-disk stops (0 or diskSize-1) when the algorithm goes there (C-SCAN/SCAN).
 *  - Include the jump of C-SCAN/C-LOOK as a normal step (it counts as head movement).
 *  - A duplicate request appears as the same cylinder twice in a row (zero movement).
 * Total movement, average seek and the service order are computed by core.DiskMetrics.
 */
public interface DiskScheduler {
    String getName();
    boolean usesDirection();
    List<Integer> schedule(List<Integer> requests, int head, int diskSize, Direction direction);
}
