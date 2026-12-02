package com.inventory.service;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    
    public static void checkAndFixSchema() {
        System.out.println("Checking database schema...");
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            
            Statement stmt = conn.createStatement();
            
            // 1. Check if 'products' table exists (if not, we might need to run the full schema, 
            // but let's assume it exists partialy)
            
            // 2. Check for 'supplier_id' in 'products'
            boolean hasSupplierIdResult = false;
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "products", "supplier_id")) {
                if (rs.next()) hasSupplierIdResult = true;
            }
            
            if (!hasSupplierIdResult) {
                System.out.println("Schema Fix: Adding 'supplier_id' column to 'products' table...");
                stmt.executeUpdate("ALTER TABLE products ADD COLUMN supplier_id INT");
                try {
                    stmt.executeUpdate("ALTER TABLE products ADD FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)");
                    System.out.println("Schema Fix: Foreign Key added.");
                } catch (SQLException e) {
                    System.err.println("Note: Could not add FK: " + e.getMessage());
                }
            }

            // 3. New Feature: Check for 'category' column
            boolean hasCategory = false;
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "products", "category")) {
                if (rs.next()) hasCategory = true;
            }

            if (!hasCategory) {
                 System.out.println("Schema Fix: Adding 'category' column...");
                 stmt.executeUpdate("ALTER TABLE products ADD COLUMN category VARCHAR(50)");
                 System.out.println("Schema Fix: 'category' column added.");
            }

            // 4. New Feature: Check for 'manufacture_date' column
            boolean hasDate = false;
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "products", "manufacture_date")) {
                if (rs.next()) hasDate = true;
            }

            if (!hasDate) {
                 System.out.println("Schema Fix: Adding 'manufacture_date' column...");
                 stmt.executeUpdate("ALTER TABLE products ADD COLUMN manufacture_date DATE");
                 System.out.println("Schema Fix: 'manufacture_date' column added.");
            }
            
            // 3. Remove 'supplier' column if it exists just to clean up (optional, safer to leave it)
             // boolean hasOldSupplier = false;
             // try (ResultSet rs = conn.getMetaData().getColumns(null, null, "products", "supplier")) {
             //    if (rs.next()) hasOldSupplier = true;
             // }
             // if (hasOldSupplier) { stmt.executeUpdate("ALTER TABLE products DROP COLUMN supplier"); }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
