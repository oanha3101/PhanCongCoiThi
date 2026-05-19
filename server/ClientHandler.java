package server;

import model.CanBo;
import model.GiamSat;
import model.PhanCong;
import model.PhongThi;
import model.User;
import dao.CanBoDAO;
import dao.PhongThiDAO;
import dao.PhanCongDAO;
import dao.UserDAO;
import util.ExcelReader;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Xử lý một client trên thread riêng.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final String clientIP;
    private final Server server;

    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    // DAOs
    private final CanBoDAO canBoDAO = new CanBoDAO();
    private final PhongThiDAO phongThiDAO = new PhongThiDAO();
    private final PhanCongDAO phanCongDAO = new PhanCongDAO();
    private final UserDAO userDAO = new UserDAO();

    // Kết quả phân công (để gửi về client)
    private List<PhanCong> danhSachPhanCong;
    private List<GiamSat> danhSachGiamSat;

    public ClientHandler(Socket socket, String clientIP, Server server) {
        this.socket = socket;
        this.clientIP = clientIP;
        this.server = server;
    }

    @Override
    public void run() {
        LocalDateTime startTime = LocalDateTime.now();
        log("Bắt đầu xử lý client " + clientIP);

        try {
            oos = new ObjectOutputStream(socket.getOutputStream());
            oos.flush();
            ois = new ObjectInputStream(socket.getInputStream());

            boolean loggedIn = false;
            boolean running = true;

            while (running) {
                Object message = readMessage();
                if (message == null) {
                    log("Client " + clientIP + " ngắt kết nối đột ngột.");
                    break;
                }

                String msg = message.toString();

                if (msg.startsWith("LOGIN_REQUEST|")) {
                    loggedIn = handleLogin(msg);

                } else if (msg.startsWith("SEND_FILE|")) {
                    if (!loggedIn) {
                        sendResponse("FILE_RESPONSE|FAIL|Chưa đăng nhập");
                        continue;
                    }
                    handleReceiveFile(msg);

                } else if (msg.equals("LOAD_DATA_REQUEST")) {
                    if (!loggedIn) {
                        sendResponse("LOAD_DATA_RESPONSE|FAIL|Chưa đăng nhập");
                        continue;
                    }
                    handleLoadData();

                } else if (msg.startsWith("PHAN_CONG_REQUEST|")) {
                    if (!loggedIn) {
                        sendResponse("PHAN_CONG_REQUEST|FAIL|Chưa đăng nhập");
                        continue;
                    }
                    handlePhanCong(msg);

                } else if (msg.equals("DELETE_CANBO")) {
                    if (!loggedIn) { sendResponse("DELETE_CANBO|FAIL|Chưa đăng nhập"); continue; }
                    canBoDAO.deleteAll();
                    log("Đã xóa toàn bộ cán bộ");
                    sendResponse("DELETE_CANBO|OK");

                } else if (msg.equals("DELETE_PHONGTHI")) {
                    if (!loggedIn) { sendResponse("DELETE_PHONGTHI|FAIL|Chưa đăng nhập"); continue; }
                    phongThiDAO.deleteAll();
                    log("Đã xóa toàn bộ phòng thi");
                    sendResponse("DELETE_PHONGTHI|OK");

                } else if (msg.equals("DISCONNECT")) {
                    log("Client ngắt kết nối");
                    running = false;

                } else {
                    log("Client " + clientIP + " gửi lệnh không xác định: " + msg);
                }
            }

        } catch (SocketException e) {
            log("Client ngắt kết nối");
        } catch (SocketTimeoutException e) {
            log("Client " + clientIP + " bị timeout.");
        } catch (IOException e) {
            log("Client ngắt kết nối");
        } catch (Exception e) {
            log("Lỗi không xác định với client " + clientIP + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            close();
            Duration elapsed = Duration.between(startTime, LocalDateTime.now());
            long seconds = elapsed.getSeconds();
            log("Hoàn tất xử lý client " + clientIP + " (thời gian: " + seconds + "s)");
        }
    }

    private boolean handleLogin(String msg) throws IOException {
        String[] parts = msg.split("\\|", 3);
        if (parts.length < 3) {
            sendResponse("LOGIN_RESPONSE|FAIL|Sai dinh dang dang nhap");
            return false;
        }

        String username = parts[1];
        String password = parts[2];

        try {
            User user = userDAO.authenticate(username, password);
            if (user != null) {
                sendResponse("LOGIN_RESPONSE|OK|" + user.getRole());
                log("Client " + clientIP + " dang nhap thanh cong: " + user.getRole());
                return true;
            } else {
                sendResponse("LOGIN_RESPONSE|FAIL|Sai ten dang nhap hoac mat khau");
                log("Client " + clientIP + " dang nhap that bai.");
                return false;
            }
        } catch (java.sql.SQLException e) {
            // Loi ket noi DB — phan biet ro rang voi sai mat khau
            String errMsg = "Loi ket noi co so du lieu: " + e.getMessage();
            log("[ERROR] " + errMsg);
            sendResponse("LOGIN_RESPONSE|ERROR|" + errMsg);
            return false;
        }
    }

    private void handleReceiveFile(String msg) throws IOException {
        String[] parts = msg.split("\\|", 3);
        if (parts.length < 2) {
            sendResponse("FILE_RESPONSE|FAIL|Thiếu tên file");
            return;
        }

        String importType = null;
        String fileName;
        if (parts.length >= 3) {
            importType = parts[1];
            fileName = parts[2];
        } else {
            fileName = parts[1];
        }

        Object fileData = readMessage();
        if (!(fileData instanceof byte[])) {
            sendResponse("FILE_RESPONSE|FAIL|Dữ liệu file không hợp lệ");
            return;
        }

        byte[] data = (byte[]) fileData;
        File tempFile = File.createTempFile("server_", "_" + fileName);
        Files.write(tempFile.toPath(), data);

        try {
            ExcelReader reader = new ExcelReader(tempFile);
            String normalizedFileName = fileName.toUpperCase().replaceAll("\\s+", "");

            if ("PHONG".equalsIgnoreCase(importType)) {
                List<PhongThi> list = reader.readPhongThiList();
                if (list != null && !list.isEmpty()) {
                    phongThiDAO.insertAll(list);
                    log("Đã lưu vào DB theo panel PHONG: " + list.size() + " phòng thi");
                    sendResponse("FILE_RESPONSE|OK|" + list.size() + " phòng thi");
                } else {
                    sendResponse("FILE_RESPONSE|FAIL|File không có dữ liệu phòng thi");
                }

            } else if ("CANBO".equalsIgnoreCase(importType)) {
                List<CanBo> list = reader.readCanBoList();
                if (list != null && !list.isEmpty()) {
                    canBoDAO.insertAll(list);
                    log("Đã lưu vào DB theo panel CANBO: " + list.size() + " cán bộ");
                    sendResponse("FILE_RESPONSE|OK|" + list.size() + " cán bộ");
                } else {
                    sendResponse("FILE_RESPONSE|FAIL|File không có dữ liệu cán bộ");
                }

            } else if (normalizedFileName.contains("PHONG")) {
                List<PhongThi> list = reader.readPhongThiList();
                if (list != null && !list.isEmpty()) {
                    phongThiDAO.insertAll(list);
                    log("Đã lưu vào DB: " + list.size() + " phòng thi");
                    sendResponse("FILE_RESPONSE|OK|" + list.size() + " phòng thi");
                } else {
                    sendResponse("FILE_RESPONSE|FAIL|File không có dữ liệu phòng thi");
                }

            } else if (normalizedFileName.contains("CANBO")) {
                List<CanBo> list = reader.readCanBoList();
                if (list != null && !list.isEmpty()) {
                    canBoDAO.insertAll(list);
                    log("Đã lưu vào DB: " + list.size() + " cán bộ");
                    sendResponse("FILE_RESPONSE|OK|" + list.size() + " cán bộ");
                } else {
                    sendResponse("FILE_RESPONSE|FAIL|File không có dữ liệu cán bộ");
                }

            } else {
                // Tự động nhận diện
                List<PhongThi> rooms = null;
                List<CanBo> staff = null;
                try { staff = reader.readCanBoList(); } catch (Exception ignored) {}
                try { rooms = reader.readPhongThiList(); } catch (Exception ignored) {}

                if (rooms != null && !rooms.isEmpty() && (staff == null || staff.isEmpty() || rooms.size() < staff.size())) {
                    phongThiDAO.insertAll(rooms);
                    log("Tự động nhận diện & lưu DB: PHÒNG THI (" + rooms.size() + " phòng)");
                    sendResponse("FILE_RESPONSE|OK|" + rooms.size() + " phòng thi");
                } else if (staff != null && !staff.isEmpty()) {
                    canBoDAO.insertAll(staff);
                    log("Tự động nhận diện & lưu DB: CÁN BỘ (" + staff.size() + " cán bộ)");
                    sendResponse("FILE_RESPONSE|OK|" + staff.size() + " cán bộ");
                } else {
                    sendResponse("FILE_RESPONSE|FAIL|Không nhận diện được nội dung file");
                }
            }
        } catch (Exception e) {
            sendResponse("FILE_RESPONSE|FAIL|Lỗi: " + e.getMessage());
        } finally {
            tempFile.delete();
        }
    }

    private void handleLoadData() throws IOException {
        try {
            List<CanBo> dsCB = canBoDAO.getAll();
            List<PhongThi> dsPT = phongThiDAO.getAll();
            List<model.PhanCong> dsPC = phanCongDAO.getLatestPhanCongList();
            List<model.GiamSat> dsGS = phanCongDAO.getLatestGiamSatList();
            sendResponse("LOAD_DATA_RESPONSE|OK|" + dsCB.size() + "|" + dsPT.size() + "|" + dsPC.size() + "|" + dsGS.size());
            oos.reset();
            oos.writeObject(dsCB);
            oos.writeObject(dsPT);
            oos.writeObject(dsPC);
            oos.writeObject(dsGS);
            oos.flush();
            log("Gui du lieu cho client: " + dsCB.size() + " CB, " + dsPT.size() + " PT, " + dsPC.size() + " PC, " + dsGS.size() + " GS");
        } catch (Exception e) {
            sendResponse("LOAD_DATA_RESPONSE|FAIL|" + e.getMessage());
        }
    }

    private void handlePhanCong(String msg) throws IOException {
        String[] parts = msg.split("\\|");
        int soCa = 1;
        int soPhong = 0; // 0 = dung tat ca
        int soCB = 0;    // 0 = dung tat ca
        try {
            if (parts.length >= 2) soCa = Integer.parseInt(parts[1]);
            if (parts.length >= 3) soPhong = Integer.parseInt(parts[2]);
            if (parts.length >= 4) soCB = Integer.parseInt(parts[3]);
        } catch (NumberFormatException ignored) {}

        List<CanBo> dsCB = canBoDAO.getAll();
        List<PhongThi> dsPT = phongThiDAO.getAll();

        if (dsCB.isEmpty() || dsPT.isEmpty()) {
            sendResponse("PHAN_CONG_REQUEST|FAIL|Thiếu dữ liệu (CB: " + dsCB.size() + ", PT: " + dsPT.size() + ")");
            return;
        }

        // Cat danh sach theo so luong nguoi dung chon
        if (soPhong > 0 && soPhong < dsPT.size()) {
            dsPT = new ArrayList<>(dsPT.subList(0, soPhong));
        }
        if (soCB > 0 && soCB < dsCB.size()) {
            dsCB = new ArrayList<>(dsCB.subList(0, soCB));
        }

        try {
            PhanCongService service = new PhanCongService(dsCB, dsPT, soCa);
            danhSachPhanCong = service.phanCongTuDong(dsCB, dsPT, soCa);
            danhSachGiamSat = service.phanCongGiamSatHanhLang(dsCB, dsPT);

            // Lưu kết quả vào DB
            int dotId = phanCongDAO.saveDotPhanCong(dsPT.size(), dsCB.size());
            if (dotId > 0) {
                phanCongDAO.savePhanCongList(dotId, danhSachPhanCong);
                phanCongDAO.saveGiamSatList(dotId, danhSachGiamSat);
                log("Đã lưu đợt phân công #" + dotId + " vào Database.");
            }

            sendResponse("PHAN_CONG_RESPONSE|OK");
            oos.reset();
            oos.writeObject(danhSachPhanCong);
            oos.writeObject(danhSachGiamSat);
            oos.flush();
        } catch (Exception e) {
            sendResponse("PHAN_CONG_REQUEST|FAIL|Lỗi: " + e.getMessage());
        }
    }

    private void sendResponse(String response) throws IOException {
        oos.writeObject(response);
        oos.flush();
    }

    private Object readMessage() throws IOException {
        try {
            return ois.readObject();
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private void close() {
        try {
            if (ois != null) ois.close();
        } catch (IOException ignored) {}
        try {
            if (oos != null) oos.close();
        } catch (IOException ignored) {}
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }

    private void log(String message) {
        server.log(message);
    }
}
