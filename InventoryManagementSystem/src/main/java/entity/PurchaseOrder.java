package main.java.entity;

import java.math.BigDecimal;
import java.util.Date;

public class PurchaseOrder {
    private Integer purchaseOrderId;
    private String orderNo;
    private Integer supplierId;
    private Integer goodsId;
    private BigDecimal purchaseUnitPrice;
    private Integer purchaseNum;
    private BigDecimal totalAmount;
    private String orderStatus; // 未入库/已入库
    private Date createTime;

    // 关联对象
    private String supplierName;
    private String goodsName;
    private String goodsType;

    public PurchaseOrder() {}

    // Getters and Setters
    public Integer getPurchaseOrderId() { return purchaseOrderId; }
    public void setPurchaseOrderId(Integer purchaseOrderId) { this.purchaseOrderId = purchaseOrderId; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public Integer getSupplierId() { return supplierId; }
    public void setSupplierId(Integer supplierId) { this.supplierId = supplierId; }

    public Integer getGoodsId() { return goodsId; }
    public void setGoodsId(Integer goodsId) { this.goodsId = goodsId; }

    public BigDecimal getPurchaseUnitPrice() { return purchaseUnitPrice; }
    public void setPurchaseUnitPrice(BigDecimal purchaseUnitPrice) { this.purchaseUnitPrice = purchaseUnitPrice; }

    public Integer getPurchaseNum() { return purchaseNum; }
    public void setPurchaseNum(Integer purchaseNum) { this.purchaseNum = purchaseNum; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getGoodsName() { return goodsName; }
    public void setGoodsName(String goodsName) { this.goodsName = goodsName; }

    public String getGoodsType() { return goodsType; }
    public void setGoodsType(String goodsType) { this.goodsType = goodsType; }

    @Override
    public String toString() {
        return orderNo + " - " + goodsName + " (" + purchaseNum + "件)";
    }
}
