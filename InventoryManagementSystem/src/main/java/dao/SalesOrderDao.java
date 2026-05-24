package main.java.dao;

import main.java.entity.SalesOrder;
import main.java.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

public class SalesOrderDao {

    // 添加销售单
    public boolean addSalesOrder(SalesOrder order) {
        String sql = "INSERT INTO sales_order(order_no, customer_id, goods_id, sales_unit_price, sales_num, total_amount) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, order.getOrderNo());
            pstmt.setInt(2, order.getCustomerId());
            pstmt.setInt(3, order.getGoodsId());
            pstmt.setBigDecimal(4, order.getSalesUnitPrice());
            pstmt.setInt(5, order.getSalesNum());
            pstmt.setBigDecimal(6, order.getTotalAmount());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据状态获取销售单
    public List<SalesOrder> getSalesOrdersByStatus(String status) {
        List<SalesOrder> orders = new ArrayList<>();
        String sql = "SELECT so.*, c.customer_name, g.goods_name " +
                "FROM sales_order so " +
                "LEFT JOIN customer c ON so.customer_id = c.customer_id " +
                "LEFT JOIN goods g ON so.goods_id = g.goods_id " +
                "WHERE so.order_status = ? " +
                "ORDER BY so.create_time DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                SalesOrder order = extractSalesOrderFromResultSet(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // 获取所有销售单
    public List<SalesOrder> getAllSalesOrders() {
        List<SalesOrder> orders = new ArrayList<>();
        String sql = "SELECT so.*, c.customer_name, g.goods_name " +
                "FROM sales_order so " +
                "LEFT JOIN customer c ON so.customer_id = c.customer_id " +
                "LEFT JOIN goods g ON so.goods_id = g.goods_id " +
                "ORDER BY so.create_time DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SalesOrder order = extractSalesOrderFromResultSet(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return orders;
    }

    // 更新销售单状态
    public boolean updateSalesOrderStatus(int salesOrderId, String status) {
        String sql = "UPDATE sales_order SET order_status = ? WHERE sales_order_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, salesOrderId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 添加出库记录（关联销售单）
    public boolean addOutStockRecord(int salesOrderId, int goodsId, int quantity) {
        String sql = "INSERT INTO out_stock(out_no, sales_order_id, goods_id, out_num, out_time) VALUES(?, ?, ?, ?, NOW())";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String outNo = "OUT" + System.currentTimeMillis();
            pstmt.setString(1, outNo);
            pstmt.setInt(2, salesOrderId);
            pstmt.setInt(3, goodsId);
            pstmt.setInt(4, quantity);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 查询出库记录
    public List<Map<String, Object>> getOutStockRecords() {
        List<Map<String, Object>> records = new ArrayList<>();
        String sql = "SELECT o.out_stock_id, g.goods_name, o.out_num, o.out_no, o.out_time, " +
                "g.current_stock, so.order_no as sales_order_no " +
                "FROM out_stock o " +
                "LEFT JOIN goods g ON o.goods_id = g.goods_id " +
                "LEFT JOIN sales_order so ON o.sales_order_id = so.sales_order_id " +
                "ORDER BY o.out_time DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", rs.getInt("out_stock_id"));
                record.put("type", "出库");
                record.put("goodsName", rs.getString("goods_name"));
                record.put("quantity", rs.getInt("out_num"));
                record.put("orderNo", rs.getString("sales_order_no"));
                record.put("outNo", rs.getString("out_no"));
                record.put("time", rs.getTimestamp("out_time"));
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

    // 获取所有出库记录
    public List<Map<String, Object>> getAllOutStockRecords() {
        List<Map<String, Object>> records = new ArrayList<>();

        String sql = "SELECT " +
                "o.out_stock_id, " +
                "CASE " +
                "  WHEN o.sales_order_id IS NOT NULL AND o.sales_order_id > 0 THEN '出库(销售)' " +
                "  ELSE '出库(直接)' " +
                "END as operation_type, " +
                "g.goods_name, " +
                "o.out_num, " +
                "o.out_no, " +
                "o.out_time, " +
                "(SELECT current_stock FROM goods WHERE goods_id = o.goods_id) as current_stock, " +
                "CASE " +
                "  WHEN o.sales_order_id IS NOT NULL AND o.sales_order_id > 0 THEN so.order_no " +
                "  ELSE CONCAT('直接出库-', o.out_no) " +
                "END as order_no " +
                "FROM out_stock o " +
                "LEFT JOIN goods g ON o.goods_id = g.goods_id " +
                "LEFT JOIN sales_order so ON o.sales_order_id = so.sales_order_id " +
                "ORDER BY o.out_time DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", rs.getInt("out_stock_id"));
                record.put("type", rs.getString("operation_type"));
                record.put("goodsName", rs.getString("goods_name"));
                record.put("quantity", rs.getInt("out_num"));
                record.put("orderNo", rs.getString("order_no"));
                record.put("outNo", rs.getString("out_no"));
                record.put("time", rs.getTimestamp("out_time"));
                record.put("afterStock", rs.getInt("current_stock"));
                records.add(record);
            }
        } catch (SQLException e) {
            System.err.println("获取出库记录失败: " + e.getMessage());
            e.printStackTrace();
        }
        return records;
    }

    // 根据条件查询销售单
    public List<SalesOrder> searchSalesOrders(String orderNo, String customerName, Date startDate, Date endDate) {
        List<SalesOrder> orders = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT so.*, c.customer_name, g.goods_name " +
                        "FROM sales_order so " +
                        "LEFT JOIN customer c ON so.customer_id = c.customer_id " +
                        "LEFT JOIN goods g ON so.goods_id = g.goods_id " +
                        "WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (orderNo != null && !orderNo.isEmpty()) {
            sql.append(" AND so.order_no LIKE ?");
            params.add("%" + orderNo + "%");
        }

        if (customerName != null && !customerName.isEmpty()) {
            sql.append(" AND c.customer_name LIKE ?");
            params.add("%" + customerName + "%");
        }

        if (startDate != null) {
            sql.append(" AND DATE(so.create_time) >= ?");
            params.add(new java.sql.Date(startDate.getTime()));
        }

        if (endDate != null) {
            sql.append(" AND DATE(so.create_time) <= ?");
            params.add(new java.sql.Date(endDate.getTime()));
        }

        sql.append(" ORDER BY so.create_time DESC");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                SalesOrder order = extractSalesOrderFromResultSet(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // 更新销售单信息
    public boolean updateSalesOrder(SalesOrder order) {
        String sql = "UPDATE sales_order SET sales_unit_price = ?, sales_num = ?, " +
                "total_amount = ? " +
                "WHERE sales_order_id = ? AND order_status = '未出库'";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBigDecimal(1, order.getSalesUnitPrice());
            pstmt.setInt(2, order.getSalesNum());
            pstmt.setBigDecimal(3, order.getTotalAmount());
            pstmt.setInt(4, order.getSalesOrderId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据ID获取销售单详情
    public SalesOrder getSalesOrderById(int salesOrderId) {
        String sql = "SELECT so.*, c.customer_name, g.goods_name " +
                "FROM sales_order so " +
                "LEFT JOIN customer c ON so.customer_id = c.customer_id " +
                "LEFT JOIN goods g ON so.goods_id = g.goods_id " +
                "WHERE so.sales_order_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, salesOrderId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractSalesOrderFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 从ResultSet中提取SalesOrder对象的辅助方法
    private SalesOrder extractSalesOrderFromResultSet(ResultSet rs) throws SQLException {
        SalesOrder order = new SalesOrder();
        order.setSalesOrderId(rs.getInt("sales_order_id"));
        order.setOrderNo(rs.getString("order_no"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setGoodsId(rs.getInt("goods_id"));
        order.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
        order.setSalesNum(rs.getInt("sales_num"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setGoodsName(rs.getString("goods_name"));

        // 这些字段可能在数据库中不存在，需要安全地获取
        try {
            order.setDeliveryTime(rs.getTimestamp("delivery_time"));
        } catch (SQLException e) {
            // 字段不存在，设置为null
            order.setDeliveryTime(null);
        }

        try {
            order.setRemarks(rs.getString("remarks"));
        } catch (SQLException e) {
            // 字段不存在，设置为空字符串
            order.setRemarks("");
        }

        try {
            order.setGoodsType(rs.getString("goods_type"));
        } catch (SQLException e) {
            // 字段不存在，设置为空字符串
            order.setGoodsType("");
        }

        return order;
    }
}