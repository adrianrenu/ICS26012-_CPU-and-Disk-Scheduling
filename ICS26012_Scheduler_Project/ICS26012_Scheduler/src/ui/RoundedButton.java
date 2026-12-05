package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/** A flat button with rounded corners, a hover colour and a visible keyboard-focus ring. */
public class RoundedButton extends JButton {

    /** PRIMARY = the main action (blue), SECONDARY = outlined, GHOST = text only until hovered. */
    public enum Kind { PRIMARY, SECONDARY, GHOST }

    private static final Color FOCUS_RING = new Color(37, 99, 235, 110);
    private static final Color GHOST_HOVER = new Color(0xEEF1F6);
    private static final Color SECONDARY_PRESSED = new Color(0xDCE6FB);
    private static final Color DISABLED = new Color(0xE5E7EB);

    private final Kind kind;

    public RoundedButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.BOLD);
        setForeground(kind == Kind.PRIMARY ? Color.WHITE : Theme.TEXT);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** At least as tall as an input box, so buttons and boxes line up. */
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, Theme.FIELD_HEIGHT));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        ButtonModel m = getModel();
        Color fill = null;
        Color outline = null;

        if (!isEnabled()) {
            fill = DISABLED;
        } else if (kind == Kind.PRIMARY) {
            fill = m.isPressed() ? Theme.PRIMARY_PRESSED : m.isRollover() ? Theme.PRIMARY_HOVER : Theme.PRIMARY;
        } else if (kind == Kind.SECONDARY) {
            fill = m.isPressed() ? SECONDARY_PRESSED : m.isRollover() ? Theme.PRIMARY_SOFT : Theme.SURFACE;
            outline = m.isRollover() ? Theme.PRIMARY : Theme.BORDER;
        } else if (m.isRollover() || m.isPressed()) {
            fill = GHOST_HOVER;
        }

        float w = getWidth() - 1, h = getHeight() - 1;
        if (fill != null) {
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, w + 1, h + 1, Theme.RADIUS, Theme.RADIUS));
        }
        if (outline != null) {
            g2.setColor(outline);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w, h, Theme.RADIUS, Theme.RADIUS));
        }
        if (isFocusOwner()) {
            g2.setColor(FOCUS_RING);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 2, h - 2, Theme.RADIUS, Theme.RADIUS));
        }
        g2.dispose();
        super.paintComponent(g); // draws the text on top
    }
}
