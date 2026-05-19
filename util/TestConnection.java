package util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("===== KIỂM TRA KẾT NỐI MYSQL =====");
        try {
            // 1. Kiểm tra Driver
            System.out.print("1. Kiểm tra Driver: ");
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("OK");

            // 2. Thử kết nối
            System.out.print("2. Thử kết nối tới Database: ");
            try (Connection conn = DBUtil.getConnection()) {
                if (conn != null) {
                    System.out.println("THÀNH CÔNG!");
                    
                    // 3. In thông tin Server
                    DatabaseMetaData meta = conn.getMetaData();
                    System.out.println("   - Server: " + meta.getDatabaseProductName());
                    System.out.println("   - Version: " + meta.getDatabaseProductVersion());
                    
                    // 4. Khởi tạo bảng
                    System.out.print("3. Khởi tạo các bảng: ");
                    DBUtil.initDatabase();
                    System.out.println("HOÀN TẤT.");
                }
            }
        } catch (ClassNotFoundException e) {
            System.err.println("THẤT BẠI!");
            System.err.println("   Lỗi: Không tìm thấy file mysql-connector-j-x.x.x.jar trong thư mục lib.");
        } catch (SQLException e) {
            System.err.println("THẤT BẠI!");
            System.err.println("   Lỗi SQL: " + e.getMessage());
            System.err.println("   Gợi ý: Kiểm tra xem bạn đã tạo database 'exam_assignment_db' chưa, và Username/Password trong DBUtil.java đã đúng chưa.");
        } catch (Exception e) {
            System.err.println("THẤT BẠI!");
            System.err.println("   Lỗi không xác định: " + e.getMessage());
        }
        System.out.println("==================================");
    }
}
