package ui;

import app.AlgorithmRegistry;
import app.AppInfo;
import core.CpuScheduler;
import core.DiskScheduler;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * The one and only window. It shows the main menu, and swaps in an algorithm screen when one is
 * chosen; "Back to menu" (or Esc) swaps the menu back in. Every screen keeps its inputs and results.
 */
public class MainMenu extends JFrame {
    private static final String APP_TITLE = "CPU and Disk Scheduling Simulator";
    private static final String MENU = "menu";
    private static final Dimension SCREEN_SIZE = new Dimension(960, 620);
    private static final Dimension SCREEN_MIN = new Dimension(880, 580);

    private final CardLayout screens = new CardLayout();
    private final JPanel deck = new JPanel(screens);
    private final Map<String, JButton> runButtons = new HashMap<>();
    private final Map<String, String> titles = new HashMap<>();
    private JPanel menuPanel;
    private boolean onMenu;
    private Dimension screenSize = SCREEN_SIZE; // the size the algorithm screens were last used at

    public MainMenu() {
        super(APP_TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel cpu = Theme.clear(new GridLayout(0, 1, 0, 8));
        for (CpuScheduler s : AlgorithmRegistry.cpu()) {
            String key = "cpu:" + s.getName();
            CpuPanel panel = new CpuPanel(s, this::showMenu);
            addScreen(key, s.getName() + "  \u00B7  CPU Scheduling", panel, panel.getRunButton());
            cpu.add(menuItem(s.getName(), key));
        }
        JPanel disk = Theme.clear(new GridLayout(0, 1, 0, 8));
        for (DiskScheduler s : AlgorithmRegistry.disk()) {
            String key = "disk:" + s.getName();
            DiskPanel panel = new DiskPanel(s, this::showMenu);
            addScreen(key, s.getName() + "  \u00B7  Disk Scheduling", panel, panel.getRunButton());
            disk.add(menuItem(s.getName(), key));
        }
        menuPanel = buildMenu(cpu, disk);
        deck.add(menuPanel, MENU);
        setContentPane(deck);

        // Esc goes back to the menu from any screen (a table cell being edited takes Esc first).
        getRootPane().registerKeyboardAction(e -> showMenu(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        pack(); // the window's border sizes are known after this
        showMenu();
        setLocationRelativeTo(null);
    }

    private void addScreen(String key, String title, JPanel panel, JButton runButton) {
        deck.add(panel, key);
        titles.put(key, title);
        runButtons.put(key, runButton);
    }

    /** The menu itself: title, the two groups of algorithms, then About and Exit, all centred. */
    private JPanel buildMenu(JPanel cpu, JPanel disk) {
        JPanel groups = Theme.clear(new GridLayout(1, 2, 16, 0));
        groups.add(new Card("CPU Scheduling", cpu));
        groups.add(new Card("Disk Scheduling", disk));
        groups.setPreferredSize(new Dimension(560, groups.getPreferredSize().height));

        RoundedButton about = new RoundedButton("About", RoundedButton.Kind.SECONDARY);
        RoundedButton exit = new RoundedButton("Exit", RoundedButton.Kind.GHOST);
        about.addActionListener(e -> showAbout());
        exit.addActionListener(e -> System.exit(0));
        JPanel buttons = Theme.clear(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(about);
        buttons.add(exit);

        JPanel column = Theme.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 22, 0);
        column.add(Theme.centeredHeader(APP_TITLE, AppInfo.COURSE), c);
        column.add(groups, c);
        c.insets = new Insets(0, 0, 0, 0);
        column.add(buttons, c);

        JPanel menu = new JPanel(new GridBagLayout()); // centres the column in the window
        menu.setBackground(Theme.BACKGROUND);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        menu.add(column);
        return menu;
    }

    /** One button per algorithm on the menu. */
    private RoundedButton menuItem(String name, String key) {
        RoundedButton b = new RoundedButton(name, RoundedButton.Kind.SECONDARY);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        b.addActionListener(e -> showScreen(key));
        return b;
    }

    /** Opens an algorithm screen; the window grows to the size the screens were last used at. */
    private void showScreen(String key) {
        screens.show(deck, key);
        setTitle(titles.get(key) + "  \u2014  " + APP_TITLE);
        getRootPane().setDefaultButton(runButtons.get(key)); // Enter runs this screen's algorithm
        onMenu = false;
        resizeAroundCentre(screenSize);
        setMinimumSize(SCREEN_MIN);
    }

    /** Shows the menu; the window shrinks to just fit it. */
    private void showMenu() {
        if (onMenu) return;
        if ((getExtendedState() & MAXIMIZED_BOTH) != 0) {
            setExtendedState(NORMAL);
        } else if (isShowing()) {
            screenSize = getSize();
        }
        screens.show(deck, MENU);
        setTitle(APP_TITLE);
        getRootPane().setDefaultButton(null);
        onMenu = true;
        Insets border = getInsets();
        Dimension content = menuPanel.getPreferredSize();
        Dimension size = new Dimension(content.width + border.left + border.right,
                content.height + border.top + border.bottom);
        setMinimumSize(size);
        resizeAroundCentre(size);
    }

    /** Changes the window size without moving its centre, keeping it on the screen. */
    private void resizeAroundCentre(Dimension size) {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(size.width, screen.width);
        int h = Math.min(size.height, screen.height);
        Rectangle old = getBounds();
        int x = old.x + (old.width - w) / 2;
        int y = old.y + (old.height - h) / 2;
        x = Math.max(screen.x, Math.min(x, screen.x + screen.width - w));
        y = Math.max(screen.y, Math.min(y, screen.y + screen.height - h));
        setBounds(x, y, w, h);
        validate();
    }

    private void showAbout() {
        JDialog dialog = new JDialog(this, "About", true);

        JPanel list = Theme.clear(new GridLayout(0, 1, 0, 6));
        list.add(Theme.label("Section: " + AppInfo.SECTION, Theme.BASE, Theme.TEXT));
        list.add(Theme.label("Group: " + AppInfo.GROUP_NO, Theme.BASE, Theme.TEXT));
        list.add(Theme.label(" ", Theme.SMALL, Theme.MUTED));
        list.add(Theme.label("Members", Theme.BOLD, Theme.TEXT));
        for (String member : AppInfo.MEMBERS) list.add(Theme.label(member, Theme.BASE, Theme.TEXT));

        RoundedButton close = new RoundedButton("Close", RoundedButton.Kind.PRIMARY);
        close.addActionListener(e -> dialog.dispose());
        JPanel buttons = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(close);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        root.add(Theme.header("About", AppInfo.COURSE), BorderLayout.NORTH);
        root.add(new Card(null, list), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(close);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
