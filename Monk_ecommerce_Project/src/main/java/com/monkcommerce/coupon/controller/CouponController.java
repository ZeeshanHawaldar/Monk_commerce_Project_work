package com.monkcommerce.coupon.controller;

import com.monkcommerce.coupon.model.Cart;
import com.monkcommerce.coupon.model.Coupon;
import com.monkcommerce.coupon.service.CouponService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/")
public class CouponController {
    private final CouponService service;

    public CouponController(CouponService service) { this.service = service; }

    @PostMapping("/coupons")
    public ResponseEntity<Coupon> createCoupon(@RequestBody CouponCreateRequest req) {
        Coupon c = new Coupon();
        c.setType(req.getType());
        c.setDetails(req.getDetails());
        c.setValidTill(req.getValidTill());
        c.setName(req.getName());
        Coupon saved = service.createCoupon(c);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<Coupon>> listCoupons() {
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/coupons/{id}")
    public ResponseEntity<Coupon> getCoupon(@PathVariable long id) {
        return service.getCoupon(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/applicable-coupons")
    public ResponseEntity<Map<String, Object>> applicableCoupons(@RequestBody Cart cart) {
        var list = service.applicableCoupons(cart);
        return ResponseEntity.ok(Map.of("applicable_coupons", list));
    }

    @PostMapping("/apply-coupon/{id}")
    public ResponseEntity<?> applyCoupon(@PathVariable long id, @RequestBody Cart cart) {
        try {
            var out = service.applyCoupon(id, cart);
            return ResponseEntity.ok(out);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    public static class CouponCreateRequest {
        private String type;
        private java.util.Map<String,Object> details;
        private java.time.LocalDate validTill;
        private String name;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public java.util.Map<String,Object> getDetails() { return details; }
        public void setDetails(java.util.Map<String,Object> details) { this.details = details; }
        public java.time.LocalDate getValidTill() { return validTill; }
        public void setValidTill(java.time.LocalDate validTill) { this.validTill = validTill; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
