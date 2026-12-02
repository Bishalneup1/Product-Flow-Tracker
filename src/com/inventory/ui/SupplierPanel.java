package com.inventory.ui;

import com.inventory.model.Supplier;
import com.inventory.service.SupplierManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SupplierPanel extends JPanel {
    private SupplierManager supplierManager;
    private JTable supplierTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, contactField, addressField;

    public SupplierPanel() {
        supplierManager = new SupplierManager();
        setLayout(new BorderLayout());

        nameField = new JTextField(10);
        contactField = new JTextField(10);
        addressField = new JTextField(15);
        
        // Input Panel with GridBagLayout
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(nameField, gbc);

        // Contact
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(contactField, gbc);

        // Address
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(addressField, gbc);

        // Add Button
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton addBtn = new JButton("Add Supplier");
        UIStyle.styleSuccessButton(addBtn); // Applied UIStyle
        inputPanel.add(addBtn, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Center: Supplier Table
        String[] columns = {"ID", "Name", "Contact", "Address"};
        tableModel = new DefaultTableModel(columns, 0);
        supplierTable = new JTable(tableModel);
        TableStyler.styleTable(supplierTable);
        add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        // Events
        addBtn.addActionListener(e -> addSupplier());

        // Initial Data Load
        loadSuppliers();
    }

    private void addSupplier() {
        String name = nameField.getText();
        String contact = contactField.getText();
        String address = addressField.getText();

        if (name.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Contact are required.");
            return;
        }

        if (name.length() < 3) {
            JOptionPane.showMessageDialog(this, "Name must be at least 3 characters.");
            return;
        }

        if (!name.matches("[a-zA-Z\\s]+")) {
            JOptionPane.showMessageDialog(this, "Name must contain alphabets only.");
            return;
        }

        if (!address.matches("[a-zA-Z\\s]+")) {
            JOptionPane.showMessageDialog(this, "Address must contain alphabets only.");
            return;
        }

        // Validate Contact (start with 97 or 98, exact 10 digits)
        if (!contact.matches("(97|98)\\d{8}")) {
            JOptionPane.showMessageDialog(this, "Contact number must be 10 digits and start with 97 or 98.");
            return;
        }

        Supplier s = new Supplier(0, name, contact, address);
        if (supplierManager.addSupplier(s)) {
            JOptionPane.showMessageDialog(this, "Supplier Added Successfully!");
            loadSuppliers(); // Refresh Table
            nameField.setText("");
            contactField.setText("");
            addressField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to Add Supplier");
        }
    }

    private void loadSuppliers() {
        tableModel.setRowCount(0);
        List<Supplier> list = supplierManager.getAllSuppliers();
        for (Supplier s : list) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getContact(), s.getAddress()});
        }
    }
}
