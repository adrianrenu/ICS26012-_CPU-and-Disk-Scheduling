package algorithms;

import core.DiskScheduler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Direction;

/**
 * C-SCAN (Circular SCAN) disk scheduling.
 * Owner: Renz Andrew G. Gurango
 *
 * The head sweeps in ONE direction only, serving requests as it passes them.
 * It travels to the physical end of the disk (diskSize-1 going up, 0 going down),
 * jumps to the opposite end, and keeps sweeping in the same direction.
 * The jump counts as head movement and is part of the path (convention 4.3).
 *
 * Returns the head PATH (see core.DiskScheduler); core.DiskMetrics computes the totals.
 * Sanity check: requests 98 183 37 122 14 124 65 67, head 53, N=200, direction UP
 *   -> path 53 65 67 98 122 124 183 199 0 14 37, total movement = 382.
 */
public class CScanScheduler implements DiskScheduler {

    /**
     * If no requests are left behind the head after the first sweep, does the head
     * still travel to the end of the disk? false = stop at the last request.
     * Set to true if the facilitator's answer key shows the trip to the end.
     */
    private static final boolean ALWAYS_GO_TO_END = false;

    @Override public String getName() { return "C-SCAN"; }
    @Override public boolean usesDirection() { return true; }

    @Override
    public List<Integer> schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        boolean up = (direction == Direction.TOWARD_MAX);
        int edge = up ? diskSize - 1 : 0;        // the end the head travels to
        int otherEdge = up ? 0 : diskSize - 1;   // the end it jumps to

        // Split the requests: the ones on the way (first sweep) and the ones behind
        // the head (served after the jump). A request exactly at the head goes first.
        List<Integer> firstSweep = new ArrayList<>();
        List<Integer> secondSweep = new ArrayList<>();
        for (int r : requests) {
            if (up ? r >= head : r <= head) {
                firstSweep.add(r);
            } else {
                secondSweep.add(r);
            }
        }

        // Both sweeps move the same way, so both are sorted the same way.
        // Duplicates end up side by side and are served one after another (0 movement).
        if (up) {
            Collections.sort(firstSweep);
            Collections.sort(secondSweep);
        } else {
            firstSweep.sort(Collections.reverseOrder());
            secondSweep.sort(Collections.reverseOrder());
        }

        List<Integer> path = new ArrayList<>();
        path.add(head);
        // A request at the head shows up as the head repeated, which DiskMetrics expects.
        path.addAll(firstSweep);

        boolean needJump = !secondSweep.isEmpty();
        int current = path.get(path.size() - 1);

        // Travel to the physical end of the disk (skip if already there).
        if ((needJump || ALWAYS_GO_TO_END) && current != edge) {
            path.add(edge);
        }

        // Jump to the other end, then keep sweeping the same way.
        // If a request sits right on that end, the jump itself serves it.
        if (needJump) {
            if (secondSweep.get(0) != otherEdge) {
                path.add(otherEdge);
            }
            path.addAll(secondSweep);
        }
        return path;
    }
}
