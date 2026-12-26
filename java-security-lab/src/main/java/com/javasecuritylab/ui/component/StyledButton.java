package com.javasecuritylab.ui.component;

import com.javasecuritylab.ui.theme.DarkTheme;
import java.awt.Color;
import java.awt.Cursor;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class StyledButton extends JButton {
    public StyledButton(String text, Color color) {
        super(text);
        setBackground(color);
        setForeground(color.equals(DarkTheme.GREEN) ? DarkTheme.BACKGROUND : DarkTheme.TEXT);
        setContentAreaFilled(false);
        setOpaque(true);
        setFocusPainted(true);
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void on(Runnable action) { addActionListener(e -> action.run()); }
}
