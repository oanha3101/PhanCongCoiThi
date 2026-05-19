package dao;

import model.GiamSat;
import model.PhanCong;
import model.PhongThi;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PhanCongDAO {

    public int saveDotPhanCong(int soPhong, int soCanBo) {
        String sql = "INSERT INTO DotPhanCong (so_phong, so_can_bo) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, soPhong);
            pstmt.setInt(2, soCanBo);
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public void savePhanCongList(int dotId, List<PhanCong> list) {
        String sql = "INSERT INTO PhanCong (dot_id, ma_phong, ma_gv, vi_tri, ca_thi) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (PhanCong pc : list) {
                pstmt.setInt(1, dotId);
                pstmt.setString(2, pc.getPhongThi().getMaPhong());
                pstmt.setString(3, pc.getCanBo().getMaCB());
                pstmt.setInt(4, pc.getViTri());
                pstmt.setInt(5, pc.getCaThi());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            conn.commit();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void saveGiamSatList(int dotId, List<GiamSat> list) {
        String sql = "INSERT INTO GiamSat (dot_id, ma_gv, ca_thi, danh_sach_phong) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (GiamSat gs : list) {
                pstmt.setInt(1, dotId);
                pstmt.setString(2, gs.getCanBo().getMaCB());
                pstmt.setInt(3, gs.getCaThi());
                String dsPhong = gs.getDanhSachPhong().stream()
                        .map(PhongThi::getMaPhong)
                        .collect(Collectors.joining(", "));
                pstmt.setString(4, dsPhong);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            conn.commit();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Lay danh sach PhanCong cua dot moi nhat tu DB.
     */
    public List<PhanCong> getLatestPhanCongList() {
        List<PhanCong> result = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rsDot = st.executeQuery("SELECT MAX(id) FROM DotPhanCong")) {
            if (!rsDot.next() || rsDot.getObject(1) == null) return result;
            int dotId = rsDot.getInt(1);
            String sql = "SELECT pc.ma_gv, pc.ma_phong, pc.vi_tri, pc.ca_thi, " +
                         "cb.ho_ten, cb.don_vi, pt.ghi_chu " +
                         "FROM PhanCong pc " +
                         "JOIN CanBo cb ON pc.ma_gv = cb.ma_gv " +
                         "JOIN PhongThi pt ON pc.ma_phong = pt.phong_thi " +
                         "WHERE pc.dot_id = ? ORDER BY pc.ca_thi, pc.ma_phong, pc.vi_tri";
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, dotId);
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    model.CanBo cb = new model.CanBo(rs.getString("ma_gv"), rs.getString("ho_ten"), null, rs.getString("don_vi"));
                    model.PhongThi pt = new model.PhongThi(rs.getString("ma_phong"), rs.getString("ghi_chu"));
                    result.add(new PhanCong(cb, pt, rs.getInt("vi_tri"), rs.getInt("ca_thi")));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return result;
    }

    /**
     * Lay danh sach GiamSat cua dot moi nhat tu DB.
     */
    public List<GiamSat> getLatestGiamSatList() {
        List<GiamSat> result = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rsDot = st.executeQuery("SELECT MAX(id) FROM DotPhanCong")) {
            if (!rsDot.next() || rsDot.getObject(1) == null) return result;
            int dotId = rsDot.getInt(1);
            String sql = "SELECT gs.ma_gv, gs.ca_thi, gs.danh_sach_phong, cb.ho_ten, cb.don_vi " +
                         "FROM GiamSat gs JOIN CanBo cb ON gs.ma_gv = cb.ma_gv " +
                         "WHERE gs.dot_id = ? ORDER BY gs.ca_thi, gs.ma_gv";
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, dotId);
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    model.CanBo cb = new model.CanBo(rs.getString("ma_gv"), rs.getString("ho_ten"), null, rs.getString("don_vi"));
                    String dsPhongStr = rs.getString("danh_sach_phong");
                    List<model.PhongThi> dsPhong = new ArrayList<>();
                    if (dsPhongStr != null && !dsPhongStr.trim().isEmpty()) {
                        for (String ma : dsPhongStr.split(",")) {
                            dsPhong.add(new model.PhongThi(ma.trim(), ""));
                        }
                    }
                    result.add(new GiamSat(cb, dsPhong, rs.getInt("ca_thi")));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return result;
    }
}
