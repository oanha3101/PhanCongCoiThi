package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {

    private static final String URL = "jdbc:mysql://localhost:3307/exam_assignment_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = ""; // Thay đổi theo mật khẩu của bạn

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy Driver MySQL: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void initDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Bảng Users
            stmt.execute("CREATE TABLE IF NOT EXISTS Users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password VARCHAR(100) NOT NULL, " +
                    "role VARCHAR(20) NOT NULL)");

            // Tạo admin mặc định nếu chưa có
            stmt.execute("INSERT IGNORE INTO Users (username, password, role) VALUES ('admin', 'admin', 'admin')");
            stmt.execute("INSERT IGNORE INTO Users (username, password, role) VALUES ('user', 'user', 'user')");

            // Bảng CanBo
            stmt.execute("CREATE TABLE IF NOT EXISTS CanBo (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "ma_gv VARCHAR(20) NOT NULL UNIQUE, " +
                    "ho_ten VARCHAR(100) NOT NULL, " +
                    "ngay_sinh DATE, " +
                    "don_vi VARCHAR(200))");

            // Bảng PhongThi
            stmt.execute("CREATE TABLE IF NOT EXISTS PhongThi (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "phong_thi VARCHAR(50) NOT NULL UNIQUE, " +
                    "ghi_chu VARCHAR(200))");

            // Bảng DotPhanCong
            stmt.execute("CREATE TABLE IF NOT EXISTS DotPhanCong (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "thoi_gian_tao DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "so_phong INT NOT NULL, " +
                    "so_can_bo INT NOT NULL)");

            // Bảng PhanCong
            stmt.execute("CREATE TABLE IF NOT EXISTS PhanCong (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "dot_id INT NOT NULL, " +
                    "ma_phong VARCHAR(50) NOT NULL, " +
                    "ma_gv VARCHAR(20) NOT NULL, " +
                    "vi_tri INT NOT NULL, " +
                    "ca_thi INT NOT NULL, " +
                    "FOREIGN KEY (dot_id) REFERENCES DotPhanCong(id) ON DELETE CASCADE)");

            // Bảng GiamSat
            stmt.execute("CREATE TABLE IF NOT EXISTS GiamSat (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "dot_id INT NOT NULL, " +
                    "ma_gv VARCHAR(20) NOT NULL, " +
                    "ca_thi INT NOT NULL DEFAULT 1, " +
                    "danh_sach_phong TEXT, " +
                    "FOREIGN KEY (dot_id) REFERENCES DotPhanCong(id) ON DELETE CASCADE)");

            try {
                stmt.execute("ALTER TABLE GiamSat ADD COLUMN ca_thi INT NOT NULL DEFAULT 1");
            } catch (SQLException ignored) {
                // Cot da ton tai tren DB cu.
            }

            System.out.println("Database đã được khởi tạo thành công.");
        } catch (SQLException e) {
            System.err.println("Lỗi khởi tạo Database: " + e.getMessage());
        }
    }
}
