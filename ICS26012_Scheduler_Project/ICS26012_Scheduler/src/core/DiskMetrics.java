package core;

import java.util.ArrayList;
import java.util.List;
import model.DiskResult;
import model.DiskStep;

/** Shared head-movement calculations (sum of absolute differences, starting at the initial head). */
public final class DiskMetrics {
    private DiskMetrics() { }

    public static DiskResult compute(List<Integer> requests, int head, List<Integer> path) {
        if (path == null || path.isEmpty() || path.get(0) != head) {
            throw new IllegalStateException("The path must start at the initial head position (" + head + ").");
        }
        List<Integer> pending = new ArrayList<>(requests);
        List<DiskStep> steps = new ArrayList<>();
        List<Integer> order = new ArrayList<>();
        int total = 0;

        // A request sitting exactly at the starting head is served before any movement.
        // (Algorithms should list it as a repeated 'head' entry; handled by the loop below.)
        for (int i = 1; i < path.size(); i++) {
            int from = path.get(i - 1);
            int to = path.get(i);
            boolean served = pending.remove(Integer.valueOf(to));
            if (served) order.add(to);
            DiskStep st = new DiskStep(from, to, served);
            steps.add(st);
            total += st.distance;
        }
        if (!pending.isEmpty()) {
            throw new IllegalStateException("These requests were never serviced: " + pending);
        }

        DiskResult r = new DiskResult();
        r.path = new ArrayList<>(path);
        r.steps = steps;
        r.serviceOrder = order;
        r.totalMovement = total;
        r.averageSeek = requests.isEmpty() ? 0 : (double) total / requests.size();
        return r;
    }
}
