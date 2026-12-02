package com.inventory.ui;

import com.inventory.service.DatabaseInitializer;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Init DB Schema
        DatabaseInitializer.checkAndFixSchema();

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
