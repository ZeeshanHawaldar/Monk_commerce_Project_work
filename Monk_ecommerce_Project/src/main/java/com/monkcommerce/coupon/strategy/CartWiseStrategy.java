package com.monkcommerce.coupon.strategy;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.CartItem;
import com.monkcommerce.coupon.model.Coupon;

import java.util.Map;

public class CartWiseStrategy implements CouponStrategy {

    @Override
    public boolean isApplicable(Cart cart, Coupon coupon) {
        Map<String, Object> d = coupon.getDetails();
        double threshold = ((Number)d.getOrDefault("threshold", 0)).doubleValue();
        return cart.totalPrice() > threshold;
    }

    @Override
    public CouponResult apply(Cart cart, Coupon coupon) {
        Map<String, Object> d = coupon.getDetails();
        double discountPercent = ((Number)d.getOrDefault("discount", 0)).doubleValue();
        double total = cart.totalPrice();

        double discountValue = total * (discountPercent / 100.0);
        if (total <= 0) return new CouponResult(cart, 0.0);
        for (CartItem item : cart.getItems()) {
            double itemShare = (item.totalPrice() / total);
            double itemDiscount = discountValue * itemShare;
            item.setTotalDiscount(round(item.getTotalDiscount() + itemDiscount));
        }
        return new CouponResult(cart, round(discountValue));
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
