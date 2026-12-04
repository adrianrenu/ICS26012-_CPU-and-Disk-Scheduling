package algorithms;

import core.DiskScheduler;
import java.util.List;
import model.Direction;

/**
 * LOOK disk scheduling.
 * Owner: <LOOK OWNER NAME>
 *
 * TODO - replace the body of schedule(). Return the head PATH (see core.DiskScheduler):
 * first element = initial head, then every position visited.
 *  - LOOK goes only as far as the LAST PENDING REQUEST in the current direction,
 *    then reverses (it does NOT go to the physical end of the disk).
 *  - Duplicate requests are served consecutively (same cylinder twice in the path).
 * Sanity check: requests 98 183 37 122 14 124 65 67, head 53, N=200, direction UP
 *   -> path 53 65 67 98 122 124 183 37 14, total movement = 299.
 */
public class LookScheduler implements DiskScheduler {

    @Override public String getName() { return "LOOK"; }
    @Override public boolean usesDirection() { return true; }

    @Override
    public List<Integer> schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        throw new UnsupportedOperationException("LOOK is not implemented yet.");
    }
}
