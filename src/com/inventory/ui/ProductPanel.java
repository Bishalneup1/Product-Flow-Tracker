package com.inventory.ui;

import com.inventory.model.Product;
import com.inventory.service.InventoryManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {
    private InventoryManager inventoryManager;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, priceField, qtyField;
    private JComboBox<com.inventory.model.Supplier> supplierCombo;
    private JComboBox<String> categoryCombo;
    private JTextField dateField;
    private com.inventory.service.BillManager billManager;
    private BillingPanel billingPanel;
    
    // UI Helpers
    private final int COL_ID = 0;
    private final int COL_NAME = 1;
    private final int COL_CATEGORY = 2;
    private final int COL_PRICE = 3;
    private final int COL_QTY = 4;
    private final int COL_DATE = 5;
    private final int COL_ACTION = 6;

    public ProductPanel(BillingPanel billingPanel) {
        this.billingPanel = billingPanel;
        inventoryManager = new InventoryManager();
        billManager = new com.inventory.service.BillManager();
        setLayout(new BorderLayout());

        // Top: Add Product Form (Refactored to GridBagLayout)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Product"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        nameField = new JTextField(15);
        priceField = new JTextField(10);
        qtyField = new JTextField(10);
        supplierCombo = new JComboBox<>();
        categoryCombo = new JComboBox<>(new String[]{"General", "Electronics", "Groceries", "Clothing", "Others"});
        categoryCombo.setEditable(true);
        dateField = new JTextField(10);
        dateField.setToolTipText("YYYY-MM-DD");
        
        JButton addBtn = new JButton("Add Product");
        UIStyle.styleSuccessButton(addBtn);

        // Row 0: Name (Left) & Price (Right)
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(nameField, gbc);
        
        // Spacer Column
        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(Box.createHorizontalStrut(20), gbc);

        gbc.gridx = 3; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Price (Rs):"), gbc);
        gbc.gridx = 4; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(priceField, gbc);

        // Row 1: Category (Left) & Qty (Right)
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(categoryCombo, gbc);
        
        gbc.gridx = 3; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Qty:"), gbc);
        gbc.gridx = 4; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(qtyField, gbc);
        
        // Row 2: Supplier (Left) & Mfg Date (Right)
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Supplier:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(supplierCombo, gbc);
        loadSuppliers();

        gbc.gridx = 3; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Mfg Date:"), gbc);
        gbc.gridx = 4; gbc.gridy = 2; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(dateField, gbc);

        // Buttons Panel (Centered Add Button)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Center alignment
        JButton clearFormBtn = new JButton("Clear Form"); // Renamed to avoid conflict with search clear
        UIStyle.styleButton(clearFormBtn);      // Default Blue for Clear
        
        buttonPanel.add(addBtn);
        buttonPanel.add(clearFormBtn);

        // Events
        clearFormBtn.addActionListener(e -> {
            nameField.setText("");
            // Category might be a combo or text field depending on other logic, assuming field here based on context
            // checking view.. category is a JComboBox<String>
            if (categoryCombo != null) categoryCombo.setSelectedIndex(0); 
            priceField.setText("");
            qtyField.setText("");
            dateField.setText("");
        });

        // Top Container for form and its buttons
        JPanel formAndButtonsContainer = new JPanel();
        formAndButtonsContainer.setLayout(new BoxLayout(formAndButtonsContainer, BoxLayout.Y_AXIS));
        formAndButtonsContainer.add(formPanel);
        formAndButtonsContainer.add(buttonPanel); // Add the button panel below the form

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Products"));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton resetBtn = new JButton("Clear");
        
        UIStyle.styleButton(searchBtn);
        UIStyle.styleButton(resetBtn);

        searchPanel.add(new JLabel("Product Name or ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        // Main Top Container combining form/buttons and search
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.add(formAndButtonsContainer);
        topContainer.add(searchPanel);
        
        add(topContainer, BorderLayout.NORTH);

        // Search Events
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Product> results = inventoryManager.searchProducts(keyword);
                updateTable(results);
            } else {
                loadProducts();
            }
        });
        
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadProducts();
        });


        // Center: Product Table
        String[] columns = {"ID", "Name", "Category", "Price", "Qty", "Mfg Date", "Action"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Allow edit for Category (2) and Button (7)
                return column == COL_CATEGORY || column == COL_ACTION;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                if (column == COL_CATEGORY) {
                    String newCat = (String) aValue;
                    int id = (int) getValueAt(row, COL_ID);
                    if (inventoryManager.updateProductCategory(id, newCat)) {
                        super.setValueAt(newCat, row, column);
                        JOptionPane.showMessageDialog(null, "Category Updated!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Update Failed");
                    }
                } else {
                    super.setValueAt(aValue, row, column);
                }
            }
        };
        productTable = new JTable(tableModel);
        
        // 1. Apply Structural Styling
        TableStyler.styleTable(productTable);
        
        // 2. Apply Custom Red Highlight Renderer (Must come AFTER Styler to override or wrap)
        // We apply this to columns 0-6 (Standard data)
        javax.swing.table.DefaultTableCellRenderer lowStockRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                // Let super do the alignment/basic setup (which might be lost if we don't copy Styler logic or just set alignment here)
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Ensure Center Alignment (restore TableStyler look)
                setHorizontalAlignment(JLabel.CENTER);
                
                int qty = 0;
                try {
                    // Qty is at index 4
                    qty = Integer.parseInt(table.getValueAt(row, 4).toString());
                } catch (Exception e) {}

                if (qty < 10) {
                    c.setBackground(new Color(255, 200, 200)); 
                    c.setForeground(Color.RED);
                } else {
                     // Restore default colors based on selection
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        };

        // Apply to data columns
        for(int i=0; i<=5; i++) {
            productTable.getColumnModel().getColumn(i).setCellRenderer(lowStockRenderer);
        }
        
        // Instant Buy Action (Button in Table)
        productTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        productTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Events
        addBtn.addActionListener(e -> addProduct());

        // Initial Data Load
        loadSuppliers();
        loadProducts();
    }
    
    // ... (loadSuppliers same as before) ...
    private void loadSuppliers() {
        supplierCombo.removeAllItems();
        com.inventory.service.SupplierManager sm = new com.inventory.service.SupplierManager();
        List<com.inventory.model.Supplier> suppliers = sm.getAllSuppliers();
        for (com.inventory.model.Supplier s : suppliers) {
            supplierCombo.addItem(s);
        }
    }

    private void addProduct() {
        try {
            String name = nameField.getText().trim();
            String priceStr = priceField.getText().trim();
            String qtyStr = qtyField.getText().trim();
            com.inventory.model.Supplier selectedSupplier = (com.inventory.model.Supplier) supplierCombo.getSelectedItem();
            String category = (String) categoryCombo.getSelectedItem();
            String dateStr = dateField.getText().trim();
            
            // Validation
            if (name.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty() || selectedSupplier == null) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }
            if (!name.matches("[a-zA-Z\\s]+")) {
                JOptionPane.showMessageDialog(this, "Name must contain only letters!");
                return;
            }
            if (category != null && !category.matches("[a-zA-Z\\s]+")) {
                JOptionPane.showMessageDialog(this, "Category must contain only letters!");
                return;
            }

            double price = Double.parseDouble(priceStr);
            int qty = Integer.parseInt(qtyStr);
            
            // Date parsing
            java.util.Date mfgDate = null;
            if (!dateStr.isEmpty()) {
                mfgDate = java.sql.Date.valueOf(dateStr);
            }
            
            Product p = new Product(0, name, price, qty, selectedSupplier.getId(), selectedSupplier.getName(), category, mfgDate);
            
            // Use addOrMergeProduct instead of plain addProduct
            if (inventoryManager.addOrMergeProduct(p)) {
                JOptionPane.showMessageDialog(this, "Product Added/Updated Successfully!");
                loadProducts();
                clearForm(); 
            } else {
                JOptionPane.showMessageDialog(this, "Failed to Add Product");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Price or Quantity");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format (YYYY-MM-DD)");
        }
    }

    private void clearForm() {
        nameField.setText("");
        if (categoryCombo != null) categoryCombo.setSelectedIndex(0); 
        priceField.setText("");
        qtyField.setText("");
        dateField.setText("");
        if (supplierCombo.getItemCount() > 0) supplierCombo.setSelectedIndex(0);
    }

    private void loadProducts() {
        updateTable(inventoryManager.getAllProducts());
    }

    private void updateTable(List<Product> list) {
        tableModel.setRowCount(0);
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                p.getProductId(), 
                p.getProductName(), 
                p.getCategory(),
                p.getPrice(), 
                p.getQuantity(),
                p.getManufactureDate(),
                "Add to Cart"
            });
        }
    }
    
    // --- Inner Classes for Button Column ---
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setText("Add to Cart");
            setForeground(Color.WHITE);
            setBackground(new Color(46, 204, 113)); // Green
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int selectedRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            label = (value == null) ? "Add to Cart" : value.toString();
            button.setText(label);
            isPushed = true;
            selectedRow = row;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                // Perform Acton
                performInstantBuy(selectedRow);
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }

    private void performInstantBuy(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        
        int id = (int) tableModel.getValueAt(row, COL_ID);
        String name = (String) tableModel.getValueAt(row, COL_NAME);
        int currentQty = (int) tableModel.getValueAt(row, COL_QTY);
        double price = (double) tableModel.getValueAt(row, COL_PRICE);
        
        // Custom Dialog
        // Custom Dialog UI
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Header
        JLabel headerLabel = new JLabel("Add to Cart");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerLabel.setForeground(new Color(41, 128, 185)); // Blue theme
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(headerLabel, gbc);
        
        // Product Info
        gbc.gridy++; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        JLabel nameLabel = new JLabel("Product:");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(nameLabel, gbc);
        
        gbc.gridx = 1;
        JLabel nameVal = new JLabel(name);
        nameVal.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panel.add(nameVal, gbc);
        
        // Available Stock
        gbc.gridx = 0; gbc.gridy++;
        JLabel stockLabel = new JLabel("Available Instock:");
        stockLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stockLabel.setForeground(Color.GRAY);
        panel.add(stockLabel, gbc);
        
        gbc.gridx = 1;
        JLabel stockVal = new JLabel(String.valueOf(currentQty));
        stockVal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stockVal.setForeground(Color.GRAY);
        panel.add(stockVal, gbc);
        
        // Price
        gbc.gridx = 0; gbc.gridy++;
        JLabel priceLabel = new JLabel("Price/Unit:");
        priceLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(priceLabel, gbc);
        
        gbc.gridx = 1;
        JLabel priceVal = new JLabel("Rs. " + price);
        priceVal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(priceVal, gbc);

        // Separator
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        panel.add(new JSeparator(), gbc);

        // Input
        gbc.gridy++; gbc.gridwidth = 1;
        JLabel qtyLabel = new JLabel("Enter Quantity:");
        qtyLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(qtyLabel, gbc);
        
        gbc.gridx = 1;
        JTextField buyQtyField = new JTextField(5);
        buyQtyField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        buyQtyField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)), 
            BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        panel.add(buyQtyField, gbc);
        
        int result = JOptionPane.showConfirmDialog(null, panel, "Add to Cart",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            String qtyStr = buyQtyField.getText().trim();
            if (qtyStr.isEmpty()) return;
            
            try {
                int qtyToBuy = Integer.parseInt(qtyStr);
                
                if (qtyToBuy <= 0) {
                     JOptionPane.showMessageDialog(this, "Quantity must be positive!");
                     return;
                }
                if (qtyToBuy > currentQty) {
                     JOptionPane.showMessageDialog(this, "Not enough stock!");
                     return;
                }
                
                Product p = new Product(id, name, price, currentQty, 0, "", "", null); 
                // Add to Billing Panel
                billingPanel.addProductToBill(p, qtyToBuy);

            } catch (NumberFormatException e) {
                 JOptionPane.showMessageDialog(this, "Invalid Number!");
            }
        }
    }
}
