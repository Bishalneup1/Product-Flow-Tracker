package com.inventory.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Standard XAMPP MySQL defaults
    private static final String URL = "jdbc:mysql://localhost:3306/inventory_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Default XAMPP password is empty

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found! Please add mysql-connector-j.jar to your classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Connection failed! Make sure XAMPP MySQL is running and database 'inventory_db' exists.");
            e.printStackTrace();
        }
        return conn;
    }
}
