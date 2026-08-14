package com.xs.ai.services;

import com.xs.ai.Entity.Order;
import com.xs.ai.Entity.Store;
import com.xs.ai.Entity.User;
import com.xs.ai.Service.OrderService;
import com.xs.ai.Service.StoreService;
import com.xs.ai.Service.UserService;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城智能助手的工具暴露层:AI 通过 @Tool 方法操作 MySQL 真实数据
 * 用户身份来自登录态(userId 由后端注入 ToolContext),不依赖手机号
 */
@Service
public class MallTools {

    @Autowired
    private StoreService storeService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    // ==================== 商品 ====================

    @Tool(description = "根据商品名称关键词搜索在售商品")
    List<Store> searchProduct(@ToolParam(description = "商品名称关键词") String name) {
        return storeService.findByName(name);
    }

    @Tool(description = "根据商品分类查询在售商品")
    List<Store> listByCategory(@ToolParam(description = "商品分类,如:手机/电脑/数码配件/家电/运动户外/食品/美妆个护") String category) {
        return storeService.findByCategory(category);
    }

    @Tool(description = "查看所有在售商品列表")
    List<Store> listAllProducts() {
        return storeService.findAll();
    }

    // ==================== 用户(登录身份,无需手机号) ====================

    @Tool(description = "获取当前登录用户的信息(姓名/手机号/收货地址)")
    User getCurrentUser(ToolContext toolContext) {
        return currentUser(toolContext);
    }

    @Tool(description = "完善当前登录用户的收货信息(姓名/手机号/收货地址,传入的值会保存到数据库;不传的字段保持不变)")
    String updateUserInfo(@ToolParam(description = "姓名,可空") String name,
                          @ToolParam(description = "手机号,可空") String phone,
                          @ToolParam(description = "收货地址,可空") String address,
                          ToolContext toolContext) {
        User user = currentUser(toolContext);
        if (name != null && !name.isEmpty()) {
            user.setUserName(name);
        }
        if (phone != null && !phone.isEmpty()) {
            user.setUserPhone(phone);
        }
        if (address != null && !address.isEmpty()) {
            user.setUserAddress(address);
        }
        userService.update(user);
        return "收货信息已保存:姓名=" + user.getUserName()
                + ",手机号=" + user.getUserPhone()
                + ",收货地址=" + user.getUserAddress();
    }

    // ==================== 订单(登录身份,无需手机号) ====================

    @Tool(description = "查询当前登录用户的所有订单")
    List<Order> listMyOrders(ToolContext toolContext) {
        // 数据权限:只查该登录用户的订单
        return orderService.listByUser(currentUser(toolContext).getUserId());
    }

    @Tool(description = "根据订单号查询当前登录用户的订单详情(防止越权)")
    Order getOrderDetails(@ToolParam(description = "订单号") String orderNo,
                          ToolContext toolContext) {
        User user = currentUser(toolContext);
        Order order = orderService.getByUserAndNo(user.getUserId(), orderNo);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return order;
    }

    @Tool(description = "创建订单(使用当前登录用户身份和已填写的收货地址,调用前必须先向用户确认商品、数量和金额)")
    Order createOrder(@ToolParam(description = "商品ID") Long productId,
                      @ToolParam(description = "购买数量") Integer count,
                      ToolContext toolContext) {
        User user = currentUser(toolContext);
        // 收货信息不完整由 OrderService 校验并拒绝;地址直接用用户已填写的
        return orderService.createOrder(user.getUserId(), productId, count, user.getUserAddress());
    }

    @Tool(description = "取消当前登录用户的订单(调用前必须先得到用户确认)")
    String cancelOrder(@ToolParam(description = "订单号") String orderNo,
                       ToolContext toolContext) {
        User user = currentUser(toolContext);
        orderService.cancelOrder(user.getUserId(), orderNo);
        return "订单 " + orderNo + " 已取消";
    }

    /** 从 ToolContext 取登录 userId 并查用户 */
    private User currentUser(ToolContext toolContext) {
        Object uid = toolContext.getContext().get("userId");
        if (uid == null || Long.valueOf(uid.toString()) <= 0) {
            throw new IllegalArgumentException("未登录,无法执行该操作");
        }
        User user = userService.findById(Long.valueOf(uid.toString()));
        if (user == null) {
            throw new IllegalArgumentException("用户不存在,请先登录");
        }
        return user;
    }
}
