# Inventory Management System

A Java Swing Desktop Application for managing inventory, orders, and reports.

## Prerequisites
1.  **JDK 8 or higher** installed.
2.  **XAMPP** (or any MySQL server) installed and running.
3.  **MySQL JDBC Driver** (`mysql-connector-j-8.x.jar`) added to your project's classpath.

## Database Setup
1.  Start **Apache** and **MySQL** in XAMPP Control Panel.
2.  Open your browser and go to `http://localhost/phpmyadmin`.
3.  Click on the **Import** tab.
4.  Choose the file `database_schema.sql` located in this project folder.
5.  Click **Go** to run the script.
    - This will create the `inventory_db` database and tables.
    - It will also insert default users: `admin` / `admin123` and `sales` / `sales123`.

## Running the Application
1.  Compile the code ensuring the JDBC driver is in the classpath.
2.  Run `com.inventory.ui.Main`.
3.  Login with the default credentials:
    - **Username**: `admin`
    - **Password**: `admin123`

## Features
- **Login**: Role-based access (Admin/Salesman).
- **Product Management**: Add products, view inventory.
- **Low Stock Notification**: Automatically warns when product quantity is below 5.
- **Order Processing**: Create orders, automatically deducts stock.
- **Reports**: View sales reports with total revenue.

## Customization
- To add a logo to the login screen, place a `logo.png` file in your source folder and update `LoginFrame.java` to load it.
