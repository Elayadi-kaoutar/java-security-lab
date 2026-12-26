package com.javasecuritylab.app;

import com.javasecuritylab.ui.theme.DarkTheme;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DarkTheme.install();
                new ApplicationContext().createMainFrame(AppConfig.load()).setVisible(true);
            } catch (Exception e) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, "Démarrage impossible", e);
                JOptionPane.showMessageDialog(null, "Démarrage impossible. Consultez la console.");
            }
        });
    }
}
