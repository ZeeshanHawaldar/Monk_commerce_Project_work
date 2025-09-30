package com.monkcommerce.coupon.model;

import java.util.ArrayList;
import java.util.List;

public class Cart {
    private List<CartItem> items = new ArrayList<>();

    public Cart() {}
    public Cart(List<CartItem> items) { this.items = items; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double totalPrice() {
        return items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
    }

    public double totalDiscount() {
        return items.stream().mapToDouble(CartItem::getTotalDiscount).sum();
    }
}
