package dao;

import model.PhongThi;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongThiDAO {

    public List<PhongThi> getAll() {
        List<PhongThi> list = new ArrayList<>();
        String sql = "SELECT * FROM PhongThi";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PhongThi pt = new PhongThi();
                pt.setMaPhong(rs.getString("phong_thi"));
                pt.setDiaDiem(rs.getString("ghi_chu"));
                list.add(pt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void insertAll(List<PhongThi> list) {
        String sql = "INSERT INTO PhongThi (phong_thi, ghi_chu) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE ghi_chu=VALUES(ghi_chu)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (PhongThi pt : list) {
                pstmt.setString(1, pt.getMaPhong());
                pstmt.setString(2, pt.getDiaDiem());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteAll() {
        String sql = "DELETE FROM PhongThi";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
