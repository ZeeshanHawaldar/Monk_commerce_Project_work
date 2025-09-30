package com.monkcommerce.coupon.model;

import java.util.List;

public class CartResult {
    private List<CartItem> items;
    private double totalPrice;
    private double totalDiscount;
    private double finalPrice;

    public CartResult() {}
    public CartResult(List<CartItem> items, double totalPrice, double totalDiscount, double finalPrice) {
        this.items = items; this.totalPrice = totalPrice; this.totalDiscount = totalDiscount; this.finalPrice = finalPrice;
    }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public double getTotalDiscount() { return totalDiscount; }
    public void setTotalDiscount(double totalDiscount) { this.totalDiscount = totalDiscount; }
    public double getFinalPrice() { return finalPrice; }
    public void setFinalPrice(double finalPrice) { this.finalPrice = finalPrice; }
}
