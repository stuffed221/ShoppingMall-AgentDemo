package com.xs.ai.Service;

import com.xs.ai.Entity.Order;

import java.util.List;

public interface OrderService {

    List<Order> findAll();

    /** 查询用户订单(带明细,可按商品名过滤) */
    List<Order> listByUserWithItems(Long userId, String productName);

    Order createOrder(Long userId, Long productId, Integer count, String address);

    List<Order> listByUser(Long userId);

    Order getByUserAndNo(Long userId, String orderNo);

    void cancelOrder(Long userId, String orderNo);
}
