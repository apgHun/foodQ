package com.foodq.app;

public class OrderItemModel {
    private String itemId;
    private String name;
    private double price;
    private long qty;
    private double subtotal;

    public OrderItemModel() {}

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public long getQty() { return qty; }
    public void setQty(long qty) { this.qty = qty; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
