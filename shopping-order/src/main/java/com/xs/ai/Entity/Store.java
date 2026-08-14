package com.xs.ai.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

/**
 * 商品实体类(表:store)
 */
@TableName("store")
public class Store {

    @TableId(value = "store_id", type = IdType.AUTO)
    private Long storeId;
    /** 商品名 */
    private String storeName;
    /** 价格 */
    private BigDecimal storePrice;
    /** 库存 */
    private Integer storeStock;
    /** 分类 */
    private String storeCategory;
    /** 描述 */
    private String storeDescription;
    /** 1上架 0下架 */
    private Integer storeStatus;
    /** 创建时间 */
    private String storeCreateTime;
    /** 更新时间 */
    private String storeUpdateTime;

    public Store() {
    }

    public Store(Long storeId, String storeName, BigDecimal storePrice, Integer storeStock, String storeCategory, String storeDescription, Integer storeStatus, String storeCreateTime, String storeUpdateTime) {
        this.storeId = storeId;
        this.storeName = storeName;
        this.storePrice = storePrice;
        this.storeStock = storeStock;
        this.storeCategory = storeCategory;
        this.storeDescription = storeDescription;
        this.storeStatus = storeStatus;
        this.storeCreateTime = storeCreateTime;
        this.storeUpdateTime = storeUpdateTime;
    }

    @Override
    public String toString() {
        return "Store{" +
                "storeId=" + storeId +
                ", storeName='" + storeName + '\'' +
                ", storePrice=" + storePrice +
                ", storeStock=" + storeStock +
                ", storeCategory='" + storeCategory + '\'' +
                ", storeDescription='" + storeDescription + '\'' +
                ", storeStatus=" + storeStatus +
                ", storeCreateTime='" + storeCreateTime + '\'' +
                ", storeUpdateTime='" + storeUpdateTime + '\'' +
                '}';
    }

    public Long getStoreId() {
        return storeId;
    }

    public void setStoreId(Long storeId) {
        this.storeId = storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public BigDecimal getStorePrice() {
        return storePrice;
    }

    public void setStorePrice(BigDecimal storePrice) {
        this.storePrice = storePrice;
    }

    public Integer getStoreStock() {
        return storeStock;
    }

    public void setStoreStock(Integer storeStock) {
        this.storeStock = storeStock;
    }

    public String getStoreCategory() {
        return storeCategory;
    }

    public void setStoreCategory(String storeCategory) {
        this.storeCategory = storeCategory;
    }

    public String getStoreDescription() {
        return storeDescription;
    }

    public void setStoreDescription(String storeDescription) {
        this.storeDescription = storeDescription;
    }

    public Integer getStoreStatus() {
        return storeStatus;
    }

    public void setStoreStatus(Integer storeStatus) {
        this.storeStatus = storeStatus;
    }

    public String getStoreCreateTime() {
        return storeCreateTime;
    }

    public void setStoreCreateTime(String storeCreateTime) {
        this.storeCreateTime = storeCreateTime;
    }

    public String getStoreUpdateTime() {
        return storeUpdateTime;
    }

    public void setStoreUpdateTime(String storeUpdateTime) {
        this.storeUpdateTime = storeUpdateTime;
    }
}
