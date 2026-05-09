package com.inventory;

import com.inventory.ui.MainFrame;

import javax.swing.*;

/**
 * Main entry point for the Inventory and Billing Management System.
 * Launches the Java Swing GUI application.
 */
public class Main {

    public static void main(String[] args) {
        // Apply system look and feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Launch GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}