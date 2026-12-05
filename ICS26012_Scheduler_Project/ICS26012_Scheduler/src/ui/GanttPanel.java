package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.JPanel;
import model.GanttSlice;

/** Draws a Gantt chart on a time scale (idle time shown in grey). */
public class GanttPanel extends JPanel {
    // MIN_UNIT = narrowest width of one time unit; below that the chart scrolls sideways.
    private static final int MIN_UNIT = 16, LEFT = 16, TOP = 10, BAR_H = 34, HEIGHT = TOP + BAR_H + 30;
    private static final Color IDLE = new Color(0xEEF1F5);
    private static final Color[] COLORS = {
        new Color(0x93C5FD), new Color(0xFCD34D), new Color(0x86EFAC), new Color(0xFCA5A5),
        new Color(0xC4B5FD), new Color(0xF9A8D4), new Color(0x67E8F9), new Color(0xFDBA74),
        new Color(0xA5B4FC), new Color(0xBEF264)
    };
    private List<GanttSlice> slices;

    public GanttPanel() {
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(400, HEIGHT));
    }

    public void setSlices(List<GanttSlice> slices) {
        this.slices = slices;
        setPreferredSize(new Dimension(LEFT * 2 + endTime() * MIN_UNIT, HEIGHT));
        revalidate();
        repaint();
    }

    private int endTime() {
        return slices == null || slices.isEmpty() ? 0 : slices.get(slices.size() - 1).end;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        if (slices == null || slices.isEmpty()) {
            g.dispose();
            return;
        }

        // Stretch the time scale so the whole chart fills the available width.
        double unit = Math.max(MIN_UNIT, (getWidth() - 2.0 * LEFT) / endTime());
        int lastLabelEnd = Integer.MIN_VALUE;
        for (GanttSlice s : slices) {
            int x = LEFT + (int) Math.round(s.start * unit);
            int w = LEFT + (int) Math.round(s.end * unit) - x;
            RoundRectangle2D bar = new RoundRectangle2D.Float(x + 1, TOP, w - 2, BAR_H, 10, 10);
            g.setColor(s.isIdle() ? IDLE : COLORS[Math.floorMod(s.pid - 1, COLORS.length)]);
            g.fill(bar);
            if (s.isIdle()) {
                g.setColor(Theme.BORDER);
                g.draw(bar);
            }

            String label = s.isIdle() ? "Idle" : "P" + s.pid;
            g.setFont(Theme.BOLD);
            FontMetrics fm = g.getFontMetrics();
            if (fm.stringWidth(label) <= w - 4) { // only if the label fits inside the bar
                g.setColor(s.isIdle() ? Theme.MUTED : Theme.TEXT);
                g.drawString(label, x + (w - fm.stringWidth(label)) / 2,
                        TOP + (BAR_H + fm.getAscent() - fm.getDescent()) / 2);
            }
            lastLabelEnd = drawTime(g, s.start, x, lastLabelEnd);
        }
        drawTime(g, endTime(), LEFT + (int) Math.round(endTime() * unit), Integer.MIN_VALUE);
        g.dispose();
    }

    /** Draws a tick and the time under the bar; skips the number if it would overlap the last one. */
    private int drawTime(Graphics2D g, int time, int x, int lastLabelEnd) {
        g.setFont(Theme.SMALL);
        g.setColor(Theme.MUTED);
        g.drawLine(x, TOP + BAR_H + 3, x, TOP + BAR_H + 7);
        String t = String.valueOf(time);
        int left = x - g.getFontMetrics().stringWidth(t) / 2;
        if (left <= lastLabelEnd + 2) return lastLabelEnd;
        g.drawString(t, left, TOP + BAR_H + 22);
        return left + g.getFontMetrics().stringWidth(t);
    }
}
