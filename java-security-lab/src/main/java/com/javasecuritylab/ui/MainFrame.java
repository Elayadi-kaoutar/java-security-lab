package com.javasecuritylab.ui;

import com.javasecuritylab.ui.component.DarkTabs;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainFrame extends JFrame {
    /** Catégories dans l'ordre d'affichage ; chacune contient ses onglets. */
    public MainFrame(LinkedHashMap<String, Map<String, JComponent>> categories) {
        super("Java Security Lab");
        CardLayout cards = new CardLayout();
        JPanel center = new JPanel(cards);
        categories.forEach((category, tabs) -> {
            DarkTabs pane = new DarkTabs();
            tabs.forEach(pane::addTab);
            center.add(pane, category);
        });
        add(new Sidebar(new ArrayList<>(categories.keySet()), name -> cards.show(center, name)), BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1200, 800);
        setLocationRelativeTo(null);
    }
}
