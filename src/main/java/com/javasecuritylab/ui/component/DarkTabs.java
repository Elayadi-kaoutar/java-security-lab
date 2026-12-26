package com.javasecuritylab.ui.component;

import com.javasecuritylab.ui.theme.DarkTheme;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.JTabbedPane;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

/** Onglets plats : l'onglet actif est souligné en violet. */
public class DarkTabs extends JTabbedPane {
    public DarkTabs() {
        setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(8, 14, 8, 14);
                contentBorderInsets = new Insets(1, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int placement, int index, int x, int y,
                                              int w, int h, boolean selected) {
                g.setColor(selected ? DarkTheme.FIELD : DarkTheme.SURFACE);
                g.fillRect(x, y, w, h);
                if (selected) {
                    g.setColor(DarkTheme.PURPLE);
                    g.fillRect(x, y + h - 3, w, 3);
                }
            }

            @Override
            protected void paintTabBorder(Graphics g, int p, int i, int x, int y, int w, int h, boolean s) { }

            @Override
            protected void paintContentBorder(Graphics g, int placement, int selected) { }

            @Override
            protected void paintFocusIndicator(Graphics g, int p, Rectangle[] r, int i,
                                               Rectangle icon, Rectangle text, boolean s) { }
        });
        setBackground(DarkTheme.SURFACE);
        setForeground(DarkTheme.TEXT);
    }
}
