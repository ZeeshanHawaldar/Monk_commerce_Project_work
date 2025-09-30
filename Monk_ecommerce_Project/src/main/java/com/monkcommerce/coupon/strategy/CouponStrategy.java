package com.monkcommerce.coupon.strategy;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.Coupon;

public interface CouponStrategy {
    boolean isApplicable(Cart cart, Coupon coupon);
    CouponResult apply(Cart cart, Coupon coupon);
}
