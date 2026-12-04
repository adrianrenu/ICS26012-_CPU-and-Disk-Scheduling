package ui;

import app.SampleData;
import core.DiskMetrics;
import core.DiskScheduler;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Direction;
import model.DiskResult;
import model.DiskStep;

/** One generic screen that works for ANY DiskScheduler. */
public class DiskPanel extends JPanel {
    private final DiskScheduler scheduler;
    private final JTextField requestsField = new JTextField(40);
    private final JTextField headField = new JTextField(5);
    private final JTextField sizeField = new JTextField("200", 5);
    private final JComboBox<Direction> directionBox = new JComboBox<>(Direction.values());
    private final DefaultTableModel outModel = new DefaultTableModel(
            new String[]{"Step", "From", "To", "Movement", "Request served?"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final SeekGraphPanel graph = new SeekGraphPanel();
    private final JLabel summary = new JLabel(" ");

    public DiskPanel(DiskScheduler scheduler) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 4));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row1.add(new JLabel("Request queue (comma/space separated):"));
        row1.add(requestsField);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row2.add(new JLabel("Initial head:"));
        row2.add(headField);
        row2.add(new JLabel("Disk size (cylinders 0 to N-1):"));
        row2.add(sizeField);
        if (scheduler.usesDirection()) {
            row2.add(new JLabel("Initial direction:"));
            row2.add(directionBox);
        }
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton run = new JButton("Run");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset / Clear");
        run.addActionListener(e -> run());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());
        row3.add(run);
        row3.add(sample);
        row3.add(reset);
        top.add(row1);
        top.add(row2);
        top.add(row3);
        top.setBorder(BorderFactory.createTitledBorder("Input (" + scheduler.getName() + ")"));
        add(top, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(2, 1, 0, 6));
        JScrollPane tbl = new JScrollPane(new JTable(outModel));
        tbl.setBorder(BorderFactory.createTitledBorder("Head movement per step"));
        graph.setBorder(BorderFactory.createTitledBorder("Head path"));
        body.add(tbl);
        body.add(graph);
        add(body, BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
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
        directionBox.setSelectedItem(SampleData.DISK_DIRECTION);
    }

    private void reset() {
        requestsField.setText("");
        headField.setText("");
        sizeField.setText("200");
        directionBox.setSelectedIndex(0);
        outModel.setRowCount(0);
        graph.setPath(null, 200);
        summary.setText(" ");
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
                    (Direction) directionBox.getSelectedItem());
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
            outModel.addRow(new Object[]{i++, s.from, s.to, s.distance, s.served ? "Yes" : "No (end/jump)"});
        }
        graph.setPath(r.path, size);
        summary.setText(String.format(
                "<html>Service order: <b>%s</b><br>Total head movement: <b>%d</b> &nbsp; Average seek distance: <b>%.2f</b></html>",
                r.serviceOrder, r.totalMovement, r.averageSeek));
    }
}
