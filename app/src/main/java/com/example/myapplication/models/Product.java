package com.example.myapplication.models;

import com.google.gson.annotations.SerializedName;

public class Product {
    @SerializedName("_id")
    private String _id;

    private String name;
    private String description;
    private double price;

    @SerializedName("imageUrl")
    private String imageUrl;

    private String category;
    private int countInStock;
    private String createdAt;
    private String updatedAt;

    // Getters
    public String get_id() {
        return _id;
    }

    public String getId() {
        return _id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCategory() {
        return category;
    }

    public int getCountInStock() {
        return countInStock;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    // Setters (nếu cần)
    public void set_id(String _id) {
        this._id = _id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCountInStock(int countInStock) {
        this.countInStock = countInStock;
    }
}