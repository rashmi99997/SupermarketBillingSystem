package com.supermarket.model;

import java.math.BigDecimal;

/**
 * Represents a supermarket product with its ID, name, unit price, and available stock.
 */
public class Product {

    private int productId;
    private String productName;
    private BigDecimal price;
    private int stockQuantity;

    public Product(int productId, String productName, BigDecimal price, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Reduces available stock by the specified quantity after a completed bill.
     */
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reduction quantity must be positive.");
        }
        if (quantity > stockQuantity) {
            throw new IllegalStateException("Cannot reduce stock below zero for " + productName);
        }
        this.stockQuantity -= quantity;
    }

    /**
     * Used by JComboBox to display a readable product summary in the dropdown.
     */
    @Override
    public String toString() {
        return String.format("%d - %s ($%.2f | Stock: %d)",
                productId, productName, price, stockQuantity);
    }
}
