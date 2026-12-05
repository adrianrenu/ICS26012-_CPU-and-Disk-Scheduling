package ui;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** A white box with rounded corners and an optional title, used to group each part of a screen. */
public class Card extends JPanel {

    /** title may be null; body is placed in the middle of the card. */
    public Card(String title, JComponent body) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        if (title != null) add(Theme.label(title, Theme.SECTION, Theme.TEXT), BorderLayout.NORTH);
        if (body != null) add(body, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        RoundRectangle2D shape = new RoundRectangle2D.Float(
                0.5f, 0.5f, getWidth() - 1, getHeight() - 1, Theme.RADIUS, Theme.RADIUS);
        g2.setColor(Theme.SURFACE);
        g2.fill(shape);
        g2.setColor(Theme.BORDER);
        g2.draw(shape);
        g2.dispose();
    }
}
