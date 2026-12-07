package ui;

import app.SampleData;
import core.CpuMetrics;
import core.CpuScheduler;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import model.CpuResult;
import model.Job;

/** One generic screen that works for ANY CpuScheduler (inputs adapt to the algorithm). */
public class CpuPanel extends JPanel {
    private final CpuScheduler scheduler;
    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private static final int DEFAULT_COUNT = 4;
    private final NumberStepper countStepper = new NumberStepper(DEFAULT_COUNT, 1, 50);
    private static final int DEFAULT_QUANTUM = 4;
    private final NumberStepper quantumStepper = new NumberStepper(DEFAULT_QUANTUM, 1, 100);
    private final GanttPanel gantt = new GanttPanel();
    private final DefaultTableModel outModel;
    private final RoundedButton runButton = new RoundedButton("Run", RoundedButton.Kind.PRIMARY);
    private final StatTile avgWaiting = new StatTile("Avg waiting");
    private final StatTile avgTurnaround = new StatTile("Avg turnaround");
    private final StatTile avgResponse = new StatTile("Avg response");
    private final StatTile utilization = new StatTile("CPU utilization");
    private final StatTile throughput = new StatTile("Throughput / unit");
    private final StatTile totalTime = new StatTile("Total time");

    /** onBack is run when the user presses "Back to menu". */
    public CpuPanel(CpuScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        String[] inCols = scheduler.usesPriority()
                ? new String[]{"PID", "Arrival", "Burst", "Priority"}
                : new String[]{"PID", "Arrival", "Burst"};
        inputModel = new DefaultTableModel(inCols, 0);
        inputTable = Theme.table(new JTable(inputModel));
        Theme.editable(inputTable);
        inputTable.setPreferredScrollableViewportSize(new Dimension(220, 90));
        resizeRows(DEFAULT_COUNT);

        String[] outCols = scheduler.usesPriority()
                ? new String[]{"Process", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"}
                : new String[]{"Process", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"};
        outModel = new DefaultTableModel(outCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        countStepper.onChange(this::resizeRows);

        String kind = scheduler.isPreemptive() ? "Preemptive" : "Non-preemptive";
        add(Theme.header(scheduler.getName(), "CPU Scheduling  \u00B7  " + kind,
                Theme.backButton(onBack)), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        // ---- controls ----
        JPanel controls = Theme.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.SOUTHWEST;
        c.insets = new Insets(0, 0, 0, 14);
        controls.add(Theme.labeled("Number of processes", countStepper), c);
        if (scheduler.usesQuantum()) {
            controls.add(Theme.labeled("Time quantum", quantumStepper), c);
        }
        c.weightx = 1;
        c.anchor = GridBagConstraints.SOUTHEAST;
        c.insets = new Insets(0, 0, 0, 0);
        controls.add(Theme.actions(runButton, this::run, this::loadSample, this::reset), c);

        // ---- Gantt chart and summary tiles ----
        JScrollPane ganttScroll = Theme.scroll(gantt);
        ganttScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        ganttScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        // chart height + scrollbar height + border, so the scrollbar never covers the time numbers
        int scrollBarH = ganttScroll.getHorizontalScrollBar().getPreferredSize().height;
        ganttScroll.setPreferredSize(new Dimension(400, gantt.getPreferredSize().height + scrollBarH + 4));
        ganttScroll.setMinimumSize(ganttScroll.getPreferredSize()); // never squash the chart
        JPanel tiles = Theme.clear(new GridLayout(1, 6, 10, 0));
        tiles.add(avgWaiting);
        tiles.add(avgTurnaround);
        tiles.add(avgResponse);
        tiles.add(utilization);
        tiles.add(throughput);
        tiles.add(totalTime);

        // ---- layout ----
        JPanel body = Theme.clear(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.insets = new Insets(0, 0, 10, 0);
        body.add(new Card(null, controls), g);

        g.gridy = 1;
        g.gridwidth = 1;
        g.weightx = 0.3;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 10, 12);
        body.add(new Card("Processes", Theme.scroll(inputTable)), g);
        g.gridx = 1;
        g.weightx = 0.7;
        g.insets = new Insets(0, 0, 10, 0);
        JTable results = Theme.table(new JTable(outModel));
        if (scheduler.usesPriority()) {
            Theme.columnWidths(results, 70, 70, 60, 70, 100, 105, 80, 90);
        } else {
            Theme.columnWidths(results, 70, 70, 60, 100, 105, 80, 90);
        }
        body.add(new Card("Results", Theme.scroll(results)), g);

        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 2;
        g.weighty = 0;
        body.add(new Card("Gantt Chart", ganttScroll), g);
        g.gridy = 3;
        g.insets = new Insets(0, 0, 0, 0);
        body.add(tiles, g);
        return body;
    }

    /** The window makes this the default button while this screen is shown, so Enter runs the algorithm. */
    public JButton getRunButton() {
        return runButton;
    }

    private void resizeRows(int n) {
        if (inputTable != null && inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        while (inputModel.getRowCount() < n) {
            Object[] row = new Object[inputModel.getColumnCount()];
            row[0] = String.valueOf(inputModel.getRowCount() + 1);
            for (int i = 1; i < row.length; i++) row[i] = "";
            inputModel.addRow(row);
        }
        while (inputModel.getRowCount() > n) inputModel.removeRow(inputModel.getRowCount() - 1);
    }

    private void loadSample() {
        countStepper.setValue(SampleData.CPU.length);
        resizeRows(SampleData.CPU.length);
        for (int i = 0; i < SampleData.CPU.length; i++) {
            int[] r = SampleData.CPU[i];
            inputModel.setValueAt(String.valueOf(r[0]), i, 0);
            inputModel.setValueAt(String.valueOf(r[1]), i, 1);
            inputModel.setValueAt(String.valueOf(r[2]), i, 2);
            if (scheduler.usesPriority()) inputModel.setValueAt(String.valueOf(r[3]), i, 3);
        }
        quantumStepper.setValue(SampleData.CPU_QUANTUM);
    }

    private void reset() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        countStepper.setValue(DEFAULT_COUNT);
        inputModel.setRowCount(0);
        resizeRows(DEFAULT_COUNT);
        quantumStepper.setValue(DEFAULT_QUANTUM);
        outModel.setRowCount(0);
        gantt.setSlices(null);
        for (StatTile t : new StatTile[]{avgWaiting, avgTurnaround, avgResponse, utilization, throughput, totalTime}) {
            t.clear();
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input error", JOptionPane.ERROR_MESSAGE);
    }

    private Integer parse(String text, String what, int row, int min) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) { error("Row " + (row + 1) + ": " + what + " is empty."); return null; }
        int v;
        try {
            v = Integer.parseInt(t);
        } catch (NumberFormatException ex) {
            error("Row " + (row + 1) + ": " + what + " must be a whole number (got \"" + t + "\").");
            return null;
        }
        if (v < min) { error("Row " + (row + 1) + ": " + what + " must be at least " + min + "."); return null; }
        return v;
    }

    /** Returns null (after showing a message) if anything is invalid. */
    private List<Job> readJobs() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        List<Job> jobs = new ArrayList<>();
        Set<Integer> pids = new HashSet<>();
        for (int i = 0; i < inputModel.getRowCount(); i++) {
            Integer pid = parse((String) inputModel.getValueAt(i, 0), "PID", i, 1);
            Integer at = pid == null ? null : parse((String) inputModel.getValueAt(i, 1), "Arrival time", i, 0);
            Integer bt = at == null ? null : parse((String) inputModel.getValueAt(i, 2), "Burst time", i, 1);
            Integer pr = 0;
            if (bt != null && scheduler.usesPriority()) pr = parse((String) inputModel.getValueAt(i, 3), "Priority", i, 0);
            if (pid == null || at == null || bt == null || pr == null) return null;
            if (!pids.add(pid)) { error("Row " + (i + 1) + ": PID " + pid + " is duplicated."); return null; }
            jobs.add(new Job(pid, at, bt, pr));
        }
        return jobs;
    }

    private void run() {
        List<Job> jobs = readJobs();
        if (jobs == null) return;
        int quantum = scheduler.usesQuantum() ? quantumStepper.getValue() : 1; // the stepper keeps it 1 to 100
        try {
            List<Job> copies = new ArrayList<>();
            for (Job j : jobs) copies.add(j.copy());
            CpuResult r = CpuMetrics.compute(jobs, scheduler.schedule(copies, quantum));
            show(r);
        } catch (UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Not implemented", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "The algorithm produced an invalid result:\n" + ex.getMessage(),
                    "Scheduler error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void show(CpuResult r) {
        gantt.setSlices(r.slices);
        outModel.setRowCount(0);
        for (Job j : r.jobs) {
            if (scheduler.usesPriority()) {
                outModel.addRow(new Object[]{j.label(), j.arrival, j.burst, j.priority, j.completion, j.turnaround, j.waiting, j.response});
            } else {
                outModel.addRow(new Object[]{j.label(), j.arrival, j.burst, j.completion, j.turnaround, j.waiting, j.response});
            }
        }
        avgWaiting.setValue(String.format("%.2f", r.avgWaiting));
        avgTurnaround.setValue(String.format("%.2f", r.avgTurnaround));
        avgResponse.setValue(String.format("%.2f", r.avgResponse));
        utilization.setValue(String.format("%.2f%%", r.utilization));
        throughput.setValue(String.format("%.4f", r.throughput));
        totalTime.setValue(String.valueOf(r.totalTime));
    }
}