package com.inventory.service;

import com.inventory.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class InventoryManager {

    private static final int DEFAULT_THRESHOLD = 10;

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        // Filter out zero quantity products
        String query = "SELECT p.*, s.name as supplier_name FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.quantity > 0";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            if (conn == null) return products;

            while (rs.next()) {
                Product p = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"), // Fetched from JOIN
                    rs.getString("category"),
                    rs.getDate("manufacture_date")
                );
                products.add(p);
                checkLowStock(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public boolean addProduct(Product product) {
        String query = "INSERT INTO products (product_name, price, quantity, supplier_id, category, manufacture_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            if (conn == null) return false;

            pstmt.setString(1, product.getProductName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setInt(3, product.getQuantity());
            pstmt.setInt(4, product.getSupplierId());
            pstmt.setString(5, product.getCategory());
            
            if (product.getManufactureDate() != null) {
                pstmt.setDate(6, new java.sql.Date(product.getManufactureDate().getTime()));
            } else {
                pstmt.setNull(6, java.sql.Types.DATE);
            }
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addOrMergeProduct(Product product) {
        // 1. Check existence (Name + Price + Supplier)
        String checkQuery = "SELECT product_id, quantity FROM products WHERE product_name = ? AND price = ? AND supplier_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
             
             if (conn == null) return false;
             
             checkStmt.setString(1, product.getProductName());
             checkStmt.setDouble(2, product.getPrice());
             checkStmt.setInt(3, product.getSupplierId());
             
             ResultSet rs = checkStmt.executeQuery();
             if (rs.next()) {
                 // MERGE
                 int existingId = rs.getInt("product_id");
                 int currentQty = rs.getInt("quantity");
                 int newQty = currentQty + product.getQuantity();
                 
                 String updateQuery = "UPDATE products SET quantity = ? WHERE product_id = ?";
                 try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                     updateStmt.setInt(1, newQty);
                     updateStmt.setInt(2, existingId);
                     return updateStmt.executeUpdate() > 0;
                 }
             } else {
                 // ADD NEW
                 return addProduct(product);
             }
             
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check for low stock and notify locally (Console or Pop-up)
    // In a real app, this might trigger an email or a dashboard alert.
    private void checkLowStock(Product p) {
        if (p.getQuantity() < DEFAULT_THRESHOLD) {
            System.out.println("WARNING: Low stock for " + p.getProductName() + " (Qty: " + p.getQuantity() + " < " + DEFAULT_THRESHOLD + ")");
        }
    }
    
    // Explicit check method for UI to call if needed
    public List<String> getLowStockAlerts() {
        List<String> alerts = new ArrayList<>();
        for (Product p : getAllProducts()) {
            if (p.getQuantity() < DEFAULT_THRESHOLD) {
                alerts.add("Low Stock: " + p.getProductName() + " (Qty: " + p.getQuantity() + " < " + DEFAULT_THRESHOLD + ")");
            }
        }
        return alerts;
    }
    public List<Product> searchProducts(String keyword) {
        List<Product> products = new ArrayList<>();
        String query = "SELECT p.*, s.name as supplier_name FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                       "WHERE (p.product_name LIKE ? OR p.product_id LIKE ?) AND p.quantity > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            if (conn == null) return products;

            String likeTerm = "%" + keyword + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Product p = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("category"),
                    rs.getDate("manufacture_date")
                );
                products.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public boolean deleteProduct(int productId) {
        String query = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (conn == null) return false;
            pstmt.setInt(1, productId);
            
            try {
                int rows = pstmt.executeUpdate();
                return rows > 0;
            } catch (SQLException e) {
                // Likely FK constraint, just ignore
                System.out.println("Could not delete product " + productId + " (likely used in bills). It will be hidden via filters.");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProductCategory(int productId, String newCategory) {
        String query = "UPDATE products SET category = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (conn == null) return false;
            pstmt.setString(1, newCategory);
            pstmt.setInt(2, productId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProductStock(int productId, int quantityToDeduct) {
        // Transactional check
        String queryCheck = "SELECT quantity FROM products WHERE product_id = ?";
        String queryUpdate = "UPDATE products SET quantity = quantity - ? WHERE product_id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
             if (conn == null) return false;
             
             // 1. Check current stock
             try (PreparedStatement checkStmt = conn.prepareStatement(queryCheck)) {
                 checkStmt.setInt(1, productId);
                 ResultSet rs = checkStmt.executeQuery();
                 if (rs.next()) {
                     int currentQty = rs.getInt("quantity");
                     if (currentQty < quantityToDeduct) {
                         return false; // Not enough stock
                     }
                 } else {
                     return false; // Product not found
                 }
             }

             // 2. Deduct
             try (PreparedStatement updateStmt = conn.prepareStatement(queryUpdate)) {
                 updateStmt.setInt(1, quantityToDeduct);
                 updateStmt.setInt(2, productId);
                 return updateStmt.executeUpdate() > 0;
             }
             
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
