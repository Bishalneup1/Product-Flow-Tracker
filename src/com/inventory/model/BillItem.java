package com.inventory.model;

public class BillItem {
    private int id;
    private Product product;
    private int quantity;
    private double price; // Store price at time of sale

    public BillItem(int id, Product product, int quantity) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.price = product.getPrice();
    }

    public int getId() { return id; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }

    public double calculateAmount() {
        return price * quantity;
    }
}
