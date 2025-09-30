package com.monkcommerce.coupon.strategy;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.CartItem;
import com.monkcommerce.coupon.model.Coupon;

import java.util.*;
import java.util.stream.Collectors;

public class BxGyStrategy implements CouponStrategy {
    @Override
    public boolean isApplicable(Cart cart, Coupon coupon) {
        Map<String, Object> d = coupon.getDetails();
        List<Map<String, Object>> buyList = (List<Map<String, Object>>) d.getOrDefault("buy_products", Collections.emptyList());
        if (buyList.isEmpty()) return false;

        int requiredBuyUnits = buyList.stream()
                .mapToInt(m -> ((Number)m.getOrDefault("quantity", 1)).intValue())
                .sum();

        int totalBuyUnitsPresent = 0;
        Set<Long> buyPids = buyList.stream().map(m -> ((Number)m.get("product_id")).longValue()).collect(Collectors.toSet());
        for (CartItem it : cart.getItems()) {
            if (buyPids.contains(it.getProductId())) totalBuyUnitsPresent += it.getQuantity();
        }
        return totalBuyUnitsPresent >= requiredBuyUnits;
    }

    @Override
    public CouponResult apply(Cart cart, Coupon coupon) {
        Map<String, Object> d = coupon.getDetails();
        List<Map<String, Object>> buyList = (List<Map<String, Object>>) d.getOrDefault("buy_products", Collections.emptyList());
        List<Map<String, Object>> getList = (List<Map<String, Object>>) d.getOrDefault("get_products", Collections.emptyList());
        int repetitionLimit = ((Number) d.getOrDefault("repetition_limit", 1)).intValue();

        int requiredBuyUnits = buyList.stream()
                .mapToInt(m -> ((Number)m.getOrDefault("quantity", 1)).intValue())
                .sum();

        Map<Long, Integer> buyCartQty = new HashMap<>();
        for (Map<String, Object> m : buyList) buyCartQty.put(((Number)m.get("product_id")).longValue(), 0);

        for (CartItem it : cart.getItems()) {
            if (buyCartQty.containsKey(it.getProductId())) {
                buyCartQty.put(it.getProductId(), buyCartQty.get(it.getProductId()) + it.getQuantity());
            }
        }
        int totalBuyUnitsPresent = buyCartQty.values().stream().mapToInt(Integer::intValue).sum();
        int possibleReps = totalBuyUnitsPresent / requiredBuyUnits;
        int repeat = Math.min(possibleReps, repetitionLimit);

        Map<Long, Integer> getEligible = new LinkedHashMap<>();
        for (Map<String, Object> m : getList) {
            long pid = ((Number)m.get("product_id")).longValue();
            int q = ((Number)m.getOrDefault("quantity", 1)).intValue();
            getEligible.put(pid, getEligible.getOrDefault(pid, 0) + q * repeat);
        }

        double discountValue = 0.0;
        for (CartItem it : cart.getItems()) {
            long pid = it.getProductId();
            if (getEligible.containsKey(pid) && getEligible.get(pid) > 0) {
                int freeAllowed = getEligible.get(pid);
                int freeCount = Math.min(freeAllowed, it.getQuantity());
                double disc = freeCount * it.getPrice();
                it.setTotalDiscount(round(it.getTotalDiscount() + disc));
                discountValue += disc;
                getEligible.put(pid, freeAllowed - freeCount);
            }
        }

        return new CouponResult(cart, round(discountValue));
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
