package com.inventory.ui;

import com.inventory.service.ReportManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CategoryPanel extends JPanel {
    private ReportManager reportManager;
    private JTable productTable;
    private JLabel totalLabel;
    private JComboBox<String> categoryCombo;

    public CategoryPanel() {
        reportManager = new ReportManager();
        setLayout(new BorderLayout());

        // Top Panel: Filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Filter by Category"));
        
        categoryCombo = new JComboBox<>();
        categoryCombo.addItem("Select Category..."); 
        
        // 1. Add Default Categories
        String[] defaults = {"General", "Electronics", "Groceries", "Clothing", "Others"};
        for (String d : defaults) {
            categoryCombo.addItem(d);
        }
        
        // 2. Load Custom Categories
        List<String> categories = reportManager.getAllCategories();
        for (String c : categories) {
             boolean isDefault = false;
             for (String d : defaults) {
                 if (d.equalsIgnoreCase(c)) {
                     isDefault = true;
                     break; 
                 }
             }
             if (!isDefault) {
                 categoryCombo.addItem(c);
             }
        }
        
        JButton filterBtn = new JButton("Detailed View");
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryCombo);
        topPanel.add(filterBtn);
        
        add(topPanel, BorderLayout.NORTH);

        // Center: Table
        productTable = new JTable();
        TableStyler.styleTable(productTable);
        add(new JScrollPane(productTable), BorderLayout.CENTER);
        
        // South: Info
        totalLabel = new JLabel("Select a category to view details.");
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(totalLabel, BorderLayout.SOUTH);

        // Actions
        filterBtn.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if (selected == null || selected.equals("Select Category...")) {
                JOptionPane.showMessageDialog(this, "Please select a category.");
            } else {
                productTable.setModel(reportManager.getCategoryReportModel(selected));
                TableStyler.styleTable(productTable); // Re-apply column styling
                totalLabel.setText("Showing products for: " + selected);
            }
        });
    }
}
