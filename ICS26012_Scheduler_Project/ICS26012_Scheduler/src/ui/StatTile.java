package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A small card that shows one result in large text, e.g. "Average waiting time  7.75". */
public class StatTile extends Card {
    private static final String EMPTY = "\u2013";
    private final JLabel value = Theme.label(EMPTY, Theme.STAT, Theme.TEXT);

    public StatTile(String caption) {
        super(null, null);
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel title = Theme.label(caption, Theme.SMALL, Theme.MUTED);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        value.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel box = Theme.clear(null);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(Box.createVerticalGlue());
        box.add(title);
        box.add(Box.createVerticalStrut(2));
        box.add(value);
        box.add(Box.createVerticalGlue());
        add(box, BorderLayout.CENTER);
    }

    public void setValue(String text) {
        value.setText(text);
    }

    public void clear() {
        value.setText(EMPTY);
    }
}
