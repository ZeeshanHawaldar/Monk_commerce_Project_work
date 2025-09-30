package com.monkcommerce.coupon.model;

public class CouponResult {
    private long couponId;
    private String type;
    private double discount;

    public CouponResult() {}
    public CouponResult(long couponId, String type, double discount) {
        this.couponId = couponId;
        this.type = type;
        this.discount = discount;
    }

    public long getCouponId() { return couponId; }
    public void setCouponId(long couponId) { this.couponId = couponId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
}
