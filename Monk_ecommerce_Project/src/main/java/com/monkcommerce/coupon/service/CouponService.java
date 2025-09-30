package com.monkcommerce.coupon.service;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.Coupon;
import com.monkcommerce.coupon.repo.CouponRepository;
import com.monkcommerce.coupon.strategy.CouponResult;
import com.monkcommerce.coupon.strategy.CouponStrategy;
import com.monkcommerce.coupon.strategy.CouponStrategyFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CouponService {
    private final CouponRepository repo;

    public CouponService(CouponRepository repo) {
        this.repo = repo;
    }

    public Coupon createCoupon(Coupon coupon) {
        return repo.save(coupon);
    }

    public Optional<Coupon> getCoupon(long id) {
        return repo.findById(id);
    }

    public List<Coupon> listAll() {
        return repo.findAll();
    }

    public List<Map<String, Object>> applicableCoupons(Cart cart) {
        LocalDate today = LocalDate.now();
        List<Map<String,Object>> res = new ArrayList<>();
        for (Coupon c : repo.findAll()) {
            if (c.getValidTill() != null && c.getValidTill().isBefore(today)) continue;
            CouponStrategy strat = CouponStrategyFactory.getStrategy(c.getType());
            if (strat.isApplicable(cart, c)) {
                CouponResult r = strat.apply(cloneCart(cart), c);
                Map<String,Object> m = new HashMap<>();
                m.put("coupon_id", c.getId());
                m.put("type", c.getType());
                m.put("discount", r.getDiscountValue());
                res.add(m);
            }
        }
        return res;
    }

    public Map<String,Object> applyCoupon(long couponId, Cart cart) {
        Optional<Coupon> oc = repo.findById(couponId);
        if (oc.isEmpty()) throw new NoSuchElementException("coupon not found");
        Coupon c = oc.get();
        LocalDate today = LocalDate.now();
        if (c.getValidTill() != null && c.getValidTill().isBefore(today))
            throw new IllegalStateException("coupon expired");

        CouponStrategy strat = CouponStrategyFactory.getStrategy(c.getType());
        if (!strat.isApplicable(cart, c)) throw new IllegalStateException("coupon not applicable");

        var result = strat.apply(cart, c);
        Map<String, Object> out = new HashMap<>();
        out.put("updated_cart", cart);
        out.put("total_price", round(cart.totalPrice()));
        out.put("total_discount", round(cart.totalDiscount()));
        out.put("final_price", round(cart.totalPrice() - cart.totalDiscount()));
        return out;
    }

    private Cart cloneCart(Cart cart) {
        List<com.monkcommerce.coupon.model.CartItem> cloned = cart.getItems().stream()
                .map(i -> new com.monkcommerce.coupon.model.CartItem(i.getProductId(), i.getQuantity(), i.getPrice()))
                .collect(Collectors.toList());
        return new Cart(cloned);
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
