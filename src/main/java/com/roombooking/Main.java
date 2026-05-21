package com.roombooking;

import com.formdev.flatlaf.FlatDarkLaf;
import com.roombooking.config.DatabaseConfig;
import com.roombooking.ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Apply FlatLaf dark theme before any Swing code
        FlatDarkLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

        // Graceful shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConfig::shutdown));
    }
}