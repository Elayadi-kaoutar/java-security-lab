package com.javasecuritylab.ui.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;

public final class DarkTheme {
    public static final Color BACKGROUND = new Color(0x121214);
    public static final Color SURFACE = new Color(0x1C1C21);
    public static final Color FIELD = new Color(0x26262D);
    public static final Color BORDER = new Color(0x3A3A44);
    public static final Color TEXT = new Color(0xF5F5F7);
    public static final Color MUTED = new Color(0xA7A7B3);
    public static final Color GREEN = new Color(0x22C55E);
    public static final Color PURPLE = new Color(0x8B5CF6);
    public static final Color RED = new Color(0xEF4444);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font CODE = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private DarkTheme() { }

    public static void install() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel()); // rendu identique sur tous les systèmes
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        for (String key : new String[]{"Panel.background", "Viewport.background", "ScrollPane.background",
                "OptionPane.background", "ScrollBar.background", "ScrollBar.track"}) {
            UIManager.put(key, new ColorUIResource(BACKGROUND));
        }
        UIManager.put("ScrollBar.thumb", new ColorUIResource(BORDER));
        UIManager.put("ScrollBar.thumbShadow", new ColorUIResource(BORDER));
        UIManager.put("ScrollBar.thumbHighlight", new ColorUIResource(BORDER));
        for (String key : new String[]{"Label.font", "TextField.font", "PasswordField.font",
                "Button.font", "Table.font", "TableHeader.font", "TabbedPane.font"}) {
            UIManager.put(key, new FontUIResource(BODY));
        }
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
    }
}
