package ui;

import java.awt.*;
import java.util.List;
import javax.swing.JPanel;

/** Plots the head path: cylinder on the x-axis, step number going downward. */
public class SeekGraphPanel extends JPanel {
    private List<Integer> path;
    private int diskSize = 200;

    public SeekGraphPanel() {
        setPreferredSize(new Dimension(800, 300));
    }

    public void setPath(List<Integer> path, int diskSize) {
        this.path = path;
        this.diskSize = diskSize;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (path == null || path.size() < 2) return;
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int m = 40, w = getWidth() - 2 * m, h = getHeight() - 2 * m;
        int steps = path.size() - 1;

        g.setColor(Color.GRAY);
        g.drawLine(m, m - 10, m + w, m - 10);
        g.drawString("0", m - 3, m - 15);
        String last = String.valueOf(diskSize - 1);
        g.drawString(last, m + w - g.getFontMetrics().stringWidth(last) + 3, m - 15);

        int[] xs = new int[path.size()], ys = new int[path.size()];
        for (int i = 0; i < path.size(); i++) {
            xs[i] = m + (int) Math.round(path.get(i) * (double) w / Math.max(1, diskSize - 1));
            ys[i] = m + (int) Math.round(i * (double) h / steps);
        }
        g.setColor(new Color(0x1d4ed8));
        g.setStroke(new BasicStroke(1.8f));
        for (int i = 1; i < path.size(); i++) g.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i]);
        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < path.size(); i++) {
            g.setColor(i == 0 ? new Color(0x16a34a) : new Color(0xdc2626));
            g.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(path.get(i)), xs[i] + 6, ys[i] - 4);
        }
    }
}
