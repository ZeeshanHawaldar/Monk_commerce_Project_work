package com.monkcommerce.coupon.strategy;

import com.monkcommerce.coupon.model.Cart;

public class CouponResult {
    private final Cart updatedCart;
    private final double discountValue;

    public CouponResult(Cart updatedCart, double discountValue) {
        this.updatedCart = updatedCart;
        this.discountValue = discountValue;
    }

    public Cart getUpdatedCart() { return updatedCart; }
    public double getDiscountValue() { return discountValue; }
}
