package com.monkcommerce.coupon.repo;

import com.monkcommerce.coupon.model.Coupon;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class CouponRepository {
    private final Map<Long, Coupon> store = new ConcurrentHashMap<>();

    public Coupon save(Coupon c) {
        store.put(c.getId(), c);
        return c;
    }

    public Optional<Coupon> findById(long id) { return Optional.ofNullable(store.get(id)); }
    public List<Coupon> findAll() { return new ArrayList<>(store.values()); }
    public void delete(long id) { store.remove(id); }
    public void clear() { store.clear(); }
}
