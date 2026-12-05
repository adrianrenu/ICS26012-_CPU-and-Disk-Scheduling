package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import model.DiskResult;
import model.DiskStep;

/** Plots the head path: cylinder on the x-axis, step number going downward. */
public class SeekGraphPanel extends JPanel {
    private static final int LEFT = 24, RIGHT = 44, TOP = 46, BOTTOM = 40, DOT = 6;
    private static final Color GRID = new Color(0xEDF0F5);
    private static final Stroke LINE = new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final Stroke DASHED = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
            10f, new float[]{7f, 6f}, 0f);

    private List<Integer> path;
    private List<DiskStep> steps;
    private int diskSize = 200;

    public SeekGraphPanel() {
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(380, 220));
    }

    /** Pass null to clear the graph. */
    public void setResult(DiskResult result, int diskSize) {
        this.path = result == null ? null : result.path;
        this.steps = result == null ? null : result.steps;
        this.diskSize = diskSize;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        if (path == null || path.size() < 2) {
            g.dispose();
            return;
        }
        int lastCylinder = diskSize - 1;
        int w = getWidth() - LEFT - RIGHT;
        int h = getHeight() - TOP - BOTTOM;
        int n = path.size() - 1;
        int[] xs = new int[path.size()];
        int[] ys = new int[path.size()];
        for (int i = 0; i < path.size(); i++) {
            xs[i] = LEFT + (int) Math.round(path.get(i) * (double) w / Math.max(1, lastCylinder));
            ys[i] = TOP + (int) Math.round(i * (double) h / n);
        }

        // Cylinder scale across the top, with faint guide lines going down.
        g.setFont(Theme.SMALL);
        FontMetrics fm = g.getFontMetrics();
        for (int k = 0; k <= 4; k++) {
            int cyl = (int) Math.round(lastCylinder * k / 4.0);
            int x = LEFT + (int) Math.round(cyl * (double) w / Math.max(1, lastCylinder));
            g.setColor(GRID);
            g.drawLine(x, TOP - 6, x, TOP + h);
            g.setColor(Theme.MUTED);
            String t = String.valueOf(cyl);
            g.drawString(t, x - fm.stringWidth(t) / 2, TOP - 12);
        }

        // Path segments; the C-SCAN style jump from one end of the disk to the other is dashed.
        boolean anyJump = false;
        boolean anyStop = false; // a point that is not a request, e.g. the end of the disk
        for (int i = 1; i < path.size(); i++) {
            boolean jump = isJump(path.get(i - 1), path.get(i), lastCylinder) && !steps.get(i - 1).served;
            anyJump |= jump;
            anyStop |= !steps.get(i - 1).served;
            g.setStroke(jump ? DASHED : LINE);
            g.setColor(jump ? Theme.WARNING : Theme.PRIMARY);
            g.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i]);
        }

        // Points: green = start, blue = request served, hollow = end of disk or jump target.
        g.setStroke(new BasicStroke(2f));
        for (int i = 0; i < path.size(); i++) {
            boolean served = i > 0 && steps.get(i - 1).served;
            Color fill = i == 0 ? Theme.SUCCESS : served ? Theme.PRIMARY : Theme.SURFACE;
            g.setColor(Theme.SURFACE);
            g.fillOval(xs[i] - DOT - 2, ys[i] - DOT - 2, 2 * DOT + 4, 2 * DOT + 4);
            g.setColor(fill);
            g.fillOval(xs[i] - DOT, ys[i] - DOT, 2 * DOT, 2 * DOT);
            if (i > 0 && !served) {
                g.setColor(Theme.MUTED);
                g.drawOval(xs[i] - DOT, ys[i] - DOT, 2 * DOT, 2 * DOT);
            }
        }
        // Cylinder numbers, drawn last so nothing covers them. Each goes right of its dot, or left
        // if that would cover a number already drawn (rows sit close together in a small window).
        List<Rectangle> placed = new ArrayList<>();
        for (int i = 0; i < path.size(); i++) {
            String t = String.valueOf(path.get(i));
            int tw = fm.stringWidth(t);
            int ty = ys[i] + fm.getAscent() / 2 - 1;
            int right = xs[i] + DOT + 6;
            int left = xs[i] - DOT - 6 - tw;
            boolean rightFits = right + tw < getWidth() - 4;
            Rectangle box = patch(rightFits ? right : left, ty, tw, fm);
            if (overlaps(box, placed)) {
                Rectangle other = patch(rightFits ? left : right, ty, tw, fm);
                if (other.x >= 0 && other.x + other.width <= getWidth() && !overlaps(other, placed)) box = other;
            }
            placed.add(box);
            g.setColor(Theme.SURFACE); // white patch so lines never run through the number
            g.fillRoundRect(box.x, box.y, box.width, box.height, 6, 6);
            g.setColor(Theme.TEXT);
            g.drawString(t, box.x + 3, ty);
        }
        drawLegend(g, getHeight() - 14, anyStop, anyJump);
        g.dispose();
    }

    /** The white patch behind a number whose text starts at x on baseline y. */
    private static Rectangle patch(int x, int y, int textWidth, FontMetrics fm) {
        return new Rectangle(x - 3, y - fm.getAscent(), textWidth + 6, fm.getAscent() + 3);
    }

    private static boolean overlaps(Rectangle box, List<Rectangle> placed) {
        for (Rectangle r : placed) {
            if (r.intersects(box)) return true;
        }
        return false;
    }

    private boolean isJump(int from, int to, int lastCylinder) {
        return (from == 0 && to == lastCylinder) || (from == lastCylinder && to == 0);
    }

    /** Lists only the symbols that appear on this graph. */
    private void drawLegend(Graphics2D g, int y, boolean showStop, boolean showJump) {
        FontMetrics fm = g.getFontMetrics();
        int x = LEFT;
        x = legendDot(g, x, y, Theme.SUCCESS, false, "Start", fm);
        x = legendDot(g, x, y, Theme.PRIMARY, false, "Request served", fm);
        if (showStop) x = legendDot(g, x, y, Theme.SURFACE, true, "End of disk / jump", fm);
        if (!showJump) return;
        g.setStroke(DASHED);
        g.setColor(Theme.WARNING);
        g.drawLine(x, y - 4, x + 22, y - 4);
        g.setColor(Theme.MUTED);
        g.drawString("Jump", x + 28, y);
    }

    private int legendDot(Graphics2D g, int x, int y, Color fill, boolean outlined, String text, FontMetrics fm) {
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(fill);
        g.fillOval(x, y - 9, 10, 10);
        if (outlined) {
            g.setColor(Theme.MUTED);
            g.drawOval(x, y - 9, 10, 10);
        }
        g.setColor(Theme.MUTED);
        g.drawString(text, x + 15, y);
        return x + 15 + fm.stringWidth(text) + 20;
    }
}
