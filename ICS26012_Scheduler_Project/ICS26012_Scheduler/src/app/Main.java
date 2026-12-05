package app;

import javax.swing.SwingUtilities;
import ui.MainMenu;
import ui.Theme;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainMenu().setVisible(true);
        });
    }
}
