import javax.swing.*;
import java.net.ServerSocket;

/**
 * Launcher: tu dong khoi dong Server trong background thread,
 * sau do mo man hinh dang nhap.
 */
public class App {

    private static server.Server serverInstance;
    static int serverPort = 9999;

    public static void main(String[] args) {
        // ── Font & rendering hints ─────────────────────────────────────────────
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // ── Look & Feel: Nimbus neu co, fallback system ────────────────────────
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    UIManager.put("control",       new java.awt.Color(0xf1f5f9));
                    UIManager.put("nimbusBase",    new java.awt.Color(0x2563eb));
                    UIManager.put("nimbusBlueGrey",new java.awt.Color(0x64748b));
                    break;
                }
            }
        } catch (Exception e1) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        // ── Tim port kha dung (9999 -> 10008) ─────────────────────────────────
        serverPort = findFreePort(9999);
        final int port = serverPort;

        // ── Khoi dong server ngam ──────────────────────────────────────────────
        Thread serverThread = new Thread(() -> {
            try {
                serverInstance = new server.Server(port, null);
                serverInstance.start();
                System.out.println("[App] Server khoi dong tren cong " + port);
            } catch (Exception e) {
                System.err.println("[App] Loi server: " + e.getMessage());
            }
        }, "ServerThread");
        serverThread.setDaemon(true);
        serverThread.start();

        // Doi 1.5s cho server san sang
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        // Mo man hinh dang nhap
        SwingUtilities.invokeLater(() -> new client.LoginUI(serverPort).setVisible(true));
    }

    /** Tim port trong khoang bat dau tu startPort. */
    private static int findFreePort(int startPort) {
        for (int p = startPort; p < startPort + 10; p++) {
            try (ServerSocket ss = new ServerSocket(p)) {
                return p;
            } catch (Exception ignored) {}
        }
        return startPort;
    }
}
