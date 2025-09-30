package com.monkcommerce.coupon.strategy;

import java.util.Locale;

public class CouponStrategyFactory {
    public static CouponStrategy getStrategy(String type) {
        if (type == null) throw new IllegalArgumentException("type required");
        switch (type.toLowerCase(Locale.ROOT)) {
            case "cart-wise": return new CartWiseStrategy();
            case "product-wise": return new ProductWiseStrategy();
            case "bxgy": return new BxGyStrategy();
            default: throw new IllegalArgumentException("Unknown coupon type: " + type);
        }
    }
}
