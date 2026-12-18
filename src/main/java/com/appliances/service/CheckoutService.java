package com.appliances.service;

import com.appliances.data.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;

public class CheckoutService {
    private final StoreMapper mapper;

    public CheckoutService(StoreMapper mapper) { this.mapper = mapper; }

    @Transactional
    public int placeOrder(int userId, Map<Integer, Integer> cart, Map<String, Object> shipping) {
        Map<Integer, BigDecimal> prices = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var item : cart.entrySet()) {
            Rows row = Rows.of(mapper.productPrice(item.getKey()));
            if (item.getValue() <= 0 || !row.next()) throw new IllegalArgumentException("Invalid cart item");
            BigDecimal price = row.getBigDecimal("price");
            prices.put(item.getKey(), price);
            total = total.add(price.multiply(BigDecimal.valueOf(item.getValue())));
        }
        if (total.compareTo(BigDecimal.valueOf(500)) < 0) total = total.add(BigDecimal.valueOf(25));
        Map<String, Object> order = new HashMap<>(shipping);
        order.put("userId", userId);
        order.put("total", total);
        mapper.insertOrder(order);
        int id = ((Number) order.get("id")).intValue();
        cart.forEach((product, quantity) -> mapper.insertItem(id, product, quantity, prices.get(product)));
        return id;
    }
}