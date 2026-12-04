package app;

import algorithms.*;
import core.CpuScheduler;
import core.DiskScheduler;
import java.util.Arrays;
import java.util.List;

/**
 * The ONLY place that lists the algorithms. Already contains all four classes,
 * so nobody needs to edit this file - just fill in your own algorithm class.
 * (If the facilitator assigns a different set, the Leader edits these two lists.)
 */
public final class AlgorithmRegistry {
    private AlgorithmRegistry() { }

    public static List<CpuScheduler> cpu() {
        return Arrays.<CpuScheduler>asList(new SjfScheduler(), new RoundRobinScheduler());
    }

    public static List<DiskScheduler> disk() {
        return Arrays.<DiskScheduler>asList(new LookScheduler(), new CScanScheduler());
    }
}
