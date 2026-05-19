package util;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;

public class NetworkUtil {

    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public NetworkUtil() {
    }

    public NetworkUtil(Socket socket) throws IOException {
        this.socket = socket;
        this.oos = new ObjectOutputStream(socket.getOutputStream());
        this.oos.flush();
        this.ois = new ObjectInputStream(socket.getInputStream());
    }

    public Socket getSocket() {
        return socket;
    }

    public void setSocket(Socket socket) {
        this.socket = socket;
    }

    public ObjectInputStream getOis() {
        return ois;
    }

    public ObjectOutputStream getOos() {
        return oos;
    }

    /**
     * Gửi chuỗi lệnh qua ObjectOutputStream.
     */
    public void sendMessage(String message) throws IOException {
        oos.writeObject(message);
        oos.flush();
    }

    /**
     * Nhận chuỗi phản hồi từ ObjectInputStream.
     * Trả về null nếu stream kết thúc (client/server ngắt).
     */
    public String receiveMessage() throws IOException {
        try {
            Object obj = ois.readObject();
            return obj != null ? obj.toString() : null;
        } catch (ClassNotFoundException e) {
            throw new IOException("Lỗi đọc message: " + e.getMessage(), e);
        }
    }

    /**
     * Gửi file qua socket:
     * 1. Gửi lệnh "SEND_FILE|type|filename"
     * 2. Gửi byte[] nội dung file
     */
    public void sendFile(File file, String importType) throws IOException {
        sendMessage("SEND_FILE|" + importType + "|" + file.getName());
        oos.writeObject(Files.readAllBytes(file.toPath()));
        oos.flush();
    }

    /**
     * Tương thích ngược cho client cũ chưa gửi loại import.
     */
    public void sendFile(File file) throws IOException {
        sendMessage("SEND_FILE|" + file.getName());
        oos.writeObject(Files.readAllBytes(file.toPath()));
        oos.flush();
    }

    /**
     * Nhận file từ socket:
     * 1. Đọc byte[] từ stream
     * 2. Lưu vào file tạm
     * Trả về file tạm đã nhận.
     */
    public File receiveFile() throws IOException {
        try {
            Object data = ois.readObject();
            if (!(data instanceof byte[])) {
                throw new IOException("Dữ liệu nhận được không phải byte[]");
            }
            File tempFile = File.createTempFile("recv_", ".tmp");
            Files.write(tempFile.toPath(), (byte[]) data);
            return tempFile;
        } catch (ClassNotFoundException e) {
            throw new IOException("Lỗi nhận file: " + e.getMessage(), e);
        }
    }

    /**
     * Đóng an toàn tất cả stream và socket.
     */
    public void close() {
        try {
            if (ois != null) ois.close();
        } catch (IOException ignored) {
        }
        try {
            if (oos != null) oos.close();
        } catch (IOException ignored) {
        }
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {
        }
    }
}
