package main.java.service;

import main.java.dao.PurchaseDao;
import main.java.dao.SalesOrderDao;
import main.java.entity.PurchaseOrder;
import main.java.entity.SalesOrder;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceService {
    private PurchaseDao purchaseDao = new PurchaseDao();
    private SalesOrderDao salesOrderDao = new SalesOrderDao();

    // 采购成本统计
    public Map<String, Object> getPurchaseCostStatistics() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<PurchaseOrder> allOrders = purchaseDao.getAllPurchaseOrders();
            BigDecimal totalAmount = BigDecimal.ZERO;
            Map<String, BigDecimal> supplierAmountMap = new HashMap<>();
            Map<String, Integer> goodsQuantityMap = new HashMap<>();
            Map<String, BigDecimal> goodsAvgPriceMap = new HashMap<>();

            for (PurchaseOrder order : allOrders) {
                // 总采购金额
                totalAmount = totalAmount.add(order.getTotalAmount());

                // 供应商采购金额
                String supplierName = order.getSupplierName();
                supplierAmountMap.put(supplierName,
                        supplierAmountMap.getOrDefault(supplierName, BigDecimal.ZERO).add(order.getTotalAmount()));

                // 商品采购数量和平均单价
                String goodsName = order.getGoodsName();
                goodsQuantityMap.put(goodsName,
                        goodsQuantityMap.getOrDefault(goodsName, 0) + order.getPurchaseNum());

                // 计算平均单价（简化处理）
                goodsAvgPriceMap.put(goodsName, order.getPurchaseUnitPrice());
            }

            result.put("totalAmount", totalAmount);
            result.put("supplierAmountMap", supplierAmountMap);
            result.put("goodsQuantityMap", goodsQuantityMap);
            result.put("goodsAvgPriceMap", goodsAvgPriceMap);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    // 销售收入统计
    public Map<String, Object> getSalesRevenueStatistics() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<SalesOrder> allOrders = salesOrderDao.getAllSalesOrders();
            BigDecimal totalAmount = BigDecimal.ZERO;
            Map<String, BigDecimal> customerAmountMap = new HashMap<>();
            Map<String, Integer> goodsQuantityMap = new HashMap<>();
            Map<String, BigDecimal> goodsAvgPriceMap = new HashMap<>();

            for (SalesOrder order : allOrders) {
                // 总销售金额
                totalAmount = totalAmount.add(order.getTotalAmount());

                // 客户销售金额
                String customerName = order.getCustomerName();
                customerAmountMap.put(customerName,
                        customerAmountMap.getOrDefault(customerName, BigDecimal.ZERO).add(order.getTotalAmount()));

                // 商品销售数量和平均单价
                String goodsName = order.getGoodsName();
                goodsQuantityMap.put(goodsName,
                        goodsQuantityMap.getOrDefault(goodsName, 0) + order.getSalesNum());

                // 计算平均单价
                goodsAvgPriceMap.put(goodsName, order.getSalesUnitPrice());
            }

            result.put("totalAmount", totalAmount);
            result.put("customerAmountMap", customerAmountMap);
            result.put("goodsQuantityMap", goodsQuantityMap);
            result.put("goodsAvgPriceMap", goodsAvgPriceMap);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    // 利润计算
    public Map<String, Object> getProfitStatistics() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取采购和销售数据
            Map<String, Object> purchaseStats = getPurchaseCostStatistics();
            Map<String, Object> salesStats = getSalesRevenueStatistics();

            BigDecimal totalProfit = BigDecimal.ZERO;
            Map<String, BigDecimal> goodsProfitMap = new HashMap<>();

            // 这里简化处理：假设每个商品的采购单价和销售单价是固定的
            // 实际应该按商品ID进行匹配计算
            // 获取所有销售的商品
            Map<String, Integer> salesQuantityMap = (Map<String, Integer>) salesStats.get("goodsQuantityMap");
            Map<String, BigDecimal> salesPriceMap = (Map<String, BigDecimal>) salesStats.get("goodsAvgPriceMap");
            Map<String, BigDecimal> purchasePriceMap = (Map<String, BigDecimal>) purchaseStats.get("goodsAvgPriceMap");

            for (String goodsName : salesQuantityMap.keySet()) {
                BigDecimal purchasePrice = purchasePriceMap.getOrDefault(goodsName, BigDecimal.ZERO);
                BigDecimal salesPrice = salesPriceMap.getOrDefault(goodsName, BigDecimal.ZERO);
                Integer quantity = salesQuantityMap.get(goodsName);

                // 单商品利润 = (销售单价-采购单价) × 销售数量
                BigDecimal unitProfit = salesPrice.subtract(purchasePrice);
                BigDecimal goodsProfit = unitProfit.multiply(BigDecimal.valueOf(quantity));

                goodsProfitMap.put(goodsName, goodsProfit);
                totalProfit = totalProfit.add(goodsProfit);
            }

            result.put("totalProfit", totalProfit);
            result.put("goodsProfitMap", goodsProfitMap);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}