package com.xs.ai.Service.imp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xs.ai.Entity.OrderItem;
import com.xs.ai.Mapper.OrderItemMapper;
import com.xs.ai.Service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderItemServiceI implements OrderItemService {

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public List<OrderItem> listByOrderId(Long orderId) {
        QueryWrapper<OrderItem> qw = new QueryWrapper<>();
        qw.eq("order_item_order_id", orderId);
        return orderItemMapper.selectList(qw);
    }

    @Override
    public List<OrderItem> listByProductName(String productName) {
        QueryWrapper<OrderItem> qw = new QueryWrapper<>();
        qw.like(!com.baomidou.mybatisplus.core.toolkit.StringUtils.isEmpty(productName), "order_item_product_name", productName);
        return orderItemMapper.selectList(qw);
    }

    @Override
    public void add(OrderItem orderItem) {
        orderItemMapper.insert(orderItem);
    }
}
