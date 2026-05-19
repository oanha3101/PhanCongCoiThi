package client;

import client.panels.*;
import util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class ClientUI extends JFrame {

    // ── Panels ─────────────────────────────────────────────────────────────────
    private KetNoiPanel ketNoiPanel;
    private CanBoPanel canBoPanel;
    private PhongThiPanel phongThiPanel;
    private PhanCongPanel phanCongPanel;
    private GiamSatPanel giamSatPanel;
    private ThongKePanel thongKePanel;
    private TraCuuPanel traCuuPanel;

    private Client client;
    private String userRole;

    // ── Layout ─────────────────────────────────────────────────────────────────
    private CardLayout cardLayout;
    private JPanel contentStack;
    private NavButton[] navButtons;
    private int activeIndex = 1; // default: Can bo

    private static final String[][] NAV = {
        {"*",  "Ket noi",            "ketnoi"},
        {"CB", "Can bo coi thi",     "canbo"},
        {"PT", "Phong thi",          "phongthi"},
        {"PC", "Phan cong",          "phancong"},
        {"GS", "Giam sat hanh lang", "giamsat"},
        {"TK", "Thong ke",           "thongke"},
        {"TC", "Tra cuu",            "tracuu"},
    };

    public ClientUI() { this("user"); }

    public ClientUI(String userRole) {
        this.userRole = userRole;
        setTitle("ExamMaster - He thong phan cong can bo coi thi");
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { onDangXuat(true); }
        });
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.CONTENT_BG);

        // Build panels first
        ketNoiPanel   = new KetNoiPanel(this);
        canBoPanel    = new CanBoPanel(this);
        phongThiPanel = new PhongThiPanel(this);
        phanCongPanel = new PhanCongPanel(this);
        giamSatPanel  = new GiamSatPanel(this);
        thongKePanel  = new ThongKePanel(this);
        traCuuPanel   = new TraCuuPanel(this);

        // ── Sidebar ────────────────────────────────────────────────────────────
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // ── Content stack ──────────────────────────────────────────────────────
        cardLayout   = new CardLayout();
        contentStack = new JPanel(cardLayout);
        contentStack.setBackground(UITheme.CONTENT_BG);
        contentStack.add(ketNoiPanel,   "ketnoi");
        contentStack.add(canBoPanel,    "canbo");
        contentStack.add(phongThiPanel, "phongthi");
        contentStack.add(phanCongPanel, "phancong");
        contentStack.add(giamSatPanel,  "giamsat");
        contentStack.add(thongKePanel,  "thongke");
        contentStack.add(traCuuPanel,   "tracuu");
        add(contentStack, BorderLayout.CENTER);

        // Show default tab
        cardLayout.show(contentStack, NAV[activeIndex][2]);
        navButtons[activeIndex].setActive(true);

        // Permissions
        if ("user".equals(userRole)) {
            canBoPanel.setEditEnabled(false);
            phongThiPanel.setEditEnabled(false);
            phanCongPanel.getBtnPhanCong().setEnabled(false);
        }
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.SIDEBAR_BG);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(240, getHeight()));
        sidebar.setLayout(new BorderLayout());
        sidebar.setOpaque(false);

        // ── Brand ─────────────────────────────────────────────────────────────
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));

        JLabel logo = new JLabel("E") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillRoundRect(0, 0, 36, 36, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(36, 36));

        JLabel appName = new JLabel("ExamMaster");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appName.setForeground(Color.WHITE);
        brand.add(logo);
        brand.add(appName);

        // ── Nav section label ─────────────────────────────────────────────────
        JLabel sectionLbl = new JLabel("MENU CHINH");
        sectionLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sectionLbl.setForeground(UITheme.SIDEBAR_SECTION);
        sectionLbl.setBorder(BorderFactory.createEmptyBorder(0, 20, 8, 0));

        // ── Nav items ─────────────────────────────────────────────────────────
        JPanel navArea = new JPanel();
        navArea.setOpaque(false);
        navArea.setLayout(new BoxLayout(navArea, BoxLayout.Y_AXIS));
        navArea.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        navArea.add(sectionLbl);

        navButtons = new NavButton[NAV.length];
        for (int i = 0; i < NAV.length; i++) {
            final int idx = i;
            navButtons[i] = new NavButton(NAV[i][0], NAV[i][1]);
            navButtons[i].addActionListener(e -> switchTab(idx));
            navArea.add(navButtons[i]);
            navArea.add(Box.createVerticalStrut(4));
        }

        JPanel topNav = new JPanel(new BorderLayout());
        topNav.setOpaque(false);
        topNav.add(brand, BorderLayout.NORTH);
        topNav.add(navArea, BorderLayout.CENTER);
        sidebar.add(topNav, BorderLayout.NORTH);

        // ── User info + Logout ────────────────────────────────────────────────
        JPanel userPanel = new JPanel(new BorderLayout(12, 0));
        userPanel.setOpaque(false);
        userPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 20, 16));

        // Avatar circle
        String initial = userRole != null && !userRole.isEmpty() ? userRole.substring(0,1).toUpperCase() : "U";
        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x334155));
                g2.fillOval(0, 0, 38, 38);
                g2.setColor(UITheme.SIDEBAR_TEXT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int x = (38 - fm.stringWidth(initial)) / 2;
                int y = (38 + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(initial, x, y);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(38, 38));

        JPanel userInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        userInfo.setOpaque(false);
        JLabel lblRole = new JLabel("Quyen: " + userRole.toUpperCase());
        lblRole.setForeground(Color.WHITE);
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel lblEmail = new JLabel(userRole + "@system.com");
        lblEmail.setForeground(UITheme.SIDEBAR_TEXT);
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        userInfo.add(lblRole);
        userInfo.add(lblEmail);

        userPanel.add(avatar, BorderLayout.WEST);
        userPanel.add(userInfo, BorderLayout.CENTER);

        JButton btnLogout = new JButton("\u2192 Dang xuat") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        btnLogout.setForeground(UITheme.DANGER);
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnLogout.setContentAreaFilled(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(4, 16, 0, 0));
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.addActionListener(e -> onDangXuat(false));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x1e293b)));
        bottomPanel.add(userPanel, BorderLayout.CENTER);
        bottomPanel.add(btnLogout, BorderLayout.SOUTH);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void switchTab(int idx) {
        // Deactivate current
        navButtons[activeIndex].setActive(false);
        activeIndex = idx;
        navButtons[activeIndex].setActive(true);
        cardLayout.show(contentStack, NAV[idx][2]);
    }

    private void onDangXuat(boolean thoatHoanToan) {
        int confirm = JOptionPane.showConfirmDialog(this,
            thoatHoanToan ? "Ban co muon thoat khong?" : "Ban co muon dang xuat khong?",
            thoatHoanToan ? "Thoat" : "Dang xuat",
            JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (client != null && client.isConnected()) {
            try { client.disconnect(); } catch (Exception ignored) {}
        }
        dispose();
        if (thoatHoanToan) System.exit(0);
        else SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }

    // ── NavButton inner class ──────────────────────────────────────────────────
    private static class NavButton extends JButton {
        private boolean active = false;
        private final String icon;
        private final String label;

        NavButton(String icon, String label) {
            this.icon = icon;
            this.label = label;
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(216, 42));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(UITheme.FONT_NAV);
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Background
            Color bg = active ? UITheme.SIDEBAR_ACTIVE
                     : getModel().isRollover() ? UITheme.SIDEBAR_HOVER
                     : new Color(0, 0, 0, 0);
            if (bg.getAlpha() > 0) {
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            int badgeW = 26, badgeH = 20, badgeX = 12, badgeY = (getHeight() - badgeH) / 2;

            // Badge background
            Color badgeBg = active ? new Color(255, 255, 255, 40) : new Color(255, 255, 255, 15);
            g2.setColor(badgeBg);
            g2.fillRoundRect(badgeX, badgeY, badgeW, badgeH, 6, 6);

            // Badge text (2-letter code)
            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2.setColor(active ? Color.WHITE : new Color(0x94a3b8));
            FontMetrics fm = g2.getFontMetrics();
            int tx = badgeX + (badgeW - fm.stringWidth(icon)) / 2;
            int ty = badgeY + (badgeH + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(icon, tx, ty);

            // Label
            g2.setFont(active ? UITheme.FONT_NAV_BOLD : UITheme.FONT_NAV);
            g2.setColor(active ? Color.WHITE : UITheme.SIDEBAR_TEXT);
            FontMetrics fm2 = g2.getFontMetrics();
            int labelY = (getHeight() + fm2.getAscent() - fm2.getDescent()) / 2;
            g2.drawString(label, badgeX + badgeW + 10, labelY);

            g2.dispose();
        }
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public KetNoiPanel getKetNoiPanel()      { return ketNoiPanel; }
    public CanBoPanel getCanBoPanel()        { return canBoPanel; }
    public PhongThiPanel getPhongThiPanel()  { return phongThiPanel; }
    public PhanCongPanel getPhanCongPanel()  { return phanCongPanel; }
    public GiamSatPanel getGiamSatPanel()    { return giamSatPanel; }
    public ThongKePanel getThongKePanel()    { return thongKePanel; }
    public TraCuuPanel getTraCuuPanel()      { return traCuuPanel; }
    public JTabbedPane getTabbedPane()       { return null; } // compat stub
    public String getUserRole()              { return userRole; }
    public void setUserRole(String r)        { this.userRole = r; }
    public Client getClient()               { return client; }
    public void setClient(Client c)         { this.client = c; if (ketNoiPanel != null) ketNoiPanel.capNhatTrangThai(); }

    /** Navigate to a specific tab by panel name */
    public void navigateTo(String panelName) {
        for (int i = 0; i < NAV.length; i++) {
            if (NAV[i][2].equals(panelName)) { switchTab(i); break; }
        }
    }

    @SuppressWarnings("unchecked")
    public void loadDataFromServer() {
        if (client == null || !client.isConnected()) return;
        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                return client.loadDataFromServer();
            }
            @Override protected void done() {
                try {
                    Object[] result = get();
                    java.util.List<model.CanBo>    cb = (java.util.List<model.CanBo>)    result[0];
                    java.util.List<model.PhongThi> pt = (java.util.List<model.PhongThi>) result[1];
                    java.util.List<model.PhanCong> pc = (java.util.List<model.PhanCong>) result[2];
                    java.util.List<model.GiamSat>  gs = (java.util.List<model.GiamSat>)  result[3];
                    if (canBoPanel    != null) canBoPanel.setDanhSachCanBo(cb);
                    if (phongThiPanel != null) phongThiPanel.setDanhSachPhongThi(pt);
                    if (phanCongPanel != null && !pc.isEmpty()) phanCongPanel.capNhatDuLieu(pc);
                    if (giamSatPanel  != null && !gs.isEmpty()) giamSatPanel.capNhatDuLieu(gs);
                    if (thongKePanel  != null) thongKePanel.capNhat();
                } catch (Exception ex) {
                    System.err.println("Loi tai du lieu: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
