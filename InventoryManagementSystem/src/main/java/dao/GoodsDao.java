package main.java.dao;

import main.java.entity.Goods;
import main.java.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoodsDao {

    // 获取所有商品
    public List<Goods> getAllGoods() {
        List<Goods> goodsList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM goods ORDER BY goods_id";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Goods goods = new Goods();
                goods.setGoodsId(rs.getInt("goods_id"));
                goods.setGoodsName(rs.getString("goods_name"));
                goods.setGoodsType(rs.getString("goods_type"));
                goods.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                goods.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
                goods.setCurrentStock(rs.getInt("current_stock"));
                goods.setStockMin(rs.getInt("stock_min"));
                goods.setStockMax(rs.getInt("stock_max"));
                goodsList.add(goods);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return goodsList;
    }

    // 根据ID获取商品
    public Goods getGoodsById(int goodsId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM goods WHERE goods_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, goodsId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Goods goods = new Goods();
                goods.setGoodsId(rs.getInt("goods_id"));
                goods.setGoodsName(rs.getString("goods_name"));
                goods.setGoodsType(rs.getString("goods_type"));
                goods.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                goods.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
                goods.setCurrentStock(rs.getInt("current_stock"));
                goods.setStockMin(rs.getInt("stock_min"));
                goods.setStockMax(rs.getInt("stock_max"));
                return goods;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    // 根据名称搜索商品
    public List<Goods> searchGoodsByName(String keyword) {
        List<Goods> goodsList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM goods WHERE goods_name LIKE ? ORDER BY goods_id";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + keyword + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Goods goods = new Goods();
                goods.setGoodsId(rs.getInt("goods_id"));
                goods.setGoodsName(rs.getString("goods_name"));
                goods.setGoodsType(rs.getString("goods_type"));
                goods.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                goods.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
                goods.setCurrentStock(rs.getInt("current_stock"));
                goods.setStockMin(rs.getInt("stock_min"));
                goods.setStockMax(rs.getInt("stock_max"));
                goodsList.add(goods);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return goodsList;
    }

    // 根据编码搜索商品
    public List<Goods> searchGoodsByCode(String code) {
        List<Goods> goodsList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            // 去除可能的G前缀
            if (code.startsWith("G") || code.startsWith("g")) {
                code = code.substring(1);
            }

            // 尝试解析为数字
            try {
                int goodsId = Integer.parseInt(code);
                String sql = "SELECT * FROM goods WHERE goods_id = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, goodsId);
                rs = pstmt.executeQuery();

                while (rs.next()) {
                    Goods goods = new Goods();
                    goods.setGoodsId(rs.getInt("goods_id"));
                    goods.setGoodsName(rs.getString("goods_name"));
                    goods.setGoodsType(rs.getString("goods_type"));
                    goods.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                    goods.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
                    goods.setCurrentStock(rs.getInt("current_stock"));
                    goods.setStockMin(rs.getInt("stock_min"));
                    goods.setStockMax(rs.getInt("stock_max"));
                    goodsList.add(goods);
                }
            } catch (NumberFormatException e) {
                // 如果不是数字，按模糊匹配搜索
                String sql = "SELECT * FROM goods WHERE CONCAT('G', LPAD(goods_id, 5, '0')) LIKE ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, "%" + code + "%");
                rs = pstmt.executeQuery();

                while (rs.next()) {
                    Goods goods = new Goods();
                    goods.setGoodsId(rs.getInt("goods_id"));
                    goods.setGoodsName(rs.getString("goods_name"));
                    goods.setGoodsType(rs.getString("goods_type"));
                    goods.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                    goods.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
                    goods.setCurrentStock(rs.getInt("current_stock"));
                    goods.setStockMin(rs.getInt("stock_min"));
                    goods.setStockMax(rs.getInt("stock_max"));
                    goodsList.add(goods);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return goodsList;
    }

    // 根据类别搜索商品
    public List<Goods> searchGoodsByType(String type) {
        List<Goods> goodsList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM goods WHERE goods_type LIKE ? ORDER BY goods_id";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + type + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Goods goods = new Goods();
                goods.setGoodsId(rs.getInt("goods_id"));
                goods.setGoodsName(rs.getString("goods_name"));
                goods.setGoodsType(rs.getString("goods_type"));
                goods.setPurchaseUnitPrice(rs.getBigDecimal("purchase_unit_price"));
                goods.setSalesUnitPrice(rs.getBigDecimal("sales_unit_price"));
                goods.setCurrentStock(rs.getInt("current_stock"));
                goods.setStockMin(rs.getInt("stock_min"));
                goods.setStockMax(rs.getInt("stock_max"));
                goodsList.add(goods);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return goodsList;
    }

    // 添加商品
    public boolean addGoods(Goods goods) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO goods(goods_name, goods_type, purchase_unit_price, sales_unit_price, current_stock, stock_min, stock_max) " +
                    "VALUES(?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, goods.getGoodsName());
            pstmt.setString(2, goods.getGoodsType());
            pstmt.setBigDecimal(3, goods.getPurchaseUnitPrice());
            pstmt.setBigDecimal(4, goods.getSalesUnitPrice());
            pstmt.setInt(5, goods.getCurrentStock());
            pstmt.setInt(6, goods.getStockMin());
            pstmt.setInt(7, goods.getStockMax());

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    // 更新商品
    public boolean updateGoods(Goods goods) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE goods SET goods_name = ?, goods_type = ?, purchase_unit_price = ?, " +
                    "sales_unit_price = ?, stock_min = ?, stock_max = ? WHERE goods_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, goods.getGoodsName());
            pstmt.setString(2, goods.getGoodsType());
            pstmt.setBigDecimal(3, goods.getPurchaseUnitPrice());
            pstmt.setBigDecimal(4, goods.getSalesUnitPrice());
            pstmt.setInt(5, goods.getStockMin());
            pstmt.setInt(6, goods.getStockMax());
            pstmt.setInt(7, goods.getGoodsId());

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    // 删除商品
    public boolean deleteGoods(int goodsId) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM goods WHERE goods_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, goodsId);

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    // 更新库存
    public boolean updateStock(int goodsId, int quantity) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE goods SET current_stock = current_stock + ? WHERE goods_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, goodsId);

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }
}