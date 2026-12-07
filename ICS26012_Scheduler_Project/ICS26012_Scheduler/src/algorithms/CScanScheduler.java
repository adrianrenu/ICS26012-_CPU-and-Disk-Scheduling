package algorithms;

import core.DiskScheduler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Direction;

/**
 * C-SCAN (Circular SCAN) disk scheduling.
 * Made by: Renz Andrew G. Gurango
 *
 * How it works:
 *  1. Split the requests into the ones in front of the head and the ones behind it.
 *  2. Sort both lists in the direction the head is moving.
 *  3. Serve the ones in front, then go all the way to the end of the disk.
 *  4. If some requests are behind, jump to the other end of the disk and serve them,
 *     still moving in the same direction.
 *
 * This method only returns the path of the head (every cylinder it visits, in order).
 * DiskMetrics adds up the distances to get the total and the average.
 *
 * Example: requests 98 183 37 122 14 124 65 67, head 53, disk 0 to 199, going up
 *   path = 53 65 67 98 122 124 183 199 0 14 37, total = 382
 */
public class CScanScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "C-SCAN";
    }

    @Override
    public boolean usesDirection() {
        return true;
    }

    @Override
    public List<Integer> schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        boolean goingUp = (direction == Direction.TOWARD_MAX);
        int lastCylinder = diskSize - 1;

        // The end the head travels to, and the end it jumps to.
        int end;
        int otherEnd;
        if (goingUp) {
            end = lastCylinder;
            otherEnd = 0;
        } else {
            end = 0;
            otherEnd = lastCylinder;
        }

        // Step 1: split the requests.
        // front  = requests the head will pass on its way to the end.
        // behind = requests the head already passed. They wait for the jump.
        // A request exactly at the head goes in front, so it is served right away.
        List<Integer> front = new ArrayList<Integer>();
        List<Integer> behind = new ArrayList<Integer>();

        for (int i = 0; i < requests.size(); i++) {
            int request = requests.get(i);
            if (goingUp) {
                if (request >= head) {
                    front.add(request);
                } else {
                    behind.add(request);
                }
            } else {
                if (request <= head) {
                    front.add(request);
                } else {
                    behind.add(request);
                }
            }
        }

        // Step 2: sort both lists in the direction the head moves.
        // Going up: smallest to biggest. Going down: biggest to smallest.
        Collections.sort(front);
        Collections.sort(behind);
        if (!goingUp) {
            Collections.reverse(front);
            Collections.reverse(behind);
        }

        // Step 3: start at the head, serve the front requests, then go to the end.
        List<Integer> path = new ArrayList<Integer>();
        path.add(head);
        int current = head;

        for (int i = 0; i < front.size(); i++) {
            path.add(front.get(i));
            current = front.get(i);
        }

        // Always go to the end of the disk, unless the head is already there.
        if (current != end) {
            path.add(end);
        }

        // Step 4: if requests are left behind, jump to the other end and serve them.
        // If a request is right on the other end, the jump already reaches it,
        // so the other end is not added twice.
        if (behind.size() > 0) {
            if (behind.get(0) != otherEnd) {
                path.add(otherEnd);
            }
            for (int i = 0; i < behind.size(); i++) {
                path.add(behind.get(i));
            }
        }

        return path;
    }
}
