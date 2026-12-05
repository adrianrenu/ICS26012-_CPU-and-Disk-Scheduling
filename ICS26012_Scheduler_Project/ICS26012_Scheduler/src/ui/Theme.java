package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;

/** Colours, fonts and small helpers shared by every screen, so the whole program looks the same. */
public final class Theme {
    private Theme() { }

    // ---- colours ----
    public static final Color BACKGROUND = new Color(0xF3F5F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xDDE3EC);
    public static final Color HEADER = new Color(0xF1F4F9);
    public static final Color STRIPE = new Color(0xF8FAFC);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_HOVER = new Color(0x1D4ED8);
    public static final Color PRIMARY_PRESSED = new Color(0x1E40AF);
    public static final Color PRIMARY_SOFT = new Color(0xE8F0FE);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color WARNING = new Color(0xEA580C);
    public static final int RADIUS = 14;
    public static final int FIELD_HEIGHT = 32;

    // ---- fonts ----
    private static final String FAMILY = pickFamily();
    public static final Font BASE = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SECTION = new Font(FAMILY, Font.BOLD, 14);
    public static final Font TITLE = new Font(FAMILY, Font.BOLD, 20);
    public static final Font STAT = new Font(FAMILY, Font.BOLD, 18);

    private static String pickFamily() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String wanted : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Arial"}) {
            if (installed.contains(wanted)) return wanted;
        }
        return Font.SANS_SERIF;
    }

    /** Call once at start-up, before any window is created. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Keep Java's default look and feel if the system one cannot be loaded.
        }
        FontUIResource font = new FontUIResource(BASE);
        UIDefaults defaults = UIManager.getLookAndFeelDefaults();
        for (Object key : new ArrayList<>(defaults.keySet())) {
            if (defaults.get(key) instanceof FontUIResource) UIManager.put(key, font);
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ToolTip.font", new FontUIResource(SMALL));
    }

    /** Turns on smooth edges and smooth text for custom drawing. */
    public static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ---- building blocks ----

    /** A see-through panel, for grouping things inside a card. */
    public static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Big title with a muted line under it, used at the top of every screen. */
    public static JComponent header(String title, String subtitle) {
        JPanel p = clear(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(title, TITLE, TEXT));
        p.add(Box.createVerticalStrut(2));
        p.add(label(subtitle, BASE, MUTED));
        return p;
    }

    /** The top bar of an algorithm screen: a Back button on the left, then the title block. */
    public static JComponent header(String title, String subtitle, JComponent leading) {
        JPanel holder = clear(new GridBagLayout()); // keeps the button centred against the two text lines
        holder.add(leading);
        JPanel bar = clear(new BorderLayout(18, 0));
        bar.add(holder, BorderLayout.WEST);
        bar.add(header(title, subtitle), BorderLayout.CENTER);
        return bar;
    }

    /** Title and subtitle centred on their own lines, used on the main menu. */
    public static JComponent centeredHeader(String title, String subtitle) {
        JPanel p = clear(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = label(title, TITLE, TEXT);
        JLabel s = label(subtitle, BASE, MUTED);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    /** The "Back to menu" button at the top left of every algorithm screen. */
    public static RoundedButton backButton(Runnable onBack) {
        RoundedButton b = new RoundedButton("\u2190  Back", RoundedButton.Kind.SECONDARY);
        b.setMnemonic('B');
        b.addActionListener(e -> onBack.run());
        return b;
    }

    /** A form field with its label above it. */
    public static JComponent labeled(String label, JComponent field) {
        JPanel p = clear(new BorderLayout(0, 5));
        p.add(label(label, BOLD, TEXT), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /** The Reset / Load Sample Data / Run row used by every algorithm screen. */
    public static JPanel actions(RoundedButton run, Runnable onRun, Runnable onSample, Runnable onReset) {
        RoundedButton sample = new RoundedButton("Load Sample Data", RoundedButton.Kind.SECONDARY);
        RoundedButton reset = new RoundedButton("Reset / Clear", RoundedButton.Kind.GHOST);
        run.addActionListener(e -> onRun.run());
        sample.addActionListener(e -> onSample.run());
        reset.addActionListener(e -> onReset.run());
        run.setMnemonic('R');
        sample.setMnemonic('L');
        reset.setMnemonic('C');
        JPanel row = clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.add(reset);
        row.add(sample);
        row.add(run);
        return row;
    }

    // ---- styling of standard Swing parts ----

    public static <T extends JTextField> T field(T f) {
        f.setFont(BASE);
        f.setForeground(TEXT);
        f.setBackground(SURFACE);
        f.setCaretColor(TEXT);
        f.setBorder(new RoundBorder());
        f.addFocusListener(new RepaintOnFocus(f));
        f.setPreferredSize(new Dimension(f.getPreferredSize().width, FIELD_HEIGHT));
        f.setMinimumSize(new Dimension(40, FIELD_HEIGHT));
        return f;
    }

    /** Sets the starting width of each table column, in the same order as the columns. */
    public static void columnWidths(JTable t, int... widths) {
        for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Readable table: taller rows, bold header, light stripes, centred values, no vertical lines. */
    public static JTable table(JTable t) {
        t.setFont(BASE);
        t.setForeground(TEXT);
        t.setBackground(SURFACE);
        t.setRowHeight(28);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(BORDER);
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setPreferredScrollableViewportSize(new Dimension(320, 90));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        t.setDefaultRenderer(Object.class, new CellRenderer());
        return t;
    }

    /** For input tables: one click starts typing, and leaving the cell keeps what was typed. */
    public static void editable(JTable t) {
        JTextField editor = new JTextField();
        editor.setFont(BASE);
        editor.setHorizontalAlignment(SwingConstants.CENTER);
        editor.setBorder(BorderFactory.createLineBorder(PRIMARY, 2));
        DefaultCellEditor cellEditor = new DefaultCellEditor(editor);
        cellEditor.setClickCountToStart(1);
        t.setDefaultEditor(Object.class, cellEditor);
        t.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        t.setSurrendersFocusOnKeystroke(true);
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(SURFACE);
        return sp;
    }

    // ---- small helper classes ----

    /** Rounded outline for input boxes; it turns blue while the box has the keyboard focus. */
    static final class RoundBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
            boolean focused = owner != null && SwingUtilities.isDescendingFrom(owner, c);
            g2.setColor(focused ? PRIMARY : BORDER);
            g2.setStroke(new BasicStroke(focused ? 2f : 1f));
            g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, 10, 10));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 9, 6, 9);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(6, 9, 6, 9);
            return insets;
        }
    }

    /** Repaints a component when focus moves in or out, so its outline colour updates. */
    private static final class RepaintOnFocus extends FocusAdapter {
        private final Component target;

        RepaintOnFocus(Component target) {
            this.target = target;
        }

        @Override public void focusGained(FocusEvent e) { target.repaint(); }
        @Override public void focusLost(FocusEvent e) { target.repaint(); }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(BOLD);
            setForeground(TEXT);
            setBackground(HEADER);
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    BorderFactory.createEmptyBorder(6, 4, 6, 4)));
            return this;
        }
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!selected) {
                setBackground(row % 2 == 0 ? SURFACE : STRIPE);
                setForeground(TEXT);
            }
            return this;
        }
    }
}
