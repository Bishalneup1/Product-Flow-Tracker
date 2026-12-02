package com.inventory.model;

import java.util.Date;

public class Product {
    private int productId;
    private String productName;
    private double price;
    private int quantity;
    private int supplierId;
    private String supplierName;
    private String category;
    private Date manufactureDate;

    public Product(int productId, String productName, double price, int quantity, int supplierId, String supplierName, String category, Date manufactureDate) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.category = (category == null || category.isEmpty()) ? "General" : category;
        this.manufactureDate = manufactureDate;
    }

    // Overloaded constructor for backward compatibility or easier instantiation if date is null
    public Product(int productId, String productName, double price, int quantity, int supplierId, String supplierName, String category) {
        this(productId, productName, price, quantity, supplierId, supplierName, category, null);
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Date getManufactureDate() { return manufactureDate; }
    public void setManufactureDate(Date manufactureDate) { this.manufactureDate = manufactureDate; }
}
