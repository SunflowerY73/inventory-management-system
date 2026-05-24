package main.java.entity;

import java.math.BigDecimal;
import java.util.Date;

public class SalesOrder {
    private Integer salesOrderId;
    private String orderNo;
    private Integer customerId;
    private Integer goodsId;
    private BigDecimal salesUnitPrice;
    private Integer salesNum;
    private BigDecimal totalAmount;
    private String orderStatus; // 未出库/已出库
    private Date createTime;
    private Date deliveryTime; // 新增：发货时间
    private String remarks;     // 新增：备注

    // 关联对象
    private String customerName;
    private String goodsName;
    private String goodsType;

    public SalesOrder() {}

    // Getters and Setters
    public Integer getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Integer salesOrderId) { this.salesOrderId = salesOrderId; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public Integer getGoodsId() { return goodsId; }
    public void setGoodsId(Integer goodsId) { this.goodsId = goodsId; }

    public BigDecimal getSalesUnitPrice() { return salesUnitPrice; }
    public void setSalesUnitPrice(BigDecimal salesUnitPrice) { this.salesUnitPrice = salesUnitPrice; }

    public Integer getSalesNum() { return salesNum; }
    public void setSalesNum(Integer salesNum) { this.salesNum = salesNum; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(Date deliveryTime) { this.deliveryTime = deliveryTime; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getGoodsName() { return goodsName; }
    public void setGoodsName(String goodsName) { this.goodsName = goodsName; }

    public String getGoodsType() { return goodsType; }
    public void setGoodsType(String goodsType) { this.goodsType = goodsType; }

    @Override
    public String toString() {
        return orderNo + " - " + goodsName + " (" + salesNum + "件)";
    }
}
