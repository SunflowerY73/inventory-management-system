package main.java.service;

import main.java.dao.*;
import main.java.entity.PurchaseOrder;
import main.java.entity.Supplier;
import main.java.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;

public class PurchaseService {
    private PurchaseDao purchaseDao = new PurchaseDao();
    private GoodsDao goodsDao = new GoodsDao();
    private SupplierDao supplierDao = new SupplierDao();

    // 获取所有供应商
    public List<Supplier> getAllSuppliers() {
        return supplierDao.getAllSuppliers();
    }

    // 根据状态获取采购单
    public List<PurchaseOrder> getPurchaseOrdersByStatus(String status) {
        return purchaseDao.getPurchaseOrdersByStatus(status);
    }

    // 获取所有采购单
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseDao.getAllPurchaseOrders();
    }

    // 添加供应商
    public boolean addSupplier(String supplierName, String contact, String status) {
        Supplier supplier = new Supplier();
        supplier.setSupplierName(supplierName);
        supplier.setContact(contact);
        supplier.setCooperationStatus(status);

        return supplierDao.addSupplier(supplier);
    }

    // 创建采购单
    public boolean createPurchaseOrder(int supplierId, int goodsId, BigDecimal purchaseUnitPrice, int purchaseNum) {
        try {
            // 生成采购单号（PO+日期+序号）
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(new Date());
            String orderNo = "PO" + dateStr + (System.currentTimeMillis() % 10000);

            // 计算总金额
            BigDecimal totalAmount = purchaseUnitPrice.multiply(BigDecimal.valueOf(purchaseNum));

            PurchaseOrder order = new PurchaseOrder();
            order.setOrderNo(orderNo);
            order.setSupplierId(supplierId);
            order.setGoodsId(goodsId);
            order.setPurchaseUnitPrice(purchaseUnitPrice);
            order.setPurchaseNum(purchaseNum);
            order.setTotalAmount(totalAmount);
            order.setOrderStatus("未入库");

            return purchaseDao.addPurchaseOrder(order);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 入库操作
    public boolean stockIn(int purchaseOrderId, int quantity) {
        return purchaseDao.stockIn(purchaseOrderId, quantity);
    }

    // 搜索供应商
    public List<Supplier> searchSuppliers(String keyword) {
        return supplierDao.searchSuppliersByName(keyword);
    }

    // 获取入库记录
    public List<Map<String, Object>> getInStockRecords() {
        return purchaseDao.getInStockRecords();
    }

    // 删除采购单
    public boolean deletePurchaseOrder(String orderNo) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("无法获取数据库连接");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. 检查采购单是否存在及状态
            String checkSql = "SELECT purchase_order_id, order_status FROM purchase_order WHERE order_no = ?";
            int purchaseOrderId = 0;
            String status = "";

            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setString(1, orderNo);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    purchaseOrderId = rs.getInt("purchase_order_id");
                    status = rs.getString("order_status");
                } else {
                    System.err.println("采购单不存在: " + orderNo);
                    conn.rollback();
                    return false;
                }
            }

            // 2. 检查是否可以删除（只能删除未入库的采购单）
            if ("已入库".equals(status)) {
                System.err.println("已入库的采购单不能删除: " + orderNo);
                conn.rollback();
                return false;
            }

            // 3. 删除采购单
            String deleteSql = "DELETE FROM purchase_order WHERE purchase_order_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setInt(1, purchaseOrderId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("采购单删除成功: " + orderNo);
                    return true;
                } else {
                    conn.rollback();
                    System.err.println("删除采购单失败: " + orderNo);
                    return false;
                }
            }

        } catch (Exception e) {
            System.err.println("删除采购单时发生错误: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }

    // 更新采购单
    public boolean updatePurchaseOrder(PurchaseOrder order) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("无法获取数据库连接");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. 检查采购单是否存在及状态
            String checkSql = "SELECT order_status FROM purchase_order WHERE purchase_order_id = ?";
            String status = "";

            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setInt(1, order.getPurchaseOrderId());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    status = rs.getString("order_status");
                } else {
                    System.err.println("采购单不存在: " + order.getPurchaseOrderId());
                    conn.rollback();
                    return false;
                }
            }

            // 2. 检查是否可以更新（只能更新未入库的采购单）
            if ("已入库".equals(status)) {
                System.err.println("已入库的采购单不能更新: " + order.getPurchaseOrderId());
                conn.rollback();
                return false;
            }

            // 3. 更新采购单
            String updateSql = "UPDATE purchase_order SET purchase_unit_price = ?, purchase_num = ?, total_amount = ? WHERE purchase_order_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setBigDecimal(1, order.getPurchaseUnitPrice());
                pstmt.setInt(2, order.getPurchaseNum());
                pstmt.setBigDecimal(3, order.getTotalAmount());
                pstmt.setInt(4, order.getPurchaseOrderId());

                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("采购单更新成功: " + order.getPurchaseOrderId());
                    return true;
                } else {
                    conn.rollback();
                    System.err.println("更新采购单失败: " + order.getPurchaseOrderId());
                    return false;
                }
            }

        } catch (Exception e) {
            System.err.println("更新采购单时发生错误: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }

    // 在PurchaseService.java中添加以下方法
    public boolean updateSupplier(int supplierId, String name, String contact, String status) {
        Supplier supplier = new Supplier(name, contact);
        supplier.setSupplierId(supplierId);
        supplier.setCooperationStatus(status);
        return supplierDao.updateSupplier(supplier);
    }

    public boolean deleteSupplier(int supplierId) {
        return supplierDao.deleteSupplier(supplierId);
    }
    // 根据采购单号获取采购单
    public PurchaseOrder getPurchaseOrderByOrderNo(String orderNo) {
        List<PurchaseOrder> allOrders = getAllPurchaseOrders();
        for (PurchaseOrder order : allOrders) {
            if (order.getOrderNo().equals(orderNo)) {
                return order;
            }
        }
        return null;
    }


}