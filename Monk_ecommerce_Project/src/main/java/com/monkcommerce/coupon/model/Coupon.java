package com.monkcommerce.coupon.model;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class Coupon {
    private static final AtomicLong SEQ = new AtomicLong(1);
    private final long id = SEQ.getAndIncrement();
    private String type;
    private Map<String,Object> details;
    private LocalDate validTill;
    private String name;

    public long getId() { return id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Map<String, Object> getDetails() { return details; }
    public void setDetails(Map<String, Object> details) { this.details = details; }
    public LocalDate getValidTill() { return validTill; }
    public void setValidTill(LocalDate validTill) { this.validTill = validTill; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
