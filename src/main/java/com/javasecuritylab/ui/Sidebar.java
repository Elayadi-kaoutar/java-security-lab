package com.javasecuritylab.ui;

import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

class Sidebar extends JPanel {
    private final List<StyledButton> buttons = new ArrayList<>();

    Sidebar(List<String> categories, Consumer<String> onSelect) {
        setBackground(DarkTheme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));
        setPreferredSize(new Dimension(280, 0));
        JPanel column = new JPanel(new GridLayout(0, 1, 0, 10));
        column.setOpaque(false);
        JLabel title = new JLabel("Java Security Lab");
        title.setFont(DarkTheme.TITLE);
        title.setForeground(DarkTheme.GREEN);
        column.add(title);
        for (String category : categories) {
            StyledButton button = new StyledButton(category, DarkTheme.FIELD);
            button.on(() -> {
                select(button);
                onSelect.accept(category);
            });
            buttons.add(button);
            column.add(button);
        }
        add(column);
        select(buttons.get(0));
    }

    private void select(StyledButton selected) {
        buttons.forEach(b -> b.setBackground(b == selected ? DarkTheme.PURPLE : DarkTheme.FIELD));
    }
}
