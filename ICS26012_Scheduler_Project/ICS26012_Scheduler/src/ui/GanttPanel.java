package ui;

import java.awt.*;
import java.util.List;
import javax.swing.JPanel;
import model.GanttSlice;

/** Draws a Gantt chart on a time scale (idle time shown in grey). */
public class GanttPanel extends JPanel {
    private static final int UNIT = 30, LEFT = 20, TOP = 15, BAR_H = 45;
    private static final Color[] COLORS = {
        new Color(0x8ecae6), new Color(0xffb703), new Color(0xb5e48c), new Color(0xf4a6a6),
        new Color(0xcdb4db), new Color(0xfdffb6), new Color(0xa0c4ff), new Color(0xffc6ff),
        new Color(0x9bf6ff), new Color(0xffd6a5)
    };
    private List<GanttSlice> slices;

    public void setSlices(List<GanttSlice> slices) {
        this.slices = slices;
        int total = slices == null || slices.isEmpty() ? 0 : slices.get(slices.size() - 1).end;
        setPreferredSize(new Dimension(LEFT * 2 + total * UNIT + 20, TOP + BAR_H + 40));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (slices == null || slices.isEmpty()) return;
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FontMetrics fm = g.getFontMetrics();

        for (GanttSlice s : slices) {
            int x = LEFT + s.start * UNIT;
            int w = (s.end - s.start) * UNIT;
            g.setColor(s.isIdle() ? new Color(0xdddddd) : COLORS[(s.pid - 1 + COLORS.length * 100) % COLORS.length]);
            g.fillRect(x, TOP, w, BAR_H);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(x, TOP, w, BAR_H);
            String label = s.isIdle() ? "Idle" : "P" + s.pid;
            g.drawString(label, x + (w - fm.stringWidth(label)) / 2, TOP + BAR_H / 2 + fm.getAscent() / 2 - 2);
            g.setColor(getForeground());
            g.drawString(String.valueOf(s.start), x - fm.stringWidth(String.valueOf(s.start)) / 2, TOP + BAR_H + 18);
        }
        GanttSlice last = slices.get(slices.size() - 1);
        String end = String.valueOf(last.end);
        g.drawString(end, LEFT + last.end * UNIT - fm.stringWidth(end) / 2, TOP + BAR_H + 18);
    }
}
