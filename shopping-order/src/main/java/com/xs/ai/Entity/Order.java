package com.xs.ai.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单实体类(表:order)
 */
@TableName("`order`")
public class Order {

    @TableId(value = "order_id", type = IdType.AUTO)
    private Long orderId;
    /** 订单号 */
    private String orderNo;
    /** 下单用户(外键 user.user_id) */
    private Long orderUserId;
    /** 订单总额 */
    private BigDecimal orderTotalAmount;
    /** PENDING/PAID/SHIPPED/COMPLETED/CANCELLED */
    private String orderStatus;
    /** 收货地址 */
    private String orderAddress;
    /** 创建时间 */
    private String orderCreateTime;
    /** 更新时间 */
    private String orderUpdateTime;
    /** 订单明细(非数据库字段,查询时填充) */
    @TableField(exist = false)
    private List<OrderItem> items;

    public Order() {
    }

    public Order(Long orderId, String orderNo, Long orderUserId, BigDecimal orderTotalAmount, String orderStatus, String orderAddress, String orderCreateTime, String orderUpdateTime) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.orderUserId = orderUserId;
        this.orderTotalAmount = orderTotalAmount;
        this.orderStatus = orderStatus;
        this.orderAddress = orderAddress;
        this.orderCreateTime = orderCreateTime;
        this.orderUpdateTime = orderUpdateTime;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", orderNo='" + orderNo + '\'' +
                ", orderUserId=" + orderUserId +
                ", orderTotalAmount=" + orderTotalAmount +
                ", orderStatus='" + orderStatus + '\'' +
                ", orderAddress='" + orderAddress + '\'' +
                ", orderCreateTime='" + orderCreateTime + '\'' +
                ", orderUpdateTime='" + orderUpdateTime + '\'' +
                '}';
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getOrderUserId() {
        return orderUserId;
    }

    public void setOrderUserId(Long orderUserId) {
        this.orderUserId = orderUserId;
    }

    public BigDecimal getOrderTotalAmount() {
        return orderTotalAmount;
    }

    public void setOrderTotalAmount(BigDecimal orderTotalAmount) {
        this.orderTotalAmount = orderTotalAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getOrderAddress() {
        return orderAddress;
    }

    public void setOrderAddress(String orderAddress) {
        this.orderAddress = orderAddress;
    }

    public String getOrderCreateTime() {
        return orderCreateTime;
    }

    public void setOrderCreateTime(String orderCreateTime) {
        this.orderCreateTime = orderCreateTime;
    }

    public String getOrderUpdateTime() {
        return orderUpdateTime;
    }

    public void setOrderUpdateTime(String orderUpdateTime) {
        this.orderUpdateTime = orderUpdateTime;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
