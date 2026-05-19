package dao;

import model.CanBo;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CanBoDAO {

    public List<CanBo> getAll() {
        List<CanBo> list = new ArrayList<>();
        String sql = "SELECT * FROM CanBo";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CanBo cb = new CanBo();
                cb.setMaCB(rs.getString("ma_gv"));
                cb.setHoTen(rs.getString("ho_ten"));
                Date date = rs.getDate("ngay_sinh");
                if (date != null) {
                    cb.setNgaySinh(date.toLocalDate());
                }
                cb.setDonVi(rs.getString("don_vi"));
                list.add(cb);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void insertAll(List<CanBo> list) {
        String sql = "INSERT INTO CanBo (ma_gv, ho_ten, ngay_sinh, don_vi) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE ho_ten=VALUES(ho_ten), ngay_sinh=VALUES(ngay_sinh), don_vi=VALUES(don_vi)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (CanBo cb : list) {
                pstmt.setString(1, cb.getMaCB());
                pstmt.setString(2, cb.getHoTen());
                if (cb.getNgaySinh() != null) {
                    pstmt.setDate(3, Date.valueOf(cb.getNgaySinh()));
                } else {
                    pstmt.setNull(3, Types.DATE);
                }
                pstmt.setString(4, cb.getDonVi());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteAll() {
        String sql = "DELETE FROM CanBo";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
