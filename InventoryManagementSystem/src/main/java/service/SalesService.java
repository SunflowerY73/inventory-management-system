package main.java.service;

import main.java.dao.*;
import main.java.entity.Customer;
import main.java.entity.Goods;
import main.java.entity.SalesOrder;
import main.java.util.DBUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SalesService {
    private SalesOrderDao salesOrderDao = new SalesOrderDao();
    private CustomerDao customerDao = new CustomerDao();
    private GoodsDao goodsDao = new GoodsDao();

    // 根据名称搜索客户
    public List<Customer> searchCustomers(String keyword) {
        try {
            return customerDao.searchCustomersByName(keyword);
        } catch (Exception e) {
            System.err.println("搜索客户失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 获取出库记录
    public List<Map<String, Object>> getOutStockRecords() {
        try {
            return salesOrderDao.getAllOutStockRecords();
        } catch (Exception e) {
            System.err.println("获取出库记录失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 获取所有客户
    public List<Customer> getAllCustomers() {
        try {
            return customerDao.getAllCustomers();
        } catch (Exception e) {
            System.err.println("获取所有客户失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 获取所有销售单
    public List<SalesOrder> getAllSalesOrders() {
        try {
            return salesOrderDao.getAllSalesOrders();
        } catch (Exception e) {
            System.err.println("获取所有销售单失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 根据状态获取销售单
    public List<SalesOrder> getSalesOrdersByStatus(String status) {
        try {
            return salesOrderDao.getSalesOrdersByStatus(status);
        } catch (Exception e) {
            System.err.println("按状态获取销售单失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 添加客户
    public boolean addCustomer(String customerName, String contact) {
        try {
            Customer customer = new Customer(customerName, contact);
            return customerDao.addCustomer(customer);
        } catch (Exception e) {
            System.err.println("添加客户失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 创建销售单
    public boolean createSalesOrder(int customerId, int goodsId, BigDecimal salesUnitPrice, int salesNum) {
        try {
            // 生成销售单号（SO+日期+序号）
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(new Date());
            String orderNo = "SO" + dateStr + (System.currentTimeMillis() % 10000);

            // 计算总金额
            BigDecimal totalAmount = salesUnitPrice.multiply(BigDecimal.valueOf(salesNum));

            SalesOrder order = new SalesOrder();
            order.setOrderNo(orderNo);
            order.setCustomerId(customerId);
            order.setGoodsId(goodsId);
            order.setSalesUnitPrice(salesUnitPrice);
            order.setSalesNum(salesNum);
            order.setTotalAmount(totalAmount);
            order.setOrderStatus("未出库");

            return salesOrderDao.addSalesOrder(order);
        } catch (Exception e) {
            System.err.println("创建销售单失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 创建销售单（带发货时间和备注）
    public boolean createSalesOrder(int customerId, int goodsId, BigDecimal salesUnitPrice,
                                    int salesNum, Date deliveryTime, String remarks) {
        try {
            // 生成销售单号
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(new Date());
            String orderNo = "SO" + dateStr + (System.currentTimeMillis() % 10000);

            // 计算总金额
            BigDecimal totalAmount = salesUnitPrice.multiply(BigDecimal.valueOf(salesNum));

            SalesOrder order = new SalesOrder();
            order.setOrderNo(orderNo);
            order.setCustomerId(customerId);
            order.setGoodsId(goodsId);
            order.setSalesUnitPrice(salesUnitPrice);
            order.setSalesNum(salesNum);
            order.setTotalAmount(totalAmount);
            order.setOrderStatus("未出库");
            order.setDeliveryTime(deliveryTime);
            order.setRemarks(remarks);

            return salesOrderDao.addSalesOrder(order);

        } catch (Exception e) {
            System.err.println("创建销售单失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 查询销售单（支持筛选）
    public List<SalesOrder> searchSalesOrders(String orderNo, String customerName, Date startDate, Date endDate) {
        try {
            return salesOrderDao.searchSalesOrders(orderNo, customerName, startDate, endDate);
        } catch (Exception e) {
            System.err.println("查询销售单失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 获取销售单详情
    public SalesOrder getSalesOrderById(int salesOrderId) {
        try {
            return salesOrderDao.getSalesOrderById(salesOrderId);
        } catch (Exception e) {
            System.err.println("获取销售单详情失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // 根据销售单号获取销售单
    public SalesOrder getSalesOrderByOrderNo(String orderNo) {
        List<SalesOrder> allOrders = getAllSalesOrders();
        for (SalesOrder order : allOrders) {
            if (order.getOrderNo().equals(orderNo)) {
                return order;
            }
        }
        return null;
    }

    // 更新销售单
    public boolean updateSalesOrder(SalesOrder order) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("无法获取数据库连接");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. 检查销售单是否存在及状态
            String checkSql = "SELECT order_status, sales_num FROM sales_order WHERE sales_order_id = ?";
            String status = "";
            int oldSalesNum = 0;

            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setInt(1, order.getSalesOrderId());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    status = rs.getString("order_status");
                    oldSalesNum = rs.getInt("sales_num");
                } else {
                    System.err.println("销售单不存在: " + order.getSalesOrderId());
                    conn.rollback();
                    return false;
                }
            }

            // 2. 检查是否可以更新（只能更新未出库的销售单）
            if ("已出库".equals(status)) {
                System.err.println("已出库的销售单不能更新: " + order.getSalesOrderId());
                conn.rollback();
                return false;
            }

            // 3. 检查库存是否充足（如果数量有变化）
            if (order.getSalesNum() > oldSalesNum) {
                int additionalQuantity = order.getSalesNum() - oldSalesNum;
                SalesOrder oldOrder = getSalesOrderById(order.getSalesOrderId());
                Goods goods = goodsDao.getGoodsById(oldOrder.getGoodsId());

                if (goods.getCurrentStock() < additionalQuantity) {
                    System.err.println("库存不足，无法增加销售数量");
                    conn.rollback();
                    return false;
                }
            }

            // 4. 更新销售单
            String updateSql = "UPDATE sales_order SET sales_unit_price = ?, sales_num = ?, total_amount = ? WHERE sales_order_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setBigDecimal(1, order.getSalesUnitPrice());
                pstmt.setInt(2, order.getSalesNum());
                pstmt.setBigDecimal(3, order.getTotalAmount());
                pstmt.setInt(4, order.getSalesOrderId());

                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("销售单更新成功: " + order.getSalesOrderId());
                    return true;
                } else {
                    conn.rollback();
                    System.err.println("更新销售单失败: " + order.getSalesOrderId());
                    return false;
                }
            }

        } catch (Exception e) {
            System.err.println("更新销售单时发生错误: " + e.getMessage());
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

    // 获取未出库的销售单
    public List<SalesOrder> getUnstockedSalesOrders() {
        try {
            return salesOrderDao.getSalesOrdersByStatus("未出库");
        } catch (Exception e) {
            System.err.println("获取未出库销售单失败: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 关联出库方法（带出库数量参数）
    public boolean associateStockOut(int salesOrderId, int quantity) {
        try {
            System.out.println("开始关联出库操作，销售单ID: " + salesOrderId + ", 数量: " + quantity);

            // 获取销售单信息
            SalesOrder order = getSalesOrderById(salesOrderId);
            if (order == null) {
                System.err.println("错误：未找到销售单，ID: " + salesOrderId);
                return false;
            }

            System.out.println("找到销售单: " + order.getOrderNo() +
                    ", 状态: " + order.getOrderStatus() +
                    ", 商品: " + order.getGoodsName() +
                    ", 销售数量: " + order.getSalesNum());

            // 检查是否已经出库
            if ("已出库".equals(order.getOrderStatus())) {
                System.err.println("错误：销售单已出库");
                return false;
            }

            // 获取商品信息
            Goods goods = goodsDao.getGoodsById(order.getGoodsId());
            if (goods == null) {
                System.err.println("错误：未找到商品，ID: " + order.getGoodsId());
                return false;
            }

            System.out.println("商品信息: " + goods.getGoodsName() +
                    ", 当前库存: " + goods.getCurrentStock());

            // 检查库存是否充足
            if (goods.getCurrentStock() < quantity) {
                System.err.println("错误：库存不足！当前库存：" + goods.getCurrentStock() +
                        "，出库数量：" + quantity);
                return false;
            }

            // 执行出库操作
            boolean success = performStockOut(salesOrderId, order.getGoodsId(), quantity);

            // 检查出库记录
            if (success) {
                System.out.println("出库成功，检查出库记录...");
                checkOutStockRecords();
            }

            return success;

        } catch (Exception e) {
            System.err.println("关联出库异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 执行出库操作的核心方法
    private boolean performStockOut(int salesOrderId, int goodsId, int quantity) {
        Connection conn = null;
        try {
            System.out.println("执行出库：销售单ID=" + salesOrderId + ", 商品ID=" + goodsId + ", 数量=" + quantity);

            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("无法获取数据库连接");
                return false;
            }

            // 开始事务
            conn.setAutoCommit(false);
            System.out.println("开始数据库事务");

            // 1. 更新销售单状态为"已出库"
            boolean statusUpdated = salesOrderDao.updateSalesOrderStatus(salesOrderId, "已出库");
            System.out.println("更新销售单状态: " + (statusUpdated ? "成功" : "失败"));

            if (!statusUpdated) {
                conn.rollback();
                System.err.println("更新销售单状态失败，事务回滚");
                return false;
            }

            // 2. 更新商品库存（减少库存）
            // 注意：出库是减少库存，所以 quantity 应该是负数
            boolean stockUpdated = goodsDao.updateStock(goodsId, -quantity);
            System.out.println("更新商品库存: " + (stockUpdated ? "成功" : "失败"));

            if (!stockUpdated) {
                conn.rollback();
                System.err.println("更新商品库存失败，事务回滚");
                // 回滚销售单状态
                salesOrderDao.updateSalesOrderStatus(salesOrderId, "未出库");
                return false;
            }

            // 3. 添加出库记录
            boolean recordAdded = salesOrderDao.addOutStockRecord(salesOrderId, goodsId, quantity);
            System.out.println("添加出库记录: " + (recordAdded ? "成功" : "失败"));

            if (!recordAdded) {
                conn.rollback();
                System.err.println("添加出库记录失败，事务回滚");
                // 回滚库存和销售单状态
                goodsDao.updateStock(goodsId, quantity); // 加回库存
                salesOrderDao.updateSalesOrderStatus(salesOrderId, "未出库");
                return false;
            }

            // 提交事务
            conn.commit();
            System.out.println("事务提交成功");
            return true;

        } catch (Exception e) {
            System.err.println("执行出库操作异常: " + e.getMessage());
            e.printStackTrace();

            // 回滚事务
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("异常回滚事务");
                } catch (SQLException ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            // 恢复自动提交并关闭连接
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                    System.out.println("数据库连接已关闭");
                } catch (SQLException e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }

    // 删除销售单
    public boolean deleteSalesOrder(String orderNo) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("无法获取数据库连接");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. 检查销售单是否存在及状态
            String checkSql = "SELECT sales_order_id, order_status FROM sales_order WHERE order_no = ?";
            int salesOrderId = 0;
            String status = "";

            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setString(1, orderNo);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    salesOrderId = rs.getInt("sales_order_id");
                    status = rs.getString("order_status");
                } else {
                    System.err.println("销售单不存在: " + orderNo);
                    conn.rollback();
                    return false;
                }
            }

            // 2. 检查是否可以删除（只能删除未出库的销售单）
            if ("已出库".equals(status)) {
                System.err.println("已出库的销售单不能删除: " + orderNo);
                conn.rollback();
                return false;
            }

            // 3. 删除销售单
            String deleteSql = "DELETE FROM sales_order WHERE sales_order_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setInt(1, salesOrderId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("销售单删除成功: " + orderNo);
                    return true;
                } else {
                    conn.rollback();
                    System.err.println("删除销售单失败: " + orderNo);
                    return false;
                }
            }

        } catch (Exception e) {
            System.err.println("删除销售单时发生错误: " + e.getMessage());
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

    public boolean updateCustomer(int customerId, String name, String contact) {
        // 实现逻辑
        Customer customer = new Customer(name, contact);
        customer.setCustomerId(customerId);
        return customerDao.updateCustomer(customer);
    }

    public boolean deleteCustomer(int customerId) {
        // 删除前可以添加一些业务逻辑检查，比如检查是否有未完成的销售单
        return customerDao.deleteCustomer(customerId);
    }
    // 调试方法：检查是否有出库记录
    public void checkOutStockRecords() {
        try {
            List<Map<String, Object>> records = salesOrderDao.getAllOutStockRecords();
            System.out.println("当前出库记录数量: " + records.size());
            for (Map<String, Object> record : records) {
                System.out.println("出库记录: " + record);
            }
        } catch (Exception e) {
            System.err.println("检查出库记录失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}