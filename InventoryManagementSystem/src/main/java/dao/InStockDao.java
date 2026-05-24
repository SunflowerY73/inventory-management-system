// InStockDao.java
package main.java.dao;

import main.java.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InStockDao {
    // 添加入库记录
    public boolean addInStockRecord(int purchaseOrderId, int goodsId, int quantity, String inNo) {
        String sql = "INSERT INTO in_stock(in_no, purchase_order_id, goods_id, in_num) VALUES(?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, inNo);
            pstmt.setInt(2, purchaseOrderId);
            pstmt.setInt(3, goodsId);
            pstmt.setInt(4, quantity);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }
}