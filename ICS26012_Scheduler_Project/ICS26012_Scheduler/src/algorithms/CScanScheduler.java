package algorithms;

import core.DiskScheduler;
import java.util.List;
import model.Direction;

/**
 * C-SCAN disk scheduling.
 * Owner: <C-SCAN OWNER NAME>
 *
 * TODO - replace the body of schedule(). Return the head PATH (see core.DiskScheduler).
 *  - C-SCAN travels to the PHYSICAL END of the disk (cylinder diskSize-1 if going up,
 *    0 if going down), then JUMPS to the opposite end and continues in the same direction.
 *  - The jump IS counted in total head movement and must appear in the path.
 * Sanity check: requests 98 183 37 122 14 124 65 67, head 53, N=200, direction UP
 *   -> path 53 65 67 98 122 124 183 199 0 14 37, total movement = 382.
 */
public class CScanScheduler implements DiskScheduler {

    @Override public String getName() { return "C-SCAN"; }
    @Override public boolean usesDirection() { return true; }

    @Override
    public List<Integer> schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        throw new UnsupportedOperationException("C-SCAN is not implemented yet.");
    }
}
