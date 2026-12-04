package ui;

import app.AlgorithmRegistry;
import app.AppInfo;
import core.CpuScheduler;
import core.DiskScheduler;
import java.awt.*;
import javax.swing.*;

public class MainMenu extends JFrame {

    public MainMenu() {
        super("CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("CPU and Disk Scheduling Simulator");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setAlignmentX(CENTER_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(14));

        JPanel cpu = group("CPU Scheduling");
        for (CpuScheduler s : AlgorithmRegistry.cpu()) {
            cpu.add(button(s.getName(), () -> open(s.getName(), new CpuPanel(s), 960, 760)));
        }
        root.add(cpu);
        root.add(Box.createVerticalStrut(10));

        JPanel disk = group("Disk Scheduling");
        for (DiskScheduler s : AlgorithmRegistry.disk()) {
            disk.add(button(s.getName(), () -> open(s.getName(), new DiskPanel(s), 960, 800)));
        }
        root.add(disk);
        root.add(Box.createVerticalStrut(10));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottom.add(button("About", this::showAbout));
        bottom.add(button("Exit", () -> System.exit(0)));
        root.add(bottom);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(380, getHeight()));
        setLocationRelativeTo(null);
    }

    private JPanel group(String name) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setBorder(BorderFactory.createTitledBorder(name));
        p.setAlignmentX(CENTER_ALIGNMENT);
        return p;
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void open(String title, JPanel panel, int w, int h) {
        JFrame f = new JFrame(title);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setContentPane(panel);
        f.setSize(w, h);
        f.setLocationRelativeTo(this);
        f.setVisible(true);
    }

    private void showAbout() {
        StringBuilder sb = new StringBuilder();
        sb.append(AppInfo.COURSE).append("\nSection: ").append(AppInfo.SECTION)
          .append("\nGroup: ").append(AppInfo.GROUP_NO).append("\n\nMembers:\n");
        for (String m : AppInfo.MEMBERS) sb.append("  - ").append(m).append('\n');
        JOptionPane.showMessageDialog(this, sb.toString(), "About", JOptionPane.INFORMATION_MESSAGE);
    }
}
