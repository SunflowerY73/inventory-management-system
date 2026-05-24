package main.java.dao;

import main.java.entity.PurchaseOrder;
import main.java.entity.Supplier;
import main.java.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PurchaseDao {

    // 根据状态获取采购单
    public List<PurchaseOrder> getPurchaseOrdersByStatus(String status) {
        List<PurchaseOrder> orders = new ArrayList<>();
        String sql = "SELECT po.*, s.supplier_name, g.goods_name, g.goods_type " +
                "FROM purchase_order po " +
                "LEFT JOIN supplier s ON po.supplier_id = s.supplier_id " +
                "LEFT JOIN goods g ON po.goods_id = g.goods_id " +
                "WHERE po.order_status = ? " +
                "ORDER BY po.create_time DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PurchaseOrder order = new PurchaseOrder();
                order.setPurchaseOrderId(rs.getInt("purchase_order_id"));
                order.setOrderNo(rs.getString("order_no"));
                order.setSupplierId(rs.getInt("supplier_id"));
                order.setGoodsId(rs.getInt("goods_id"));
                order.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                order.setPurchaseNum(rs.getInt("purchase_num"));
                order.setTotalAmount(rs.getBigDecimal("total_amount"));
                order.setOrderStatus(rs.getString("order_status"));
                order.setCreateTime(rs.getTimestamp("create_time"));
                order.setSupplierName(rs.getString("supplier_name"));
                order.setGoodsName(rs.getString("goods_name"));
                order.setGoodsType(rs.getString("goods_type"));

                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // 入库操作
    public boolean stockIn(int purchaseOrderId, int quantity) {
        String sql1 = "UPDATE purchase_order SET order_status = '已入库' WHERE purchase_order_id = ?";
        String sql2 = "UPDATE goods g JOIN purchase_order po ON g.goods_id = po.goods_id " +
                "SET g.current_stock = g.current_stock + ? " +
                "WHERE po.purchase_order_id = ?";
        String sql3 = "INSERT INTO in_stock(in_no, purchase_order_id, goods_id, in_num) " +
                "VALUES(?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 更新采购单状态
            try (PreparedStatement pstmt1 = conn.prepareStatement(sql1)) {
                pstmt1.setInt(1, purchaseOrderId);
                pstmt1.executeUpdate();
            }

            // 2. 获取商品ID
            int goodsId;
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT goods_id FROM purchase_order WHERE purchase_order_id = ?")) {
                pstmt.setInt(1, purchaseOrderId);
                ResultSet rs = pstmt.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }
                goodsId = rs.getInt("goods_id");
            }

            // 3. 更新商品库存
            try (PreparedStatement pstmt2 = conn.prepareStatement(sql2)) {
                pstmt2.setInt(1, quantity);
                pstmt2.setInt(2, purchaseOrderId);
                pstmt2.executeUpdate();
            }

            // 4. 添加入库记录
            try (PreparedStatement pstmt3 = conn.prepareStatement(sql3)) {
                String inNo = "IN" + System.currentTimeMillis();
                pstmt3.setString(1, inNo);
                pstmt3.setInt(2, purchaseOrderId);
                pstmt3.setInt(3, goodsId);
                pstmt3.setInt(4, quantity);
                pstmt3.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // 查询入库记录
    public List<Map<String, Object>> getInStockRecords() {
        List<Map<String, Object>> records = new ArrayList<>();
        String sql = "SELECT i.in_stock_id, g.goods_name, i.in_num, i.in_no, i.in_time, " +
                "g.current_stock, po.order_no as purchase_order_no " +
                "FROM in_stock i " +
                "LEFT JOIN goods g ON i.goods_id = g.goods_id " +
                "LEFT JOIN purchase_order po ON i.purchase_order_id = po.purchase_order_id " +
                "ORDER BY i.in_time DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", rs.getInt("in_stock_id"));
                record.put("type", "入库");
                record.put("goodsName", rs.getString("goods_name"));
                record.put("quantity", rs.getInt("in_num"));
                record.put("orderNo", rs.getString("purchase_order_no")); // 采购单号
                record.put("inNo", rs.getString("in_no")); // 入库单号
                record.put("time", rs.getTimestamp("in_time"));
                record.put("afterStock", rs.getInt("current_stock"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return records;
    }
    // 获取入库记录
    public List<Map<String, Object>> getInStockRecords(String type, String startDate, String endDate) {
        List<Map<String, Object>> records = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT i.in_stock_id, '入库' as operation_type, g.goods_name, " +
                        "i.in_num, i.in_no, i.in_time, g.current_stock " +
                        "FROM in_stock i " +
                        "JOIN goods g ON i.goods_id = g.goods_id " +
                        "WHERE 1=1"
        );

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", rs.getInt("in_stock_id"));
                record.put("type", rs.getString("operation_type"));
                record.put("goodsName", rs.getString("goods_name"));
                record.put("quantity", rs.getInt("in_num"));
                record.put("orderNo", rs.getString("in_no"));
                record.put("time", rs.getTimestamp("in_time"));
                record.put("afterStock", rs.getInt("current_stock"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    // 新增采购单
    public boolean addPurchaseOrder(PurchaseOrder order) {
        String sql = "INSERT INTO purchase_order(order_no, supplier_id, goods_id, " +
                "purchase_unit_price, purchase_num, total_amount) " +
                "VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, order.getOrderNo());
            pstmt.setInt(2, order.getSupplierId());
            pstmt.setInt(3, order.getGoodsId());
            pstmt.setBigDecimal(4, order.getPurchaseUnitPrice());
            pstmt.setInt(5, order.getPurchaseNum());
            pstmt.setBigDecimal(6, order.getTotalAmount());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 获取所有供应商
    public List<Supplier> getAllSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM supplier ORDER BY supplier_name";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Supplier supplier = new Supplier();
                supplier.setSupplierId(rs.getInt("supplier_id"));
                supplier.setSupplierName(rs.getString("supplier_name"));
                supplier.setContact(rs.getString("contact"));
                supplier.setCooperationStatus(rs.getString("cooperation_status"));
                suppliers.add(supplier);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }

    // 获取所有采购单
    public List<PurchaseOrder> getAllPurchaseOrders() {
        List<PurchaseOrder> orders = new ArrayList<>();
        String sql = "SELECT po.*, s.supplier_name, g.goods_name, g.goods_type " +
                "FROM purchase_order po " +
                "LEFT JOIN supplier s ON po.supplier_id = s.supplier_id " +
                "LEFT JOIN goods g ON po.goods_id = g.goods_id " +
                "ORDER BY po.create_time DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                PurchaseOrder order = new PurchaseOrder();
                order.setPurchaseOrderId(rs.getInt("purchase_order_id"));
                order.setOrderNo(rs.getString("order_no"));
                order.setSupplierId(rs.getInt("supplier_id"));
                order.setGoodsId(rs.getInt("goods_id"));
                order.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                order.setPurchaseNum(rs.getInt("purchase_num"));
                order.setTotalAmount(rs.getBigDecimal("total_amount"));
                order.setOrderStatus(rs.getString("order_status"));
                order.setCreateTime(rs.getTimestamp("create_time"));
                order.setSupplierName(rs.getString("supplier_name"));
                order.setGoodsName(rs.getString("goods_name"));
                order.setGoodsType(rs.getString("goods_type"));

                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return orders;
    }

    // 在 PurchaseDao.java 中添加以下方法：

    // 根据采购单号删除采购单
    public boolean deletePurchaseOrderById(int purchaseOrderId) {
        String sql = "DELETE FROM purchase_order WHERE purchase_order_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, purchaseOrderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 更新采购单信息
    public boolean updatePurchaseOrder(PurchaseOrder order) {
        String sql = "UPDATE purchase_order SET purchase_unit_price = ?, purchase_num = ?, total_amount = ? WHERE purchase_order_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBigDecimal(1, order.getPurchaseUnitPrice());
            pstmt.setInt(2, order.getPurchaseNum());
            pstmt.setBigDecimal(3, order.getTotalAmount());
            pstmt.setInt(4, order.getPurchaseOrderId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据采购单号获取采购单
    public PurchaseOrder getPurchaseOrderByOrderNo(String orderNo) {
        String sql = "SELECT * FROM purchase_order WHERE order_no = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, orderNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                PurchaseOrder order = new PurchaseOrder();
                order.setPurchaseOrderId(rs.getInt("purchase_order_id"));
                order.setOrderNo(rs.getString("order_no"));
                order.setSupplierId(rs.getInt("supplier_id"));
                order.setGoodsId(rs.getInt("goods_id"));
                order.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                order.setPurchaseNum(rs.getInt("purchase_num"));
                order.setTotalAmount(rs.getBigDecimal("total_amount"));
                order.setOrderStatus(rs.getString("order_status"));
                order.setCreateTime(rs.getTimestamp("create_time"));
                return order;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}