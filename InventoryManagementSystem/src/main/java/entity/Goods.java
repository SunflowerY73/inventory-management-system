package main.java.entity;


import java.math.BigDecimal;

public class Goods {
    private Integer goodsId;
    private String goodsName;
    private String goodsType;
    private BigDecimal purchaseUnitPrice;
    private BigDecimal salesUnitPrice;
    private Integer currentStock;
    private Integer stockMin;
    private Integer stockMax;

    // 构造方法
    public Goods() {}

    public Goods(String goodsName, String goodsType, BigDecimal purchaseUnitPrice,
                 BigDecimal salesUnitPrice, Integer stockMin, Integer stockMax) {
        this.goodsName = goodsName;
        this.goodsType = goodsType;
        this.purchaseUnitPrice = purchaseUnitPrice;
        this.salesUnitPrice = salesUnitPrice;
        this.currentStock = 0;
        this.stockMin = stockMin;
        this.stockMax = stockMax;
    }

    // Getter 和 Setter 方法
    public Integer getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Integer goodsId) {
        this.goodsId = goodsId;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public String getGoodsType() {
        return goodsType;
    }

    public void setGoodsType(String goodsType) {
        this.goodsType = goodsType;
    }

    public BigDecimal getPurchaseUnitPrice() {
        return purchaseUnitPrice;
    }

    public void setPurchaseUnitPrice(BigDecimal purchaseUnitPrice) {
        this.purchaseUnitPrice = purchaseUnitPrice;
    }

    public BigDecimal getSalesUnitPrice() {
        return salesUnitPrice;
    }

    public void setSalesUnitPrice(BigDecimal salesUnitPrice) {
        this.salesUnitPrice = salesUnitPrice;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }

    public Integer getStockMin() {
        return stockMin;
    }

    public void setStockMin(Integer stockMin) {
        this.stockMin = stockMin;
    }

    public Integer getStockMax() {
        return stockMax;
    }

    public void setStockMax(Integer stockMax) {
        this.stockMax = stockMax;
    }

    @Override
    public String toString() {
        return String.format("G%05d - %s (库存: %d)",
                goodsId, goodsName, currentStock);
    }
}