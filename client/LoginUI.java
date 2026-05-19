package client;

import util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginUI extends JFrame {

    private JTextField txtServerIP;
    private JTextField txtPort;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;
    private JLabel lblStatus;

    public LoginUI() { this(9999); }

    public LoginUI(int serverPort) {
        setTitle("ExamMaster - Dang nhap");
        setSize(900, 580);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { System.exit(0); }
        });
        initComponents(serverPort);
    }

    private void initComponents(int serverPort) {
        setLayout(new BorderLayout());

        // ── Left: Branding panel ───────────────────────────────────────────────
        JPanel leftPanel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dark gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x0f172a), 0, getHeight(), new Color(0x1e3a5f));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative circles
                g2.setColor(new Color(0x2563eb, false));
                g2.setColor(new Color(37, 99, 235, 25));
                g2.fillOval(-60, -60, 220, 220);
                g2.setColor(new Color(37, 99, 235, 15));
                g2.fillOval(getWidth()-140, getHeight()-140, 240, 240);
                g2.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(380, getHeight()));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(6, 0, 6, 0);

        // Logo circle
        JPanel logoCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillRoundRect(0, 0, 64, 64, 16, 16);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("E", (64 - fm.stringWidth("E")) / 2, (64 + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        logoCircle.setOpaque(false);
        logoCircle.setPreferredSize(new Dimension(64, 64));
        leftPanel.add(logoCircle, gbc);

        JLabel lblApp = new JLabel("ExamMaster");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblApp.setForeground(Color.WHITE);
        leftPanel.add(lblApp, gbc);

        JLabel lblTagline = new JLabel("<html><center>He thong phan cong<br>can bo coi thi</center></html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTagline.setForeground(new Color(0x94a3b8));
        lblTagline.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(4, 30, 30, 30);
        leftPanel.add(lblTagline, gbc);

        // Feature pills
        String[] features = {"Phan cong tu dong", "Quan ly du lieu", "Bao cao Excel"};
        gbc.insets = new Insets(4, 30, 4, 30);
        for (String f : features) {
            JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255,255,255, 15));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.dispose();
                }
            };
            pill.setOpaque(false);
            JLabel dot = new JLabel("✓");
            dot.setForeground(UITheme.SUCCESS);
            dot.setFont(new Font("Segoe UI", Font.BOLD, 12));
            JLabel lbl = new JLabel(f);
            lbl.setForeground(new Color(0xcbd5e1));
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            pill.add(dot); pill.add(lbl);
            pill.setMaximumSize(new Dimension(240, 30));
            leftPanel.add(pill, gbc);
        }

        add(leftPanel, BorderLayout.WEST);

        // ── Right: Login form ─────────────────────────────────────────────────
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(0xf8fafc));

        JPanel formCard = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                for (int i = 4; i >= 0; i--) {
                    g2.setColor(new Color(0, 0, 0, 5 + i * 2));
                    g2.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 16, 16);
                }
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(UITheme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        formCard.setOpaque(false);
        formCard.setPreferredSize(new Dimension(360, 440));

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 0; fc.gridy = GridBagConstraints.RELATIVE;
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.insets = new Insets(6, 32, 6, 32);

        JLabel lblTitle = new JLabel("Chao mung tro lai!");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        fc.insets = new Insets(32, 32, 4, 32);
        formCard.add(lblTitle, fc);

        JLabel lblSub = new JLabel("Vui long dang nhap de tiep tuc");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);
        fc.insets = new Insets(0, 32, 20, 32);
        formCard.add(lblSub, fc);

        fc.insets = new Insets(4, 32, 2, 32);
        formCard.add(fieldLabel("Server IP"), fc);
        fc.insets = new Insets(0, 32, 10, 32);
        txtServerIP = styledTextField("localhost");
        formCard.add(txtServerIP, fc);

        fc.insets = new Insets(4, 32, 2, 32);
        formCard.add(fieldLabel("Port"), fc);
        fc.insets = new Insets(0, 32, 10, 32);
        txtPort = styledTextField(String.valueOf(serverPort));
        formCard.add(txtPort, fc);

        fc.insets = new Insets(4, 32, 2, 32);
        formCard.add(fieldLabel("Ten dang nhap"), fc);
        fc.insets = new Insets(0, 32, 10, 32);
        txtUsername = styledTextField("admin");
        formCard.add(txtUsername, fc);

        fc.insets = new Insets(4, 32, 2, 32);
        formCard.add(fieldLabel("Mat khau"), fc);
        fc.insets = new Insets(0, 32, 10, 32);
        txtPassword = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hasFocus() ? new Color(0xeff6ff) : UITheme.INPUT_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.setColor(hasFocus() ? UITheme.INPUT_FOCUS : UITheme.INPUT_BORDER);
                g2.setStroke(new BasicStroke(hasFocus() ? 1.5f : 1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        txtPassword.setOpaque(false);
        txtPassword.setBackground(UITheme.INPUT_BG);
        txtPassword.setForeground(UITheme.TEXT_PRIMARY);
        txtPassword.setFont(UITheme.FONT_NORMAL);
        txtPassword.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        txtPassword.setText("admin");
        formCard.add(txtPassword, fc);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.DANGER);
        fc.insets = new Insets(0, 32, 4, 32);
        formCard.add(lblStatus, fc);

        btnLogin = UITheme.primaryButton("Dang nhap");
        btnLogin.setPreferredSize(new Dimension(296, 42));
        fc.insets = new Insets(4, 32, 8, 32);
        formCard.add(btnLogin, fc);

        btnExit = UITheme.outlineButton("Thoat");
        btnExit.setPreferredSize(new Dimension(296, 36));
        fc.insets = new Insets(0, 32, 24, 32);
        formCard.add(btnExit, fc);

        rightPanel.add(formCard);
        add(rightPanel, BorderLayout.CENTER);

        // Events
        btnLogin.addActionListener(e -> onLogin());
        btnExit.addActionListener(e -> System.exit(0));
        txtPassword.addActionListener(e -> onLogin());
        txtUsername.addActionListener(e -> onLogin());
        getRootPane().setDefaultButton(btnLogin);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        return lbl;
    }

    private JTextField styledTextField(String defaultText) {
        JTextField f = new JTextField(defaultText) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hasFocus() ? new Color(0xeff6ff) : UITheme.INPUT_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.setColor(hasFocus() ? UITheme.INPUT_FOCUS : UITheme.INPUT_BORDER);
                g2.setStroke(new BasicStroke(hasFocus() ? 1.5f : 1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setOpaque(false);
        f.setBackground(UITheme.INPUT_BG);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setFont(UITheme.FONT_NORMAL);
        f.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return f;
    }

    private void onLogin() {
        String host = txtServerIP.getText().trim();
        String portStr = txtPort.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (host.isEmpty() || portStr.isEmpty() || username.isEmpty()) {
            lblStatus.setText("Vui long nhap day du thong tin!");
            return;
        }
        int port;
        try { port = Integer.parseInt(portStr); }
        catch (NumberFormatException e) { lblStatus.setText("Port khong hop le!"); return; }

        btnLogin.setEnabled(false);
        lblStatus.setText("Dang ket noi...");
        lblStatus.setForeground(UITheme.TEXT_SECONDARY);

        new SwingWorker<Client, Void>() {
            String role;
            @Override protected Client doInBackground() throws Exception {
                Client client = new Client(host, port);
                if (!client.connect()) throw new Exception("Khong the ket noi toi " + host + ":" + port);
                try { role = client.login(username, password); }
                catch (Exception e) { client.disconnect(); throw e; }
                return client;
            }
            @Override protected void done() {
                btnLogin.setEnabled(true);
                try {
                    Client client = get();
                    ClientUI clientUI = new ClientUI(role);
                    clientUI.setClient(client);
                    clientUI.setVisible(true);
                    clientUI.loadDataFromServer();
                    dispose();
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    lblStatus.setText(msg);
                    lblStatus.setForeground(UITheme.DANGER);
                    JOptionPane.showMessageDialog(LoginUI.this, msg, "Loi dang nhap", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Getters
    public JTextField getTxtServerIP() { return txtServerIP; }
    public JTextField getTxtPort() { return txtPort; }
    public JTextField getTxtUsername() { return txtUsername; }
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JButton getBtnLogin() { return btnLogin; }
    public JButton getBtnExit() { return btnExit; }
    public JLabel getLblStatus() { return lblStatus; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }
}
