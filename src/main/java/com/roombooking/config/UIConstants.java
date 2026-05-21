package com.roombooking.config;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

public final class UIConstants {

    private UIConstants() {
        // Private constructor to prevent instantiation
    }

    // Helper to derive native system font
    private static Font getBaseFont() {
        Font base = UIManager.getFont("defaultFont");
        if (base == null) base = UIManager.getFont("Label.font");
        if (base == null) base = new Font("SansSerif", Font.PLAIN, 13);
        return base;
    }

    // Fonts (Native SF Pro on Mac, Segoe UI on Windows)
    public static final Font FONT_TITLE         = getBaseFont().deriveFont(Font.BOLD, 24f);
    public static final Font FONT_SUBTITLE      = getBaseFont().deriveFont(Font.PLAIN, 14f);
    public static final Font FONT_LABEL         = getBaseFont().deriveFont(Font.BOLD, 13f);
    public static final Font FONT_BUTTON        = getBaseFont().deriveFont(Font.BOLD, 14f);
    public static final Font FONT_ERROR_MESSAGE = getBaseFont().deriveFont(Font.PLAIN, 12f);

    // Colors - Modern Dark Theme Palette (Tailwind Inspired)
    public static final Color COLOR_SUBTITLE_FOREGROUND     = new Color(148, 163, 184); // Slate 400
    public static final Color COLOR_ERROR_FOREGROUND        = new Color(248, 113, 113); // Red 400
    public static final Color COLOR_PRIMARY_BUTTON_BACKGROUND = new Color(99, 102, 241);  // Indigo 500
    public static final Color COLOR_PRIMARY_BUTTON_FOREGROUND = Color.WHITE;

    // Helper to apply modern aesthetic to any JTable
    public static void applyModernTableStyle(javax.swing.JTable table) {
        table.setRowHeight(40);
        table.setFont(getBaseFont().deriveFont(Font.PLAIN, 13f));
        table.getTableHeader().setFont(getBaseFont().deriveFont(Font.BOLD, 12f));
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 40));
        table.getTableHeader().setOpaque(false);
        table.getTableHeader().setBackground(new Color(30, 41, 59)); // Slate-800
        table.getTableHeader().setForeground(new Color(148, 163, 184)); // Slate-400
        
        table.putClientProperty("JTable.showAlternateRowColor", true);
        table.putClientProperty("JTable.alternateRowColor", new Color(15, 23, 42, 100)); // Darker slate overlay
        table.putClientProperty("JTable.showHorizontalLines", true);
        table.putClientProperty("JTable.showVerticalLines", false);
        table.setGridColor(new Color(51, 65, 85)); // Slate-700
        table.setIntercellSpacing(new java.awt.Dimension(16, 0)); // Nice padding
        
        // Transparent background so the app background can show through slightly
        table.setOpaque(false);
        table.setBackground(new Color(30, 41, 59, 230)); // Translucent Slate-800
        table.setForeground(Color.WHITE);
        
        ((javax.swing.JComponent) table.getDefaultRenderer(Object.class)).setOpaque(false);
        
        table.setSelectionBackground(new Color(99, 102, 241, 80)); // Indigo translucent selection
        table.setSelectionForeground(Color.WHITE);
    }
}