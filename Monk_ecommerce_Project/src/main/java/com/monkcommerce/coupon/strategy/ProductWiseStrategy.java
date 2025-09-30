package com.monkcommerce.coupon.strategy;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.CartItem;
import com.monkcommerce.coupon.model.Coupon;

import java.util.Map;

public class ProductWiseStrategy implements CouponStrategy {
    @Override
    public boolean isApplicable(Cart cart, Coupon coupon) {
        Map<String, Object> d = coupon.getDetails();
        Number pidNum = (Number)d.get("product_id");
        if (pidNum == null) return false;
        long pid = pidNum.longValue();
        return cart.getItems().stream().anyMatch(i -> i.getProductId() == pid && i.getQuantity() > 0);
    }

    @Override
    public CouponResult apply(Cart cart, Coupon coupon) {
        Map<String, Object> d = coupon.getDetails();
        long pid = ((Number)d.get("product_id")).longValue();
        double discountPercent = ((Number)d.getOrDefault("discount", 0)).doubleValue();

        double discountValue = 0.0;
        for (CartItem item : cart.getItems()) {
            if (item.getProductId() == pid) {
                double itemDiscount = item.totalPrice() * (discountPercent / 100.0);
                item.setTotalDiscount(round(item.getTotalDiscount() + itemDiscount));
                discountValue += itemDiscount;
            }
        }
        return new CouponResult(cart, round(discountValue));
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
