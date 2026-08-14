package com.xs.ai.Service;

import com.xs.ai.Entity.OrderItem;

import java.util.List;

public interface OrderItemService {

    List<OrderItem> listByOrderId(Long orderId);

    /** 按商品名模糊查询订单明细 */
    List<OrderItem> listByProductName(String productName);

    void add(OrderItem orderItem);
}
