package com.inventory.ui;

import com.inventory.model.User;
import com.inventory.service.LoginManager;
import javax.swing.*;
import java.awt.*;

public class ProfilePanel extends JPanel {
    private User user;
    private LoginManager loginManager;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public ProfilePanel(User user) {
        this.user = user;
        this.loginManager = new LoginManager();
        setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder(null, "Update Profile", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(new JLabel("New Username:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(user.getUsername(), 15);
        centerPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        centerPanel.add(new JLabel("New Password:"), gbc);
        
        gbc.gridx = 1;
        passwordField = new JPasswordField(user.getPassword(), 15);
        centerPanel.add(passwordField, gbc);
        
        // Update Button
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2; // Span across 2 columns to center button
        gbc.anchor = GridBagConstraints.CENTER;
        JButton updateBtn = new JButton("Update Profile");
        UIStyle.styleButton(updateBtn);
        
        updateBtn.addActionListener(e -> updateProfile());
        centerPanel.add(updateBtn, gbc);

        // Wrapper to center the form
        JPanel wrapper = new JPanel(new GridBagLayout()); // Use GridBag for perfect center
        wrapper.add(centerPanel);
        
        add(wrapper, BorderLayout.CENTER);
    }

    private void updateProfile() {
        String newName = usernameField.getText().trim();
        String newPass = new String(passwordField.getPassword());

        if (newName.isEmpty() || newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password cannot be empty.");
            return;
        }

        if (loginManager.updateUserCredentials(user.getUserId(), newName, newPass)) {
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!\nPlease login again.");
            // Update local user object
            user.setUsername(newName);
            user.setPassword(newPass);
        } else {
            JOptionPane.showMessageDialog(this, "Update Failed.");
        }
    }
}
