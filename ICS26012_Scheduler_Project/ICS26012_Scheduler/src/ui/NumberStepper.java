package ui;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** A whole-number box with - and + buttons on each side; the value always stays between min and max. */
public class NumberStepper extends JPanel {
    private final int min;
    private final int max;
    private final JTextField field = Theme.field(new JTextField(3));
    private final RoundedButton minus = stepButton("\u2212");
    private final RoundedButton plus = stepButton("+");
    private int value;
    private IntConsumer onChange;

    public NumberStepper(int value, int min, int max) {
        super(new GridBagLayout());
        setOpaque(false);
        this.min = min;
        this.max = max;
        this.value = clamp(value);
        field.setText(String.valueOf(this.value));
        minus.setEnabled(this.value > min);
        plus.setEnabled(this.value < max);
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setPreferredSize(new Dimension(56, Theme.FIELD_HEIGHT));
        field.setMinimumSize(field.getPreferredSize()); // never squashed when the window is small

        minus.addActionListener(e -> setValue(getValue() - 1));
        plus.addActionListener(e -> setValue(getValue() + 1));
        field.addActionListener(e -> commit());
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { commit(); }
        });
        field.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP) setValue(getValue() + 1);
                if (e.getKeyCode() == KeyEvent.VK_DOWN) setValue(getValue() - 1);
            }
        });

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 0, 6);
        add(minus, c);
        add(field, c);
        c.insets = new Insets(0, 0, 0, 0);
        c.weightx = 1; // any spare width goes after the + button, so the stepper lines up with its label
        add(plus, c);
    }

    private static RoundedButton stepButton(String text) {
        RoundedButton b = new RoundedButton(text, RoundedButton.Kind.SECONDARY);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setFont(Theme.BOLD.deriveFont(16f));
        b.setPreferredSize(new Dimension(Theme.FIELD_HEIGHT, Theme.FIELD_HEIGHT));
        b.setMinimumSize(b.getPreferredSize());
        return b;
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    /** Called with the new value whenever it changes. */
    public void onChange(IntConsumer listener) {
        this.onChange = listener;
    }

    /** The current value; anything typed but not yet confirmed is taken in first. */
    public int getValue() {
        commit();
        return value;
    }

    public void setValue(int v) {
        int next = clamp(v);
        field.setText(String.valueOf(next));
        minus.setEnabled(next > min);
        plus.setEnabled(next < max);
        if (next != value) {
            value = next;
            if (onChange != null) onChange.accept(value);
        }
    }

    /** Reads the typed text; a bad entry goes back to the last good value. */
    private void commit() {
        try {
            setValue(Integer.parseInt(field.getText().trim()));
        } catch (NumberFormatException ex) {
            setValue(value);
        }
    }

    private int clamp(int v) {
        return Math.max(min, Math.min(max, v));
    }
}
