package com.inventory.ui;

import com.inventory.model.User;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private User user;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Inventory Management System - " + user.getRole() + ": " + user.getUsername());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // --- Header ---
        try {
            java.net.URL logoUrl = getClass().getResource("/logo.jpg");
            if (logoUrl != null) {
                setIconImage(new ImageIcon(logoUrl).getImage());
            }
        } catch (Exception e) {}
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 152, 219)); // Blue
        JLabel titleLabel = new JLabel("  Product Flow Tracker", JLabel.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(41, 128, 185)); // Darker Blue
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Sidebar ---
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(236, 240, 241)); // Light Grey/Blue
        sidebarPanel.setPreferredSize(new Dimension(150, 0));
        
        // Add Logo to Sidebar
        try {
            java.net.URL logoUrl = getClass().getResource("/logo.jpg");
            if (logoUrl != null) {
                ImageIcon originalIcon = new ImageIcon(logoUrl);
                Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));
                logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                logoLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); // Padding
                sidebarPanel.add(logoLabel);
            }
        } catch (Exception e) {
            System.err.println("Sidebar Logo Error: " + e.getMessage());
        }

        // --- Content Area ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        
        // --- Panels ---
        // Create instances
        BillingPanel billingPanel = new BillingPanel(user);
        ProductPanel productPanel = new ProductPanel(billingPanel);
        SupplierPanel supplierPanel = new SupplierPanel();
        ReportPanel reportPanel = new ReportPanel();
        ProfilePanel profilePanel = new ProfilePanel(user);
        CategoryPanel categoryPanel = new CategoryPanel();
        
        // Add to Card Layout
        // Add to CardLayout - Order matters for default view!
        // Add to CardLayout - Order matters for default view!
        contentPanel.add(productPanel, "Products"); // Default View
        contentPanel.add(billingPanel, "Billing");
        contentPanel.add(supplierPanel, "Suppliers");
        contentPanel.add(categoryPanel, "Categories");
        contentPanel.add(reportPanel, "Reports");
        contentPanel.add(profilePanel, "Profile");

        // --- Navigation Buttons ---
        addNavButton("Products", "Products", sidebarPanel, productPanel);
        addNavButton("Billing", "Billing", sidebarPanel, billingPanel);
        addNavButton("Suppliers", "Suppliers", sidebarPanel, supplierPanel);
        addNavButton("Categories", "Categories", sidebarPanel, categoryPanel);
        addNavButton("Reports", "Reports", sidebarPanel, reportPanel);
        addNavButton("Profile", "Profile", sidebarPanel, profilePanel);

        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        
        // Initial Logic
        if (user.getRole().equalsIgnoreCase("Salesman")) {
            // Logic for salesman (e.g. maybe can't see reports)
        }
    }

    private void addNavButton(String name, String cardName, JPanel sidebar, JPanel targetPanel) {
        JButton btn = new JButton(name);
        btn.setMaximumSize(new Dimension(150, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        UIStyle.styleButton(btn); // Apply Style
        
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
            // Auto-Refresh Logic
            if (targetPanel instanceof Refreshable) {
                ((Refreshable) targetPanel).refreshData();
            }
        });
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btn);
    }
}
