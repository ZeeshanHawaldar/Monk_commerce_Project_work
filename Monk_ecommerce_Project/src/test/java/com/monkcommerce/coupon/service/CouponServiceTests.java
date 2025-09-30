package com.monkcommerce.coupon.service;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.CartItem;
import com.monkcommerce.coupon.model.Coupon;
import com.monkcommerce.coupon.repo.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CouponServiceTests {

    CouponRepository repo;
    CouponService service;

    @BeforeEach
    void setUp() {
        repo = new CouponRepository();
        service = new CouponService(repo);
        repo.clear();
    }

    @Test
    void cartWiseCoupon_appliesAndDistributesDiscount() {
        Map<String,Object> details = new HashMap<>();
        details.put("threshold", 100);
        details.put("discount", 10); // 10%

        Coupon c = new Coupon();
        c.setType("cart-wise");
        c.setDetails(details);
        c.setValidTill(LocalDate.now().plusDays(1));
        repo.save(c);

        Cart cart = new Cart(new ArrayList<>(List.of(
                new CartItem(1,2,50),
                new CartItem(2,1,30)
        )));

        var applicable = service.applicableCoupons(cart);
        assertFalse(applicable.isEmpty());
        assertEquals(13.0, ((Number)applicable.get(0).get("discount")).doubleValue(), 0.01);

        var res = service.applyCoupon(c.getId(), cart);
        assertEquals(130.0, res.get("total_price"));
        assertEquals(13.0, ((Number)res.get("total_discount")).doubleValue(), 0.01);
    }

    @Test
    void bxgy_coupon_examples_and_repetition_limit() {
        Map<String,Object> details = new HashMap<>();
        details.put("buy_products", List.of(Map.of("product_id",1, "quantity",2)));
        details.put("get_products", List.of(Map.of("product_id",3, "quantity",1)));
        details.put("repetition_limit", 3);

        Coupon c = new Coupon();
        c.setType("bxgy");
        c.setDetails(details);
        c.setValidTill(LocalDate.now().plusDays(1));
        repo.save(c);

        Cart cart = new Cart(new ArrayList<>(List.of(
                new CartItem(1,6,50),
                new CartItem(3,2,25)
        )));

        var app = service.applicableCoupons(cart);
        assertFalse(app.isEmpty());
        assertEquals(50.0, ((Number)app.get(0).get("discount")).doubleValue(), 0.01);

        var res = service.applyCoupon(c.getId(), cart);
        assertEquals(50.0, ((Number)res.get("total_discount")).doubleValue(), 0.01);
    }
}
