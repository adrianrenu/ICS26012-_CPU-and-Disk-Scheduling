package ui;

import app.SampleData;
import core.CpuMetrics;
import core.CpuScheduler;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.CpuResult;
import model.Job;

/** One generic screen that works for ANY CpuScheduler (inputs adapt to the algorithm). */
public class CpuPanel extends JPanel {
    private final CpuScheduler scheduler;
    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private final JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 50, 1));
    private final JTextField quantumField = new JTextField("4", 5);
    private final GanttPanel gantt = new GanttPanel();
    private final DefaultTableModel outModel;
    private final JLabel summary = new JLabel(" ");

    public CpuPanel(CpuScheduler scheduler) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] inCols = scheduler.usesPriority()
                ? new String[]{"PID", "Arrival", "Burst", "Priority"}
                : new String[]{"PID", "Arrival", "Burst"};
        inputModel = new DefaultTableModel(inCols, 0);
        inputTable = new JTable(inputModel);
        resizeRows(4);

        String[] outCols = scheduler.usesPriority()
                ? new String[]{"Process", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"}
                : new String[]{"Process", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"};
        outModel = new DefaultTableModel(outCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        // ---- controls ----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Number of processes:"));
        top.add(countSpinner);
        countSpinner.addChangeListener(e -> resizeRows((Integer) countSpinner.getValue()));
        if (scheduler.usesQuantum()) {
            top.add(new JLabel("Time quantum:"));
            top.add(quantumField);
        }
        JButton run = new JButton("Run");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset / Clear");
        run.addActionListener(e -> run());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());
        top.add(run);
        top.add(sample);
        top.add(reset);
        add(top, BorderLayout.NORTH);

        // ---- body ----
        JPanel body = new JPanel(new GridLayout(3, 1, 0, 6));
        body.add(titled(new JScrollPane(inputTable), "Input (" + scheduler.getName() + ")"));
        body.add(titled(new JScrollPane(gantt), "Gantt chart"));
        body.add(titled(new JScrollPane(new JTable(outModel)), "Results per process"));
        add(body, BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
    }

    private JComponent titled(JComponent c, String t) {
        c.setBorder(BorderFactory.createTitledBorder(t));
        return c;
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
        countSpinner.setValue(SampleData.CPU.length);
        resizeRows(SampleData.CPU.length);
        for (int i = 0; i < SampleData.CPU.length; i++) {
            int[] r = SampleData.CPU[i];
            inputModel.setValueAt(String.valueOf(r[0]), i, 0);
            inputModel.setValueAt(String.valueOf(r[1]), i, 1);
            inputModel.setValueAt(String.valueOf(r[2]), i, 2);
            if (scheduler.usesPriority()) inputModel.setValueAt(String.valueOf(r[3]), i, 3);
        }
        quantumField.setText(String.valueOf(SampleData.CPU_QUANTUM));
    }

    private void reset() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        countSpinner.setValue(4);
        inputModel.setRowCount(0);
        resizeRows(4);
        quantumField.setText("4");
        outModel.setRowCount(0);
        gantt.setSlices(null);
        summary.setText(" ");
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
        int quantum = 1;
        if (scheduler.usesQuantum()) {
            try {
                quantum = Integer.parseInt(quantumField.getText().trim());
                if (quantum < 1) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                error("Time quantum must be a whole number of at least 1.");
                return;
            }
        }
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
        summary.setText(String.format(
                "<html>Avg waiting: <b>%.2f</b> &nbsp; Avg turnaround: <b>%.2f</b> &nbsp; Avg response: <b>%.2f</b> &nbsp; "
                + "CPU utilization: <b>%.2f%%</b> &nbsp; Throughput: <b>%.4f</b> proc/unit &nbsp; Total time: <b>%d</b></html>",
                r.avgWaiting, r.avgTurnaround, r.avgResponse, r.utilization, r.throughput, r.totalTime));
    }
}
