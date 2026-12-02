package com.inventory.service;

import com.inventory.model.Bill;
import com.inventory.model.BillItem;
import java.sql.*;
import java.util.List;

public class BillManager {

    public boolean createBill(Bill bill) {
        String insertBillSQL = "INSERT INTO bills (bill_date, total_amount, customer_name) VALUES (NOW(), ?, ?)";
        String insertItemSQL = "INSERT INTO bill_items (bill_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        String updateStockSQL = "UPDATE products SET quantity = quantity - ? WHERE product_id = ?";

        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false); // Start Transaction

            // 1. Insert Bill
            PreparedStatement pstmtBill = conn.prepareStatement(insertBillSQL, Statement.RETURN_GENERATED_KEYS);
            pstmtBill.setDouble(1, bill.getTotalAmount());
            pstmtBill.setString(2, bill.getCustomerName() != null ? bill.getCustomerName() : "Walk-in");
            pstmtBill.executeUpdate();
            
            ResultSet rsKeys = pstmtBill.getGeneratedKeys();
            int billId = 0;
            if (rsKeys.next()) {
                billId = rsKeys.getInt(1);
                bill.setBillId(billId); // Capture generated ID
            } else {
                throw new SQLException("Creating bill failed, no ID obtained.");
            }

            // 2. Insert Items and Update Stock
            PreparedStatement pstmtItem = conn.prepareStatement(insertItemSQL);
            PreparedStatement pstmtStock = conn.prepareStatement(updateStockSQL);
            
            List<Integer> productsToDelete = new java.util.ArrayList<>();

            for (BillItem item : bill.getItems()) {
                // Add Item
                pstmtItem.setInt(1, billId);
                pstmtItem.setInt(2, item.getProduct().getProductId());
                pstmtItem.setInt(3, item.getQuantity());
                pstmtItem.setDouble(4, item.getPrice());
                pstmtItem.addBatch();
                
                // Update Stock
                pstmtStock.setInt(1, item.getQuantity());
                pstmtStock.setInt(2, item.getProduct().getProductId());
                pstmtStock.addBatch();
                
                // Check if stock hits zero
                int remaining = item.getProduct().getQuantity() - item.getQuantity();
                if (remaining <= 0) {
                    productsToDelete.add(item.getProduct().getProductId());
                }
            }
            
            pstmtItem.executeBatch();
            pstmtStock.executeBatch();
            
            // Auto-Remove Zero Quantity Products
            if (!productsToDelete.isEmpty()) {
                String deleteSQL = "DELETE FROM products WHERE product_id = ?";
                try (PreparedStatement pstmtDelete = conn.prepareStatement(deleteSQL)) {
                    for (int pid : productsToDelete) {
                        pstmtDelete.setInt(1, pid);
                        pstmtDelete.addBatch();
                    }
                    pstmtDelete.executeBatch();
                } catch (SQLException ignored) {
                    // Ignore FK failures, product will remain with 0 qty but hidden by filters
                }
            }

            conn.commit(); // Commit Transaction
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                conn.rollback(); // Rollback on error
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
