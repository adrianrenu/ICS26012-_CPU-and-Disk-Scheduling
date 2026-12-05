package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

/** A row of joined buttons where exactly one is chosen, e.g. "Toward 0 | Toward N-1". */
public class Segmented<T> extends JPanel {
    private static final Color HOVER = new Color(0xEEF1F6);
    private static final Color FOCUS_RING = new Color(37, 99, 235, 110);

    private final T[] values;
    private final Segment[] segments;

    /** labels[i] is the text shown for values[i]; the first value starts selected. */
    public Segmented(T[] values, String[] labels) {
        super(new GridLayout(1, values.length, 4, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        this.values = values;
        this.segments = new Segment[values.length];
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < values.length; i++) {
            segments[i] = new Segment(labels[i]);
            group.add(segments[i]);
            add(segments[i]);
        }
        segments[0].setSelected(true);
    }

    public T getSelected() {
        for (int i = 0; i < segments.length; i++) {
            if (segments[i].isSelected()) return values[i];
        }
        return values[0];
    }

    public void setSelected(T value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) segments[i].setSelected(true);
        }
    }

    /** As tall as an input box, and never squashed when the window is small. */
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(super.getPreferredSize().width, Theme.FIELD_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    /** The outer rounded box, drawn the same way as the input boxes so the form lines up. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        RoundRectangle2D box = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(Theme.SURFACE);
        g2.fill(box);
        g2.setColor(Theme.BORDER);
        g2.draw(box);
        g2.dispose();
    }

    private static final class Segment extends JToggleButton {
        Segment(String text) {
            super(text);
            setFont(Theme.BASE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addItemListener(e -> {
                setFont(isSelected() ? Theme.BOLD : Theme.BASE);
                setForeground(isSelected() ? Theme.PRIMARY : Theme.MUTED);
            });
            setForeground(Theme.MUTED);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.smooth(g2);
            RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 8, 8);
            if (isSelected()) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fill(shape);
                g2.setColor(Theme.PRIMARY);
                g2.draw(shape);
            } else if (getModel().isRollover()) {
                g2.setColor(HOVER);
                g2.fill(shape);
            }
            if (isFocusOwner()) {
                g2.setColor(FOCUS_RING);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, getWidth() - 3, getHeight() - 3, 8, 8));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
