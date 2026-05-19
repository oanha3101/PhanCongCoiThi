package client;

import model.CanBo;
import model.PhongThi;
import util.NetworkUtil;

import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.util.List;

public class Client {
    public static final String IMPORT_TYPE_CANBO = "CANBO";
    public static final String IMPORT_TYPE_PHONG = "PHONG";

    private String host;
    private int port;
    private Socket socket;
    private NetworkUtil networkUtil;
    private boolean connected;

    public Client() {
        this.host = "localhost";
        this.port = 9999;
    }

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public Socket getSocket() {
        return socket;
    }

    public NetworkUtil getNetworkUtil() {
        return networkUtil;
    }

    public boolean isConnected() {
        return connected;
    }

    /**
     * Kết nối tới server. Trả về true nếu thành công.
     */
    public boolean connect() {
        try {
            socket = new Socket(host, port);
            socket.setSoTimeout(300000); // Tăng timeout lên 5 phút
            networkUtil = new NetworkUtil(socket);
            connected = true;
            return true;
        } catch (IOException e) {
            connected = false;
            return false;
        }
    }

    /**
     * Ngắt kết nối: gửi DISCONNECT tới server rồi đóng.
     */
    public void disconnect() {
        if (connected && networkUtil != null) {
            try {
                networkUtil.sendMessage("DISCONNECT");
            } catch (IOException ignored) {
                // Server có thể đã đóng trước
            }
        }
        if (networkUtil != null) {
            networkUtil.close();
        }
        connected = false;
    }

    /**
     * Dang nhap. Tra ve role neu thanh cong.
     * Nem IOException voi thong bao cu the neu that bai.
     */
    public String login(String username, String password) throws IOException {
        networkUtil.sendMessage("LOGIN_REQUEST|" + username + "|" + password);
        String response = networkUtil.receiveMessage();
        if (response == null) {
            throw new IOException("Khong nhan duoc phan hoi tu server");
        }
        String[] parts = response.split("\\|", 3);
        if ("LOGIN_RESPONSE".equals(parts[0])) {
            if ("OK".equals(parts[1])) {
                return parts.length > 2 ? parts[2] : "user"; // role
            } else if ("ERROR".equals(parts[1])) {
                // Loi DB phia server — hien thi chinh xac
                throw new IOException(parts.length > 2 ? parts[2] : "Loi server");
            } else {
                // FAIL = sai username/password
                throw new IOException(parts.length > 2 ? parts[2] : "Sai ten dang nhap hoac mat khau");
            }
        }
        throw new IOException("Phan hoi server khong hop le: " + response);
    }

    /**
     * Gửi file Excel cho server.
     */
    public void sendExcelFile(File file, String importType) throws IOException {
        networkUtil.sendFile(file, importType);
    }

    /**
     * Tương thích ngược cho code cũ.
     */
    public void sendExcelFile(File file) throws IOException {
        networkUtil.sendFile(file);
    }

    /**
     * Gửi yêu cầu phân công.
     */
    public void sendPhanCongRequest(int soCa, int soPhong, int soCB) throws IOException {
        networkUtil.sendMessage("PHAN_CONG_REQUEST|" + soCa + "|" + soPhong + "|" + soCB);
    }

    /**
     * Xóa toàn bộ cán bộ trong DB.
     */
    public String deleteAllCanBo() throws IOException {
        networkUtil.sendMessage("DELETE_CANBO");
        return networkUtil.receiveMessage();
    }

    /**
     * Xóa toàn bộ phòng thi trong DB.
     */
    public String deleteAllPhongThi() throws IOException {
        networkUtil.sendMessage("DELETE_PHONGTHI");
        return networkUtil.receiveMessage();
    }

    /**
     * Tải toàn bộ dữ liệu (CanBo + PhongThi) từ server DB.
     * Trả về mảng [List<CanBo>, List<PhongThi>] hoặc null nếu lỗi.
     */
    @SuppressWarnings("unchecked")
    public Object[] loadDataFromServer() throws IOException {
        networkUtil.sendMessage("LOAD_DATA_REQUEST");
        String response = networkUtil.receiveMessage();
        if (response == null || !response.startsWith("LOAD_DATA_RESPONSE|OK")) {
            throw new IOException("Server tra loi: " + response);
        }
        try {
            List<CanBo> canBoList = (List<CanBo>) networkUtil.getOis().readObject();
            List<PhongThi> phongThiList = (List<PhongThi>) networkUtil.getOis().readObject();
            List<model.PhanCong> phanCongList = (List<model.PhanCong>) networkUtil.getOis().readObject();
            List<model.GiamSat> giamSatList = (List<model.GiamSat>) networkUtil.getOis().readObject();
            return new Object[]{canBoList, phongThiList, phanCongList, giamSatList};
        } catch (ClassNotFoundException e) {
            throw new IOException("Loi doc du lieu: " + e.getMessage());
        }
    }

    /**
     * Nhận message từ server.
     */
    public String receiveMessage() throws IOException {
        return networkUtil.receiveMessage();
    }

    /**
     * Nhận file từ server.
     */
    public File receiveFile() throws IOException {
        return networkUtil.receiveFile();
    }
}
