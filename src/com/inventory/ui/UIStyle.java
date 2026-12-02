package com.inventory.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIStyle {
    
    public static final Color BLUE_PRIMARY = new Color(52, 152, 219);
    public static final Color BLUE_HOVER = new Color(41, 128, 185);
    
    public static final Color RED_PRIMARY = new Color(231, 76, 60);
    public static final Color RED_HOVER = new Color(192, 57, 43);
    
    public static final Color GREEN_PRIMARY = new Color(46, 204, 113);
    public static final Color GREEN_HOVER = new Color(39, 174, 96);

    public static final Color TEXT_COLOR = Color.WHITE;
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    // Private helper to apply style with specific colors
    private static void applyStyle(JButton button, Color primary, Color hover) {
        button.setFont(BUTTON_FONT);
        button.setBackground(primary);
        button.setForeground(TEXT_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Remove existing custom hover listeners to prevent stacking if styled multiple times
        // (We don't remove blindly index 0 anymore)
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(primary);
            }
        });
    }

    public static void styleButton(JButton button) {
        applyStyle(button, BLUE_PRIMARY, BLUE_HOVER);
    }
    
    public static void styleDangerButton(JButton button) {
        applyStyle(button, RED_PRIMARY, RED_HOVER);
    }
    
    public static void styleSuccessButton(JButton button) {
        applyStyle(button, GREEN_PRIMARY, GREEN_HOVER);
    }
}
