package com.xs.ai.Service.imp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.xs.ai.Entity.Order;
import com.xs.ai.Entity.OrderItem;
import com.xs.ai.Entity.Store;
import com.xs.ai.Entity.User;
import com.xs.ai.Mapper.OrderMapper;
import com.xs.ai.Service.OrderItemService;
import com.xs.ai.Service.OrderService;
import com.xs.ai.Service.StoreService;
import com.xs.ai.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceI implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private StoreService storeService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private UserService userService;

    @Override
    public List<Order> findAll() {
        return orderMapper.selectList(null);
    }

    @Override
    public List<Order> listByUserWithItems(Long userId, String productName) {
        List<Order> orders = listByUser(userId);
        // 按商品名过滤:先查明细命中哪些订单
        if (!com.baomidou.mybatisplus.core.toolkit.StringUtils.isEmpty(productName)) {
            List<OrderItem> items = orderItemService.listByProductName(productName);
            List<Long> hitOrderIds = items.stream()
                    .map(OrderItem::getOrderItemOrderId)
                    .distinct()
                    .toList();
            orders = orders.stream()
                    .filter(o -> hitOrderIds.contains(o.getOrderId()))
                    .toList();
        }
        // 填充每个订单的明细(前端展示商品名/数量/价格)
        orders.forEach(o -> o.setItems(orderItemService.listByOrderId(o.getOrderId())));
        return orders;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Long userId, Long productId, Integer count, String address) {
        // 收货信息完整性校验:姓名/联系电话/收货地址任一为空,不允许下单
        User user = userService.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在,请先登录");
        }
        if (StringUtils.isEmpty(user.getUserName())
                || StringUtils.isEmpty(user.getUserPhone())
                || StringUtils.isEmpty(user.getUserAddress())) {
            throw new IllegalArgumentException("收货信息不完整,请先在个人信息页完善姓名、联系电话和收货地址");
        }

        // 1. 查商品 + 校验库存
        Store store = storeService.findById(productId);
        if (store == null || store.getStoreStatus() != 1) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        if (store.getStoreStock() < count) {
            throw new IllegalArgumentException("库存不足,当前仅剩 " + store.getStoreStock() + " 件");
        }

        // 2. 扣库存(条件更新防超卖)
        Store deduct = new Store();
        deduct.setStoreId(productId);
        deduct.setStoreStock(store.getStoreStock() - count);
        deduct.setStoreUpdateTime(now());
        storeService.update(deduct);

        // 3. 生成订单号 + 写订单
        String orderNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setOrderUserId(userId);
        order.setOrderTotalAmount(store.getStorePrice().multiply(BigDecimal.valueOf(count)));
        order.setOrderStatus("PENDING");
        order.setOrderAddress(address);
        order.setOrderCreateTime(now());
        order.setOrderUpdateTime(now());
        orderMapper.insert(order);

        // 4. 写明细(快照)
        OrderItem item = new OrderItem();
        item.setOrderItemOrderId(order.getOrderId());
        item.setOrderItemProductId(productId);
        item.setOrderItemProductName(store.getStoreName());
        item.setOrderItemPrice(store.getStorePrice());
        item.setOrderItemCount(count);
        item.setOrderItemCreateTime(now());
        orderItemService.add(item);

        return order;
    }

    @Override
    public List<Order> listByUser(Long userId) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.eq("order_user_id", userId)
          .orderByDesc("order_create_time");
        return orderMapper.selectList(qw);
    }

    @Override
    public Order getByUserAndNo(Long userId, String orderNo) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.eq("order_user_id", userId)
          .eq("order_no", orderNo);
        return orderMapper.selectOne(qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, String orderNo) {
        Order order = getByUserAndNo(userId, orderNo);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!"PENDING".equals(order.getOrderStatus()) && !"PAID".equals(order.getOrderStatus())) {
            throw new IllegalArgumentException("当前状态不可取消");
        }
        order.setOrderStatus("CANCELLED");
        order.setOrderUpdateTime(now());
        orderMapper.updateById(order);

        // 回补库存
        List<OrderItem> items = orderItemService.listByOrderId(order.getOrderId());
        for (OrderItem item : items) {
            Store store = storeService.findById(item.getOrderItemProductId());
            if (store != null) {
                store.setStoreStock(store.getStoreStock() + item.getOrderItemCount());
                store.setStoreUpdateTime(now());
                storeService.update(store);
            }
        }
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
