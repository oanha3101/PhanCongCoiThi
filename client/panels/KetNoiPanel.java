package client.panels;

import client.Client;
import client.ClientUI;
import util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class KetNoiPanel extends JPanel {

    private JLabel lblTrangThai;
    private JTextField txtIP, txtPort;
    private JButton btnNgat, btnKetNoi;
    private ClientUI clientUI;

    public KetNoiPanel(ClientUI clientUI) {
        this.clientUI = clientUI;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        initComponents();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(UITheme.pageHeader("Trang thai ket noi", "Quan ly va kiem tra ket noi toi server"), BorderLayout.NORTH);

        // ── Center card ────────────────────────────────────────────────────────
        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.anchor = GridBagConstraints.WEST;

        // Status indicator
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        JPanel statusBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8)) {
            @Override protected void paintComponent(Graphics g2) {
                Graphics2D g3 = (Graphics2D) g2.create();
                g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean connected = clientUI != null && clientUI.getClient() != null && clientUI.getClient().isConnected();
                g3.setColor(connected ? new Color(0xf0fdf4) : new Color(0xfef2f2));
                g3.fill(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 30, 30));
                g3.setColor(connected ? new Color(0xbbf7d0) : new Color(0xfecaca));
                g3.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 30, 30));
                g3.dispose();
                super.paintComponent(g2);
            }
        };
        statusBadge.setOpaque(false);
        // status dot
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g2) {
                Graphics2D g3 = (Graphics2D) g2.create();
                g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean connected = clientUI != null && clientUI.getClient() != null && clientUI.getClient().isConnected();
                g3.setColor(connected ? UITheme.SUCCESS : UITheme.DANGER);
                g3.fillOval(0, 0, 10, 10);
                g3.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 10));
        lblTrangThai = new JLabel("Chua ket noi");
        lblTrangThai.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTrangThai.setForeground(UITheme.DANGER);
        statusBadge.add(dot); statusBadge.add(lblTrangThai);
        card.add(statusBadge, g);

        // Fields
        g.gridwidth = 1; g.anchor = GridBagConstraints.EAST;
        g.gridy++; g.gridx = 0;
        JLabel l1 = new JLabel("Server IP:"); l1.setFont(UITheme.FONT_BOLD); l1.setForeground(UITheme.TEXT_SECONDARY); card.add(l1, g);
        g.gridx = 1; g.anchor = GridBagConstraints.WEST; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        txtIP = UITheme.styledInput(); txtIP.setText("localhost"); txtIP.setPreferredSize(new Dimension(220, 36)); card.add(txtIP, g);

        g.gridy++; g.gridx = 0; g.fill = GridBagConstraints.NONE; g.weightx = 0; g.anchor = GridBagConstraints.EAST;
        JLabel l2 = new JLabel("Port:"); l2.setFont(UITheme.FONT_BOLD); l2.setForeground(UITheme.TEXT_SECONDARY); card.add(l2, g);
        g.gridx = 1; g.anchor = GridBagConstraints.WEST; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        txtPort = UITheme.styledInput(); txtPort.setText("9999"); txtPort.setPreferredSize(new Dimension(220, 36)); card.add(txtPort, g);

        // Buttons
        g.gridy++; g.gridx = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setOpaque(false);
        btnKetNoi = UITheme.primaryButton("Ket noi");
        btnNgat   = UITheme.dangerButton("Ngat ket noi");
        btnNgat.setEnabled(false);
        btnRow.add(btnKetNoi); btnRow.add(btnNgat);
        card.add(btnRow, g);

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        wrap.add(card);
        add(wrap, BorderLayout.CENTER);

        btnKetNoi.addActionListener(e -> onKetNoi());
        btnNgat.addActionListener(e -> onNgat());
        capNhatTrangThai();
    }

    public void capNhatTrangThai() {
        if (clientUI == null || clientUI.getClient() == null || !clientUI.getClient().isConnected()) {
            lblTrangThai.setText("Chua ket noi");
            lblTrangThai.setForeground(UITheme.DANGER);
            if (btnKetNoi != null) btnKetNoi.setEnabled(true);
            if (btnNgat   != null) btnNgat.setEnabled(false);
            if (txtIP   != null) txtIP.setEditable(true);
            if (txtPort != null) txtPort.setEditable(true);
        } else {
            Client c = clientUI.getClient();
            if (txtIP   != null) { txtIP.setText(c.getHost());           txtIP.setEditable(false); }
            if (txtPort != null) { txtPort.setText(String.valueOf(c.getPort())); txtPort.setEditable(false); }
            lblTrangThai.setText("Da ket noi");
            lblTrangThai.setForeground(UITheme.SUCCESS);
            if (btnKetNoi != null) btnKetNoi.setEnabled(false);
            if (btnNgat   != null) btnNgat.setEnabled(true);
        }
        repaint();
    }

    private void onKetNoi() {
        String ip = txtIP.getText().trim();
        String portStr = txtPort.getText().trim();
        if (ip.isEmpty() || portStr.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui long nhap IP va Port"); return; }
        try {
            int port = Integer.parseInt(portStr);
            if (clientUI.getClient() == null) { clientUI.setClient(new Client(ip, port)); }
            else { clientUI.getClient().setHost(ip); clientUI.getClient().setPort(port); }
            if (clientUI.getClient().connect()) capNhatTrangThai();
            else JOptionPane.showMessageDialog(this, "Khong the ket noi den server");
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Port khong hop le"); }
    }

    private void onNgat() {
        if (clientUI.getClient() != null) { clientUI.getClient().disconnect(); capNhatTrangThai(); }
    }

    public JLabel getLblTrangThai()    { return lblTrangThai; }
    public JTextField getTxtIP()       { return txtIP; }
    public JTextField getTxtPort()     { return txtPort; }
    public JButton getBtnNgat()        { return btnNgat; }
    public ClientUI getClientUI()      { return clientUI; }
    public void setClientUI(ClientUI c){ this.clientUI = c; }
}
