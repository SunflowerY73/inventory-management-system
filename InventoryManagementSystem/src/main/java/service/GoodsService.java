package main.java.service;

import main.java.dao.GoodsDao;
import main.java.entity.Goods;
import main.java.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;

public class GoodsService {
    private GoodsDao goodsDao = new GoodsDao();

    // 添加商品
    public boolean addGoods(String name, String type, BigDecimal purchasePrice,
                            BigDecimal salesPrice, int stockMin, int stockMax) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("商品名称不能为空");
            return false;
        }

        if (purchasePrice.compareTo(BigDecimal.ZERO) < 0 || salesPrice.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("价格不能为负数");
            return false;
        }

        if (stockMin < 0 || stockMax < stockMin) {
            System.out.println("库存设置无效");
            return false;
        }

        Goods goods = new Goods(name, type, purchasePrice, salesPrice, stockMin, stockMax);
        return goodsDao.addGoods(goods);
    }

    // 获取所有商品
    public List<Goods> getAllGoods() {
        return goodsDao.getAllGoods();
    }

    // 根据ID获取商品
    public Goods getGoodsById(int goodsId) {
        return goodsDao.getGoodsById(goodsId);
    }

    // 搜索商品（按名称）
    public List<Goods> searchGoods(String keyword) {
        return goodsDao.searchGoodsByName(keyword);
    }

    // 按编码搜索商品
    public List<Goods> searchGoodsByCode(String code) {
        return goodsDao.searchGoodsByCode(code);
    }

    // 按类别搜索商品
    public List<Goods> searchGoodsByType(String type) {
        return goodsDao.searchGoodsByType(type);
    }

    // 更新商品
    public boolean updateGoods(int goodsId, String name, String type,
                               BigDecimal purchasePrice, BigDecimal salesPrice,
                               int stockMin, int stockMax) {
        Goods goods = goodsDao.getGoodsById(goodsId);
        if (goods == null) {
            System.out.println("商品不存在");
            return false;
        }

        goods.setGoodsName(name);
        goods.setGoodsType(type);
        goods.setPurchaseUnitPrice(purchasePrice);
        goods.setSalesUnitPrice(salesPrice);
        goods.setStockMin(stockMin);
        goods.setStockMax(stockMax);

        return goodsDao.updateGoods(goods);
    }

    // 删除商品
    public boolean deleteGoods(int goodsId) {
        // 检查商品是否存在
        Goods goods = goodsDao.getGoodsById(goodsId);
        if (goods == null) {
            System.out.println("商品不存在");
            return false;
        }

        // 检查商品是否有库存
        if (goods.getCurrentStock() > 0) {
            System.out.println("商品还有库存，无法删除");
            return false;
        }

        return goodsDao.deleteGoods(goodsId);
    }

    // 显示商品列表
    public void displayGoods(List<Goods> goodsList) {
        if (goodsList.isEmpty()) {
            System.out.println("没有商品数据");
            return;
        }

        System.out.println("\n商品列表：");
        System.out.println("========================================================================================");
        System.out.printf("%-5s %-15s %-10s %-10s %-10s %-8s %-8s %-8s%n",
                "ID", "商品名称", "类别", "采购价", "销售价", "库存", "下限", "上限");
        System.out.println("========================================================================================");

        for (Goods goods : goodsList) {
            System.out.printf("%-5d %-15s %-10s %-10.2f %-10.2f %-8d %-8d %-8d%n",
                    goods.getGoodsId(),
                    goods.getGoodsName(),
                    goods.getGoodsType(),
                    goods.getPurchaseUnitPrice(),
                    goods.getSalesUnitPrice(),
                    goods.getCurrentStock(),
                    goods.getStockMin(),
                    goods.getStockMax());
        }
        System.out.println("========================================================================================");
    }

    // 检查库存预警
    public void checkStockWarning(Goods goods) {
        if (goods.getCurrentStock() < goods.getStockMin()) {
            System.out.println("⚠️ 库存预警: " + goods.getGoodsName() +
                    " 当前库存 " + goods.getCurrentStock() +
                    " 件，低于下限 " + goods.getStockMin() + " 件");
        } else if (goods.getCurrentStock() > goods.getStockMax()) {
            System.out.println("⚠️ 库存预警: " + goods.getGoodsName() +
                    " 当前库存 " + goods.getCurrentStock() +
                    " 件，高于上限 " + goods.getStockMax() + " 件");
        }
    }

    // 出库操作
    public boolean stockOut(int goodsId, int quantity) {
        Connection conn = null;
        try {
            System.out.println("开始出库操作：商品ID=" + goodsId + ", 数量=" + quantity);

            // 获取数据库连接
            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("错误：无法获取数据库连接");
                return false;
            }

            // 设置手动提交事务
            conn.setAutoCommit(false);
            System.out.println("数据库连接成功，开始事务");

            // 1. 检查商品是否存在和库存是否充足
            String checkSql = "SELECT goods_name, current_stock FROM goods WHERE goods_id = ?";
            PreparedStatement checkStmt = null;
            ResultSet rs = null;
            String goodsName = null;
            try {
                checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, goodsId);
                rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    System.err.println("错误：商品不存在，ID: " + goodsId);
                    conn.rollback();
                    return false;
                }

                goodsName = rs.getString("goods_name");
                int currentStock = rs.getInt("current_stock");
                System.out.println("商品信息：" + goodsName + "，当前库存：" + currentStock);

                if (currentStock < quantity) {
                    System.err.println("错误：库存不足，当前库存：" + currentStock + "，需要：" + quantity);
                    conn.rollback();
                    return false;
                }
            } finally {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
            }

            // 2. 更新库存
            String updateStockSql = "UPDATE goods SET current_stock = current_stock - ? WHERE goods_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateStockSql)) {
                pstmt.setInt(1, quantity);
                pstmt.setInt(2, goodsId);
                int updatedRows = pstmt.executeUpdate();

                if (updatedRows <= 0) {
                    System.err.println("错误：更新库存失败，商品ID: " + goodsId);
                    conn.rollback();
                    return false;
                }
                System.out.println("库存更新成功，影响行数：" + updatedRows);
            }

            // 3. 生成出库记录
            String insertRecordSql = "INSERT INTO out_stock(out_no, goods_id, out_num, out_time) VALUES(?, ?, ?, NOW())";
            try (PreparedStatement pstmt = conn.prepareStatement(insertRecordSql)) {
                // 生成简短的出库单号：OUT + 时间戳后8位
                String timestampStr = String.valueOf(System.currentTimeMillis());
                String shortTimestamp = timestampStr.substring(timestampStr.length() - 8);
                String outNo = "OUT" + shortTimestamp;
                pstmt.setString(1, outNo);
                pstmt.setInt(2, goodsId);
                pstmt.setInt(3, quantity);
                int insertedRows = pstmt.executeUpdate();

                if (insertedRows <= 0) {
                    System.err.println("错误：插入出库记录失败");
                    conn.rollback();
                    return false;
                }
                System.out.println("出库记录插入成功，单号：" + outNo);
            }

            // 4. 提交事务
            conn.commit();
            System.out.println("出库成功：商品ID=" + goodsId + ", 数量=" + quantity + ", 商品名称=" + goodsName);
            return true;

        } catch (Exception e) {
            System.err.println("出库操作失败: " + e.getClass().getName() + ": " + e.getMessage());

            // 回滚事务
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("事务已回滚");
                } catch (SQLException ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }

            // 打印详细堆栈
            e.printStackTrace();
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

    // 简单出库方法
    public boolean simpleStockOut(int goodsId, int quantity) {
        System.out.println("使用简单出库方法：商品ID=" + goodsId + ", 数量=" + quantity);

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            if (conn == null) {
                System.err.println("错误：无法获取数据库连接");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. 更新库存
            String updateSql = "UPDATE goods SET current_stock = current_stock - ? WHERE goods_id = ? AND current_stock >= ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setInt(1, quantity);
                pstmt.setInt(2, goodsId);
                pstmt.setInt(3, quantity);

                int result = pstmt.executeUpdate();
                if (result <= 0) {
                    conn.rollback();
                    System.err.println("简单出库失败：可能库存不足或商品不存在");
                    return false;
                }
            }

            // 2. 生成出库记录
            String insertSql = "INSERT INTO out_stock(out_no, goods_id, out_num, out_time) VALUES(?, ?, ?, NOW())";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                // 生成简短的出库单号：SIM + 随机数
                Random random = new Random();
                String outNo = "SIM" + (100000 + random.nextInt(900000)); // SIM100000-SIM999999
                pstmt.setString(1, outNo);
                pstmt.setInt(2, goodsId);
                pstmt.setInt(3, quantity);

                int insertedRows = pstmt.executeUpdate();
                if (insertedRows <= 0) {
                    conn.rollback();
                    System.err.println("生成出库记录失败");
                    return false;
                }
                System.out.println("生成出库记录，单号：" + outNo);
            }

            // 3. 提交事务
            conn.commit();
            System.out.println("简单出库成功，已生成出库记录");
            return true;

        } catch (SQLException e) {
            System.err.println("简单出库操作失败: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("回滚失败: " + ex.getMessage());
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }
}