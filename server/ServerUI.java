package server;

import javax.swing.*;
import java.awt.*;

public class ServerUI extends JFrame {

    private JTextField txtPort;
    private JButton btnStart;
    private JButton btnStop;
    private JTextArea txtLog;
    private JLabel lblStatus;
    private JScrollPane scrollLog;
    private Server server;

    public ServerUI() {
        setTitle("Server - Hệ thống phân công cán bộ coi thi");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // --- Panel trên: cấu hình cổng ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Cổng:"));
        txtPort = new JTextField("9999", 6);
        topPanel.add(txtPort);
        btnStart = new JButton("Khởi động");
        btnStop = new JButton("Dừng");
        btnStop.setEnabled(false);
        topPanel.add(btnStart);
        topPanel.add(btnStop);
        lblStatus = new JLabel("Chưa khởi động");
        lblStatus.setForeground(Color.GRAY);
        topPanel.add(lblStatus);
        add(topPanel, BorderLayout.NORTH);

        // --- Ở giữa: vùng log ---
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        scrollLog = new JScrollPane(txtLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log hệ thống"));
        add(scrollLog, BorderLayout.CENTER);

        // --- Sự kiện ---
        btnStart.addActionListener(e -> onStart());
        btnStop.addActionListener(e -> onStop());
    }

    private void onStart() {
        try {
            int port = Integer.parseInt(txtPort.getText().trim());
            server = new Server(port, this);
            server.start();

            if (server.isRunning()) {
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
                txtPort.setEnabled(false);
                lblStatus.setText("Running");
                lblStatus.setForeground(new Color(0, 128, 0));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cổng không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onStop() {
        if (server != null) {
            server.stop();
        }
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
        txtPort.setEnabled(true);
        lblStatus.setText("Đã dừng");
        lblStatus.setForeground(Color.RED);
    }

    public JTextField getTxtPort() {
        return txtPort;
    }

    public JButton getBtnStart() {
        return btnStart;
    }

    public JButton getBtnStop() {
        return btnStop;
    }

    public JTextArea getTxtLog() {
        return txtLog;
    }

    public JLabel getLblStatus() {
        return lblStatus;
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    /**
     * Thêm dòng log vào vùng log (thread-safe).
     */
    public void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            txtLog.append(message + "\n");
            // Tự động cuộn xuống cuối
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerUI().setVisible(true));
    }
}
