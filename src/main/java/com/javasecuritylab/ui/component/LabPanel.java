package com.javasecuritylab.ui.component;

import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.ui.theme.DarkTheme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;

/** Gabarit commun : titre, explication, contenu empilé et bandeau d'état. */
public class LabPanel extends JPanel implements StatusView {
    private final JPanel content = new JPanel();
    private final StatusBanner banner = new StatusBanner();

    protected LabPanel(String title, String explanation) {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setFont(DarkTheme.TITLE);
        add(heading);
        note(explanation);
        JPanel top = new JPanel(new BorderLayout());
        top.add(content, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(top);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        add(banner, BorderLayout.SOUTH);
    }

    @Override
    public void showStatus(boolean success, String message) { banner.show(success, message); }

    protected <T extends JComponent> T add(T component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(component);
        content.add(Box.createVerticalStrut(8));
        return component;
    }

    protected void note(String text) {
        JTextArea note = new JTextArea(text);
        note.setEditable(false);
        note.setFocusable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setOpaque(false);
        note.setFont(DarkTheme.BODY);
        note.setForeground(DarkTheme.MUTED);
        add(note);
    }

    protected JTextArea area(String label, int rows, boolean editable) {
        JTextArea area = new JTextArea(rows, 40);
        area.setEditable(editable);
        area.setLineWrap(true);
        style(area);
        area.setFont(DarkTheme.CODE);
        add(new JLabel(label));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(DarkTheme.BORDER));
        scroll.setMinimumSize(new Dimension(100, scroll.getPreferredSize().height));
        add(scroll);
        return area;
    }

    protected JTextField field(String label) { return labelled(label, new JTextField(30)); }

    protected JPasswordField passwordField(String label) { return labelled(label, new JPasswordField(30)); }

    private <T extends JTextComponent> T labelled(String label, T field) {
        add(new JLabel(label));
        style(field);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        field.setMaximumSize(new Dimension(480, field.getPreferredSize().height));
        return add(field);
    }

    private static void style(JTextComponent component) {
        component.setBackground(DarkTheme.FIELD);
        component.setForeground(DarkTheme.TEXT);
        component.setCaretColor(DarkTheme.TEXT);
    }

    protected void buttons(StyledButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (StyledButton button : buttons) {
            row.add(button);
            row.add(Box.createHorizontalStrut(8));
        }
        add(row);
    }
}
