package model;

public class DiskStep {
    public final int from, to, distance;
    public final boolean served;   // true if a request was serviced at 'to'

    public DiskStep(int from, int to, boolean served) {
        this.from = from;
        this.to = to;
        this.distance = Math.abs(to - from);
        this.served = served;
    }
}
