package algorithms;

import core.DiskScheduler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Direction;

/**
 * LOOK disk scheduling.
 * Owner: <LOOK OWNER NAME>
 *
 * Returns the head PATH (see core.DiskScheduler): first element = initial head,
 * then every position visited.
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
        boolean up = (direction == Direction.TOWARD_MAX);

        // Requests on the way (served first) and requests behind the head (served after
        // reversing). A request exactly at the head is served first, before any movement.
        List<Integer> ahead = new ArrayList<>();
        List<Integer> behind = new ArrayList<>();
        for (int r : requests) {
            if (up ? r >= head : r <= head) {
                ahead.add(r);
            } else {
                behind.add(r);
            }
        }

        // Going up: ahead ascending, then behind descending (the head comes back down).
        // Going down: the opposite. Duplicates end up side by side.
        if (up) {
            Collections.sort(ahead);
            behind.sort(Collections.reverseOrder());
        } else {
            ahead.sort(Collections.reverseOrder());
            Collections.sort(behind);
        }

        List<Integer> path = new ArrayList<>();
        path.add(head);
        path.addAll(ahead);   // stops at the last request, never at the disk's end
        path.addAll(behind);
        return path;
    }
}
