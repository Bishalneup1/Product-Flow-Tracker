package com.inventory.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Bill {
    private int billId;
    private Date date;
    private double totalAmount;
    private String customerName; // Optional
    private double discountPercentage = 0.0;
    private List<BillItem> items;

    public Bill(int billId, Date date, String customerName) {
        this.billId = billId;
        this.date = date;
        this.customerName = customerName;
        this.items = new ArrayList<>();
    }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    public Date getDate() { return date; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public double getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(double discountPercentage) { this.discountPercentage = discountPercentage; }
    
    public List<BillItem> getItems() { return items; }
    
    public void addItem(BillItem item) {
        items.add(item);
        // Total is calculated dynamically now
    }

    public double getTotalAmount() {
        double subtotal = items.stream().mapToDouble(BillItem::calculateAmount).sum();
        return subtotal * (1 - (discountPercentage / 100.0));
    }
    
    public void setTotalAmount(double total) {
        this.totalAmount = total;
    }
}
