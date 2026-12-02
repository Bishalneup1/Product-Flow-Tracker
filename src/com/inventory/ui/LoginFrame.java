package com.inventory.ui;

import com.inventory.model.User;
import com.inventory.service.LoginManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private LoginManager loginManager;

    public LoginFrame() {
        loginManager = new LoginManager();
        
        setTitle("Inventory System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header / Logo area
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(new Color(52, 152, 219)); // Blue
        try {
            java.net.URL logoUrl = getClass().getResource("/logo.jpg");
            if (logoUrl != null) {
                ImageIcon logoIcon = new ImageIcon(logoUrl);
                setIconImage(logoIcon.getImage());
                
                // Add logo to header
                JLabel logoLabel = new JLabel(logoIcon);
                headerPanel.add(logoLabel);
            }
        } catch (Exception e) {
            System.err.println("Could not load logo: " + e.getMessage());
        }

        JLabel titleLabel = new JLabel("Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        add(headerPanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        userField = new JTextField(15); // Smaller column count
        formPanel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        passField = new JPasswordField(15);
        formPanel.add(passField, gbc);

        JButton loginButton = new JButton("Login");
        UIStyle.styleButton(loginButton); // Apply UIStyle
        loginButton.addActionListener(this::handleLogin);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(loginButton, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    private void handleLogin(ActionEvent e) {
        String user = userField.getText();
        String pass = new String(passField.getPassword());

        User loggedInUser = loginManager.validateCredentials(user, pass);
        if (loggedInUser != null) {
            JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + loggedInUser.getRole());
            new DashboardFrame(loggedInUser).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
