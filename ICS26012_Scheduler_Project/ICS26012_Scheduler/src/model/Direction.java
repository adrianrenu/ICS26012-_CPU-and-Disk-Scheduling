package model;

public enum Direction {
    TOWARD_ZERO("Towards cylinder 0 (down)"),
    TOWARD_MAX("Towards last cylinder (up)");

    private final String text;
    Direction(String text) { this.text = text; }
    @Override public String toString() { return text; }
}
