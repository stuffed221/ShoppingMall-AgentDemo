package com.xs.ai.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

/**
 * 订单明细实体类(表:order_item),下单时商品快照
 */
@TableName("order_item")
public class OrderItem {

    @TableId(value = "order_item_id", type = IdType.AUTO)
    private Long orderItemId;
    /** 所属订单(外键 order.order_id) */
    private Long orderItemOrderId;
    /** 商品(外键 store.store_id) */
    private Long orderItemProductId;
    /** 商品名快照 */
    private String orderItemProductName;
    /** 下单时价格快照 */
    private BigDecimal orderItemPrice;
    /** 数量 */
    private Integer orderItemCount;
    /** 创建时间 */
    private String orderItemCreateTime;

    public OrderItem() {
    }

    public OrderItem(Long orderItemId, Long orderItemOrderId, Long orderItemProductId, String orderItemProductName, BigDecimal orderItemPrice, Integer orderItemCount, String orderItemCreateTime) {
        this.orderItemId = orderItemId;
        this.orderItemOrderId = orderItemOrderId;
        this.orderItemProductId = orderItemProductId;
        this.orderItemProductName = orderItemProductName;
        this.orderItemPrice = orderItemPrice;
        this.orderItemCount = orderItemCount;
        this.orderItemCreateTime = orderItemCreateTime;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "orderItemId=" + orderItemId +
                ", orderItemOrderId=" + orderItemOrderId +
                ", orderItemProductId=" + orderItemProductId +
                ", orderItemProductName='" + orderItemProductName + '\'' +
                ", orderItemPrice=" + orderItemPrice +
                ", orderItemCount=" + orderItemCount +
                ", orderItemCreateTime='" + orderItemCreateTime + '\'' +
                '}';
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Long getOrderItemOrderId() {
        return orderItemOrderId;
    }

    public void setOrderItemOrderId(Long orderItemOrderId) {
        this.orderItemOrderId = orderItemOrderId;
    }

    public Long getOrderItemProductId() {
        return orderItemProductId;
    }

    public void setOrderItemProductId(Long orderItemProductId) {
        this.orderItemProductId = orderItemProductId;
    }

    public String getOrderItemProductName() {
        return orderItemProductName;
    }

    public void setOrderItemProductName(String orderItemProductName) {
        this.orderItemProductName = orderItemProductName;
    }

    public BigDecimal getOrderItemPrice() {
        return orderItemPrice;
    }

    public void setOrderItemPrice(BigDecimal orderItemPrice) {
        this.orderItemPrice = orderItemPrice;
    }

    public Integer getOrderItemCount() {
        return orderItemCount;
    }

    public void setOrderItemCount(Integer orderItemCount) {
        this.orderItemCount = orderItemCount;
    }

    public String getOrderItemCreateTime() {
        return orderItemCreateTime;
    }

    public void setOrderItemCreateTime(String orderItemCreateTime) {
        this.orderItemCreateTime = orderItemCreateTime;
    }
}
