package com.example.myapplication.models;

import java.io.Serializable;

public class CartItem implements Serializable {
    private String productId;
    private String name;
    private String imageUrl;
    private double price;
    private int qty;

    public CartItem(String productId, String name, String imageUrl, double price, int qty) {
        this.productId = productId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.price = price;
        this.qty = qty;
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public String getImageUrl() { return imageUrl; }
    public double getPrice() { return price; }
    public int getQty() { return qty; }

    public void setQty(int qty) { this.qty = Math.max(1, qty); }
    public double getLineTotal() { return price * qty; }
}
