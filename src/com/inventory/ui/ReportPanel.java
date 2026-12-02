package com.inventory.ui;

import com.inventory.service.ReportManager;
import javax.swing.*;
import java.awt.*;

public class ReportPanel extends JPanel {
    private ReportManager reportManager;
    private JTable reportTable;
    private JLabel totalLabel;

    public ReportPanel() {
        reportManager = new ReportManager();
        setLayout(new BorderLayout());

        JPanel controlPanel = new JPanel(new FlowLayout()); // Report Selection Buttons
        JButton salesReportBtn = new JButton("Sales Report");
        JButton inventoryReportBtn = new JButton("Inventory Report");
        JButton lowStockReportBtn = new JButton("Low Stock Report");
        
        UIStyle.styleButton(salesReportBtn);
        UIStyle.styleButton(inventoryReportBtn);
        UIStyle.styleDangerButton(lowStockReportBtn); // Red highlight for warning/low stock
        
        controlPanel.add(salesReportBtn);
        controlPanel.add(inventoryReportBtn);
        controlPanel.add(lowStockReportBtn);
        
        add(controlPanel, BorderLayout.NORTH);

        reportTable = new JTable();
        add(new JScrollPane(reportTable), BorderLayout.CENTER);
        
        totalLabel = new JLabel(" ", SwingConstants.CENTER); // Centered Label
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(totalLabel, BorderLayout.SOUTH);

        // Actions
        salesReportBtn.addActionListener(e -> {
            reportTable.setModel(reportManager.getSalesReportModel());
            TableStyler.styleTable(reportTable); // Apply Style
            totalLabel.setText("Total Business Sales: Rs. " + reportManager.getTotalSales());
        });
        
        inventoryReportBtn.addActionListener(e -> {
            reportTable.setModel(reportManager.getInventoryReportModel());
            TableStyler.styleTable(reportTable); // Apply Style
            totalLabel.setText("Current Inventory Status");
        });
        
        lowStockReportBtn.addActionListener(e -> {
            reportTable.setModel(reportManager.getLowStockReportModel());
            TableStyler.styleTable(reportTable); // Apply Style
            totalLabel.setText("Low Stock Warnings");
        });
        
        // Load default
        salesReportBtn.doClick();
    }
}
