package com.inventory.service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportManager {

    public javax.swing.table.DefaultTableModel getSalesReportModel() {
        String[] columns = {"Bill ID", "Date", "Customer", "Product", "Qty", "Price", "Gross", "Discount", "Net Total"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0);
        
        // Query fetches Bill Total and calculates Raw Total (Sum of item prices) to derive discount ratio
        String query = "SELECT b.bill_id, b.bill_date, b.customer_name, b.total_amount, " +
                       "p.product_name, bi.quantity, bi.price, " +
                       "(SELECT SUM(price * quantity) FROM bill_items WHERE bill_id = b.bill_id) as raw_bill_total " +
                       "FROM bills b " +
                       "JOIN bill_items bi ON b.bill_id = bi.bill_id " +
                       "JOIN products p ON bi.product_id = p.product_id " +
                       "ORDER BY b.bill_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            if (conn == null) return model;

            while (rs.next()) {
                double price = rs.getDouble("price");
                int qty = rs.getInt("quantity");
                double grossAmount = price * qty;
                
                double billFinalTotal = rs.getDouble("total_amount");
                double billRawTotal = rs.getDouble("raw_bill_total");
                
                // Calculate Net (Discounted) Item Total: Gross * (FinalBill / RawBill)
                double netItemTotal = grossAmount;
                if (billRawTotal > 0) {
                    netItemTotal = grossAmount * (billFinalTotal / billRawTotal);
                }
                
                double discountAmount = grossAmount - netItemTotal;
                
                model.addRow(new Object[]{
                    rs.getInt("bill_id"),
                    rs.getTimestamp("bill_date"),
                    rs.getString("customer_name"),
                    rs.getString("product_name"),
                    qty,
                    price,
                    String.format("%.2f", grossAmount),
                    String.format("%.2f", discountAmount),
                    String.format("%.2f", netItemTotal)
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return model;
    }

    
    public double getTotalSales() {
        String query = "SELECT SUM(total_amount) FROM bills";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public javax.swing.table.DefaultTableModel getInventoryReportModel() {
        String[] columns = {"Product ID", "Name", "Price (Rs)", "Quantity", "Supplier"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0);
        String query = "SELECT p.*, s.name as supplier_name FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.quantity > 0";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            if (conn == null) return model;

            while (rs.next()) {
                String supplierName = rs.getString("supplier_name");
                if (supplierName == null) supplierName = "N/A";
                
                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    supplierName
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return model;
    }
    
    public javax.swing.table.DefaultTableModel getLowStockReportModel() {
        String[] columns = {"Product ID", "Name", "Quantity"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0);
        // Use default threshold 10, but hide 0 (deleted)
        String query = "SELECT * FROM products WHERE quantity > 0 AND quantity < 10"; 

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            if (conn == null) return model;

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return model;
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String query = "SELECT DISTINCT category FROM products";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String c = rs.getString(1);
                if (c != null && !c.isEmpty()) categories.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    public javax.swing.table.DefaultTableModel getCategoryReportModel(String category) {
        String[] columns = {"ID", "Name", "Category", "Price", "Qty", "Supplier", "Mfg Date"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0);
        String query = "SELECT p.*, s.name as supplier_name FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.category = ? AND p.quantity > 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            if (conn == null) return model;
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getString("supplier_name"),
                    rs.getDate("manufacture_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return model;
    }
}
