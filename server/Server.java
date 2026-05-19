package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private int port;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private boolean running;
    private ServerUI serverUI;
    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Dữ liệu dùng chung cho toàn server (Shared state)
    private static java.util.List<model.CanBo> globalCanBo = new java.util.ArrayList<>();
    private static java.util.List<model.PhongThi> globalPhongThi = new java.util.ArrayList<>();

    public Server() {
        this.port = 9999;
    }

    public static java.util.List<model.CanBo> getGlobalCanBo() {
        return globalCanBo;
    }

    public static void setGlobalCanBo(java.util.List<model.CanBo> list) {
        globalCanBo = list;
    }

    public static java.util.List<model.PhongThi> getGlobalPhongThi() {
        return globalPhongThi;
    }

    public static void setGlobalPhongThi(java.util.List<model.PhongThi> list) {
        globalPhongThi = list;
    }

    public Server(int port) {
        this.port = port;
    }

    public Server(int port, ServerUI serverUI) {
        this.port = port;
        this.serverUI = serverUI;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public ExecutorService getThreadPool() {
        return threadPool;
    }

    public boolean isRunning() {
        return running;
    }

    public ServerUI getServerUI() {
        return serverUI;
    }

    public void setServerUI(ServerUI serverUI) {
        this.serverUI = serverUI;
    }

    /**
     * Khởi động server: mở ServerSocket, tạo thread pool, chờ client kết nối.
     */
    public void start() {
        // Khởi tạo Database
        util.DBUtil.initDatabase();

        try {
            serverSocket = new ServerSocket(port);
            // Dung daemon threads de JVM co the thoat khi dong UI
            threadPool = Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r);
                t.setDaemon(true);
                return t;
            });
            running = true;
            log("Server đã khởi động trên cổng " + port);

            // Thread chấp nhận kết nối từ client
            Thread acceptThread = new Thread(() -> {
                while (running) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        clientSocket.setSoTimeout(300000); // Tăng timeout lên 5 phút
                        String clientIP = clientSocket.getInetAddress().getHostAddress()
                                + ":" + clientSocket.getPort();
                        log("Client kết nối: " + clientIP);

                        ClientHandler handler = new ClientHandler(clientSocket, clientIP, this);
                        threadPool.execute(handler);
                    } catch (SocketException e) {
                        if (running) {
                            log("Lỗi chấp nhận kết nối: " + e.getMessage());
                        }
                        // Nếu không running thì ServerSocket đã đóng → thoát vòng lặp
                    } catch (IOException e) {
                        log("Lỗi I/O khi chấp nhận kết nối: " + e.getMessage());
                    }
                }
            });
            acceptThread.setDaemon(true);
            acceptThread.start();

        } catch (IOException e) {
            log("Không thể khởi động server trên cổng " + port + ": " + e.getMessage());
            running = false;
        }
    }

    /**
     * Dừng server: đóng ServerSocket, shutdown thread pool.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            log("Lỗi khi đóng ServerSocket: " + e.getMessage());
        }
        if (threadPool != null) {
            threadPool.shutdownNow();
        }
        log("Server đã dừng.");
    }

    /**
     * Ghi log real-time ra ServerUI (nếu có) và ra console.
     */
    public void log(String message) {
        String timestamp = LocalDateTime.now().format(timeFmt);
        String logLine = "[" + timestamp + "] " + message;
        System.out.println(logLine);
        if (serverUI != null) {
            serverUI.appendLog(logLine);
        }
    }
}
