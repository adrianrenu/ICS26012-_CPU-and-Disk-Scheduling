package ui;

import app.SampleData;
import core.DiskMetrics;
import core.DiskScheduler;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import model.Direction;
import model.DiskResult;
import model.DiskStep;

/** One generic screen that works for ANY DiskScheduler. */
public class DiskPanel extends JPanel {
    private static final String NO_RESULT = "\u2013";

    private final DiskScheduler scheduler;
    private final JTextField requestsField = Theme.field(new JTextField(40));
    private final JTextField headField = Theme.field(new JTextField(5));
    private final JTextField sizeField = Theme.field(new JTextField("200", 5));
    private final Segmented<Direction> directionChoice = new Segmented<>(
            new Direction[]{Direction.TOWARD_ZERO, Direction.TOWARD_MAX},
            new String[]{"\u2193  Toward 0", "\u2191  Toward N-1"});
    private final DefaultTableModel outModel = new DefaultTableModel(
            new String[]{"Step", "From", "To", "Distance", "Served?"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final SeekGraphPanel graph = new SeekGraphPanel();
    private final RoundedButton runButton = new RoundedButton("Run", RoundedButton.Kind.PRIMARY);
    private final StatTile totalTile = new StatTile("Total head movement");
    private final StatTile averageTile = new StatTile("Average seek distance");
    private final StatTile servedTile = new StatTile("Requests served");
    private final JTextArea orderText = new JTextArea(NO_RESULT);

    /** onBack is run when the user presses "Back to menu". */
    public DiskPanel(DiskScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        add(Theme.header(scheduler.getName(),
                "Disk Scheduling",
                Theme.backButton(onBack)), BorderLayout.NORTH);

        JPanel body = Theme.clear(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.insets = new Insets(0, 0, 10, 0);
        body.add(new Card(null, buildForm()), g);
        g.gridy = 1;
        body.add(buildSummary(), g);

        g.gridy = 2;
        g.gridwidth = 1;
        g.weightx = 0.55;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 10);
        body.add(new Card("Head Movement", graph), g);
        g.gridx = 1;
        g.weightx = 0.45;
        g.insets = new Insets(0, 0, 0, 0);
        JTable steps = Theme.table(new JTable(outModel));
        Theme.columnWidths(steps, 50, 60, 60, 85, 130);
        body.add(new Card("Seek Steps", Theme.scroll(steps)), g);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = Theme.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 4;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        form.add(Theme.labeled("Request queue", requestsField), c);

        c.gridy = 1;
        c.gridwidth = 1;
        c.weightx = 0;
        c.anchor = GridBagConstraints.NORTHWEST; // keeps the three labels on one line
        c.insets = new Insets(12, 0, 0, 14);
        form.add(Theme.labeled("Initial head", headField), c);
        c.gridx = 1;
        form.add(Theme.labeled("Disk size (N)", sizeField), c);
        if (scheduler.usesDirection()) {
            c.gridx = 2;
            form.add(Theme.labeled("Initial direction", directionChoice), c);
        }
        c.gridx = 3;
        c.weightx = 1;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.SOUTHEAST;
        c.insets = new Insets(12, 0, 0, 0);
        form.add(Theme.actions(runButton, this::run, this::loadSample, this::reset), c);
        return form;
    }

    private JPanel buildSummary() {
        orderText.setEditable(false);
        orderText.setLineWrap(true);
        orderText.setWrapStyleWord(true);
        orderText.setOpaque(false);
        orderText.setFont(Theme.BOLD);
        orderText.setForeground(Theme.MUTED);
        orderText.setBorder(null);
        JScrollPane orderScroll = new JScrollPane(orderText,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        orderScroll.setBorder(null);
        orderScroll.setOpaque(false);
        orderScroll.getViewport().setOpaque(false);
        orderScroll.setPreferredSize(new Dimension(280, 40));

        JPanel order = Theme.clear(new BorderLayout(0, 2));
        order.add(Theme.label("Order of service", Theme.SMALL, Theme.MUTED), BorderLayout.NORTH);
        order.add(orderScroll, BorderLayout.CENTER);
        Card orderCard = new Card(null, order);
        orderCard.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        JPanel row = Theme.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 10);
        row.add(totalTile, c);
        row.add(averageTile, c);
        row.add(servedTile, c);
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        row.add(orderCard, c);
        return row;
    }

    /** The window makes this the default button while this screen is shown, so Enter runs the algorithm. */
    public JButton getRunButton() {
        return runButton;
    }

    private void loadSample() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SampleData.DISK_REQUESTS.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(SampleData.DISK_REQUESTS[i]);
        }
        requestsField.setText(sb.toString());
        headField.setText(String.valueOf(SampleData.DISK_HEAD));
        sizeField.setText(String.valueOf(SampleData.DISK_SIZE));
        directionChoice.setSelected(SampleData.DISK_DIRECTION);
    }

    private void reset() {
        requestsField.setText("");
        headField.setText("");
        sizeField.setText("200");
        directionChoice.setSelected(Direction.TOWARD_ZERO);
        outModel.setRowCount(0);
        graph.setResult(null, 200);
        totalTile.clear();
        averageTile.clear();
        servedTile.clear();
        orderText.setForeground(Theme.MUTED);
        orderText.setText(NO_RESULT);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input error", JOptionPane.ERROR_MESSAGE);
    }

    private void run() {
        int size, head;
        try {
            size = Integer.parseInt(sizeField.getText().trim());
            if (size < 2) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            error("Disk size must be a whole number of at least 2.");
            return;
        }
        try {
            head = Integer.parseInt(headField.getText().trim());
        } catch (NumberFormatException ex) {
            error("Initial head must be a whole number.");
            return;
        }
        if (head < 0 || head >= size) {
            error("Initial head must be between 0 and " + (size - 1) + ".");
            return;
        }
        String text = requestsField.getText().trim();
        if (text.isEmpty()) { error("The request queue is empty."); return; }
        List<Integer> req = new ArrayList<>();
        for (String tok : text.split("[,\\s]+")) {
            if (tok.isEmpty()) continue;
            int v;
            try {
                v = Integer.parseInt(tok);
            } catch (NumberFormatException ex) {
                error("\"" + tok + "\" is not a whole number.");
                return;
            }
            if (v < 0 || v >= size) {
                error("Request " + v + " is outside the disk range 0 to " + (size - 1) + ".");
                return;
            }
            req.add(v);
        }
        if (req.isEmpty()) { error("The request queue is empty."); return; }

        try {
            List<Integer> path = scheduler.schedule(new ArrayList<>(req), head, size,
                    directionChoice.getSelected());
            show(DiskMetrics.compute(req, head, path), size);
        } catch (UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Not implemented", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "The algorithm produced an invalid result:\n" + ex.getMessage(),
                    "Scheduler error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void show(DiskResult r, int size) {
        outModel.setRowCount(0);
        int i = 1;
        for (DiskStep s : r.steps) {
            outModel.addRow(new Object[]{i++, s.from, s.to, s.distance, s.served ? "Yes" : "No, end/jump"});
        }
        graph.setResult(r, size);
        totalTile.setValue(r.totalMovement + " cyl");
        averageTile.setValue(String.format("%.2f", r.averageSeek));
        servedTile.setValue(String.valueOf(r.serviceOrder.size()));

        StringBuilder order = new StringBuilder();
        for (int k = 0; k < r.serviceOrder.size(); k++) {
            if (k > 0) order.append("  \u2192  ");
            order.append(r.serviceOrder.get(k));
        }
        orderText.setForeground(Theme.TEXT);
        orderText.setText(order.toString());
        orderText.setCaretPosition(0);
    }
}
