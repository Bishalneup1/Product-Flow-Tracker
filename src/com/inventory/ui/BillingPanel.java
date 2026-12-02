package com.inventory.ui;

import com.inventory.model.*;
import com.inventory.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class BillingPanel extends JPanel implements Refreshable {
    private InventoryManager inventoryManager;
    private BillManager billManager;
    private JComboBox<String> productCombo;
    private JTextField qtyField;
    private JTextField customerField;
    private JTextArea billSummary;
    private Bill currentBill;
    private List<Product> productList;
    private User user;

    public void addProductToBill(Product p, int qty) {
        boolean merged = false;
        for (BillItem item : currentBill.getItems()) {
            if (item.getProduct().getProductId() == p.getProductId()) {
                item.setQuantity(item.getQuantity() + qty);
                merged = true;
                break;
            }
        }
        
        if (!merged) {
            BillItem item = new BillItem(0, p, qty);
            currentBill.addItem(item);
        }
        updateSummary();
        JOptionPane.showMessageDialog(this, "Added to Bill: " + p.getProductName() + " x" + qty);
    }

    public BillingPanel(User user) {
        this.user = user;
        inventoryManager = new InventoryManager();
        billManager = new BillManager();
        initNewBill();

        setLayout(new BorderLayout());

        // Top: Selection
        JPanel formPanel = new JPanel(new GridLayout(2, 1));
        
        // Row 1: Customer
        JPanel custPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customerField = new JTextField(15);
        custPanel.add(new JLabel("Customer Name:"));
        custPanel.add(customerField);
        
        // Row 2: Product Selection
        JPanel productPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        productCombo = new JComboBox<>();
        refreshData();
        qtyField = new JTextField(5);
        JButton addBtn = new JButton("Add to Bill");
        
        productPanel.add(new JLabel("Product:"));
        productPanel.add(productCombo);
        productPanel.add(new JLabel("Qty:"));
        productPanel.add(qtyField);
        productPanel.add(addBtn);
        
        formPanel.add(custPanel);
        formPanel.add(productPanel);

        add(formPanel, BorderLayout.NORTH);

        // Discount Panel
        JPanel discountPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        discountPanel.add(new JLabel("Discount:"));
        JButton[] discBtns = {new JButton("5%"), new JButton("10%"), new JButton("20%"), new JButton("30%")};
        for (JButton btn : discBtns) {
            btn.addActionListener(e -> {
                String text = btn.getText().replace("%", "");
                double val = Double.parseDouble(text);
                currentBill.setDiscountPercentage(val);
                updateSummary();
            });
            discountPanel.add(btn);
        }
        
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.add(discountPanel, BorderLayout.NORTH);
        
        // Center: Summary
        billSummary = new JTextArea();
        billSummary.setFont(new Font("Monospaced", Font.PLAIN, 12));
        billSummary.setEditable(false);
        centerContainer.add(new JScrollPane(billSummary), BorderLayout.CENTER);
        
        add(centerContainer, BorderLayout.CENTER);
        
        // Bottom: Action
        JButton submitBtn = new JButton("Generate Bill");
        JButton printBtn = new JButton("Print");
        
        UIStyle.styleSuccessButton(submitBtn);
        UIStyle.styleButton(printBtn);
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(submitBtn);
        bottomPanel.add(printBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        printBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Printing Bill...\n(Sent to Printer)"));

        // Events
        UIStyle.styleButton(addBtn);
        addBtn.addActionListener(e -> addItem());
        submitBtn.addActionListener(e -> submitBill());
        
        // Style Discount Buttons
        for (Component c : discountPanel.getComponents()) {
            if (c instanceof JButton) {
                UIStyle.styleButton((JButton) c);
            }
        }
    }

    private void initNewBill() {
        currentBill = new Bill(0, new Date(), "");
        if (customerField != null) customerField.setText("");
        if (billSummary != null) billSummary.setText("");
    }

    @Override
    public void refreshData() {
        productList = inventoryManager.getAllProducts();
        productCombo.removeAllItems();
        for (Product p : productList) {
            productCombo.addItem(p.getProductName() + " (Rs. " + p.getPrice() + ")");
        }
    }

    private void addItem() {
        try {
            int selectedIndex = productCombo.getSelectedIndex();
            if (selectedIndex < 0) return;
            
            Product p = productList.get(selectedIndex);
            int qty = Integer.parseInt(qtyField.getText());
            
            if (qty <= 0) {
                 JOptionPane.showMessageDialog(this, "Quantity must be a positive integer!");
                 return;
            }

            if (qty > p.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Not enough stock! Available: " + p.getQuantity());
                return;
            }

            BillItem item = new BillItem(0, p, qty);
            currentBill.addItem(item);
            
            updateSummary();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Quantity");
        }
    }

    private void updateSummary() {
        StringBuilder sb = new StringBuilder();
        String line = "------------------------------------------------\n";
        String doubleLine = "================================================\n";
        
        // Header
        sb.append(doubleLine);
        sb.append(String.format("%30s\n", "INVENTORY MART"));
        sb.append(String.format("%32s\n", "Kathmandu, Nepal"));
        sb.append(String.format("%30s\n", "Tel: 01-4444444"));
        sb.append(doubleLine);
        
        // Metadata
        String custName = customerField.getText().trim();
        sb.append(" Bill No: ").append(currentBill.getBillId() == 0 ? "N/A" : String.format("%03d", currentBill.getBillId())).append("\n");
        sb.append(" Customer: ").append(custName.isEmpty() ? "Walk-in" : custName).append("\n");
        sb.append(" Date: ").append(currentBill.getDate()).append("\n");
        sb.append(line);
        
        // Items Header
        sb.append(String.format(" %-20s %5s %10s %10s\n", "Item", "Qty", "Rate", "Amount"));
        sb.append(line);
        
        // Items
        for (BillItem item : currentBill.getItems()) {
            sb.append(String.format(" %-20s %5d %10.2f %10.2f\n", 
                item.getProduct().getProductName(), 
                item.getQuantity(), 
                item.getProduct().getPrice(),
                item.calculateAmount()));
        }
        sb.append(line);
        
        // Totals
        double subtotal = currentBill.getItems().stream().mapToDouble(BillItem::calculateAmount).sum();
        double discount = subtotal * (currentBill.getDiscountPercentage() / 100.0);
        double netTotal = subtotal - discount;
        
        sb.append(String.format(" %35s %10.2f\n", "Sub Total:", subtotal));
        if (discount > 0) {
             sb.append(String.format(" %35s %10.2f\n", "Discount (" + (int)currentBill.getDiscountPercentage() + "%):", -discount));
        }
        sb.append(line);
        sb.append(String.format(" %35s %10.2f\n", "GRAND TOTAL:", netTotal));
        sb.append(doubleLine);
        sb.append(String.format("%35s\n", "THANK YOU FOR SHOPPING!"));
        
        billSummary.setText(sb.toString());
    }

    private void submitBill() {
        if (currentBill.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bill is empty!");
            return;
        }
        
        String custName = customerField.getText().trim();
        if (custName.isEmpty()) {
            custName = "Walk-in";
        }
        
        if (!custName.matches("[a-zA-Z\\s\\-]+")) { // Allow alphabets, spaces, hyphens
             JOptionPane.showMessageDialog(this, "Customer Name must contain alphabets only!");
             return;
        }
        
        currentBill.setCustomerName(custName);

        if (billManager.createBill(currentBill)) {
            JOptionPane.showMessageDialog(this, "Bill Generated Successfully!\nBill No: " + String.format("%03d", currentBill.getBillId()) + "\nTotal: Rs. " + String.format("%.2f", currentBill.getTotalAmount()));
            initNewBill(); // Reset
            refreshData(); // Refresh stock
        } else {
            JOptionPane.showMessageDialog(this, "Billing Failed.");
        }
    }
}
