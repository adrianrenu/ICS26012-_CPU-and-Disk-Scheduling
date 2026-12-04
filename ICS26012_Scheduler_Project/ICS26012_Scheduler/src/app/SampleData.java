package app;

import model.Direction;

/**
 * Sample data behind the "Load Sample Data" buttons.
 * TODO (Testing Lead): replace with the facilitator's practice problem sets
 * (at least 10 processes / 20 requests recommended for testing).
 */
public final class SampleData {
    private SampleData() { }

    /** {pid, arrival, burst, priority} */
    public static final int[][] CPU = {
        {1, 0, 8, 3},
        {2, 1, 4, 1},
        {3, 2, 9, 4},
        {4, 3, 5, 2}
    };
    public static final int CPU_QUANTUM = 4;

    public static final int[] DISK_REQUESTS = {98, 183, 37, 122, 14, 124, 65, 67};
    public static final int DISK_HEAD = 53;
    public static final int DISK_SIZE = 200;
    public static final Direction DISK_DIRECTION = Direction.TOWARD_MAX;
}
