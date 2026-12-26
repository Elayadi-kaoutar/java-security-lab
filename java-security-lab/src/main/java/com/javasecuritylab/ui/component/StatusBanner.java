package com.javasecuritylab.ui.component;

import com.javasecuritylab.ui.theme.DarkTheme;
import javax.swing.BorderFactory;
import javax.swing.JTextArea;

/** Message de succès (vert) ou d'erreur (rouge). Un JTextArea n'interprète jamais le HTML. */
public class StatusBanner extends JTextArea {
    public StatusBanner() {
        setEditable(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setFont(DarkTheme.BODY);
        setBackground(DarkTheme.SURFACE);
        show(DarkTheme.MUTED, "Prêt.");
    }

    public void show(boolean success, String message) {
        show(success ? DarkTheme.GREEN : DarkTheme.RED, (success ? "Succès : " : "Alerte : ") + message);
    }

    private void show(java.awt.Color color, String message) {
        setForeground(color);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        setText(message);
    }
}
