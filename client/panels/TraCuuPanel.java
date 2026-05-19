package client.panels;

import model.PhanCong;
import client.ClientUI;
import util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class TraCuuPanel extends JPanel {

    private JTextField txtTimKiemCanBo, txtTimKiemPhong;
    private JButton btnTimKiemCanBo, btnTimKiemPhong;
    private JTable tableKetQua;
    private DefaultTableModel tableModel;
    private ClientUI clientUI;

    private static final String[] COLS = {"STT", "Ca thi", "Phong thi", "Vai tro", "Ma CB", "Ho ten"};

    public TraCuuPanel(ClientUI clientUI) {
        this.clientUI = clientUI;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        initComponents();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(UITheme.pageHeader("Tra cuu thong tin", "Tim kiem phan cong theo can bo hoac phong thi"), BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 0));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ── Search controls ───────────────────────────────────────────────────
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setOpaque(false);
        row1.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JLabel l1 = new JLabel("Tim theo can bo (ten hoac ma):");
        l1.setFont(UITheme.FONT_BOLD); l1.setForeground(UITheme.TEXT_SECONDARY);
        txtTimKiemCanBo = UITheme.searchField("Ma hoac ten can bo...");
        txtTimKiemCanBo.setPreferredSize(new Dimension(260, 38));
        btnTimKiemCanBo = UITheme.primaryButton("Tim kiem");
        row1.add(l1); row1.add(txtTimKiemCanBo); row1.add(btnTimKiemCanBo);
        searchPanel.add(row1);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row2.setOpaque(false);
        JLabel l2 = new JLabel("Tim theo phong thi:");
        l2.setFont(UITheme.FONT_BOLD); l2.setForeground(UITheme.TEXT_SECONDARY);
        txtTimKiemPhong = UITheme.searchField("Ma phong thi...");
        txtTimKiemPhong.setPreferredSize(new Dimension(260, 38));
        btnTimKiemPhong = UITheme.outlineButton("Tim kiem");
        row2.add(l2); row2.add(txtTimKiemPhong); row2.add(btnTimKiemPhong);
        searchPanel.add(row2);

        card.add(searchPanel, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tableKetQua = new JTable(tableModel);
        UITheme.styleTable(tableKetQua);
        tableKetQua.getColumnModel().getColumn(5).setCellRenderer(new SimpleAvatarRenderer());
        tableKetQua.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableKetQua.getColumnModel().getColumn(1).setPreferredWidth(70);
        tableKetQua.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableKetQua.getColumnModel().getColumn(3).setPreferredWidth(90);
        tableKetQua.getColumnModel().getColumn(4).setPreferredWidth(80);
        tableKetQua.getColumnModel().getColumn(5).setPreferredWidth(200);
        card.add(UITheme.scrollPane(tableKetQua), BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        wrap.add(card);
        add(wrap, BorderLayout.CENTER);

        btnTimKiemCanBo.addActionListener(e -> timTheoCanBo());
        btnTimKiemPhong.addActionListener(e -> timTheoPhong());
        txtTimKiemCanBo.addActionListener(e -> timTheoCanBo());
        txtTimKiemPhong.addActionListener(e -> timTheoPhong());
    }

    private static class SimpleAvatarRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            String name = val != null ? val.toString() : "";
            cell.setBackground(sel ? UITheme.TABLE_SELECT : (row % 2 == 0 ? UITheme.TABLE_ROW_ODD : UITheme.TABLE_ROW_EVEN));
            cell.setOpaque(true);
            Color ac = UITheme.getAvatarColor(name);
            JLabel av = new JLabel(name.isEmpty() ? "?" : name.substring(0,1).toUpperCase(), SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(ac.getRed(), ac.getGreen(), ac.getBlue(), 28));
                    g2.fillOval(0, 0, 28, 28); g2.dispose(); super.paintComponent(g);
                }
            };
            av.setForeground(ac); av.setFont(new Font("Segoe UI", Font.BOLD, 10)); av.setPreferredSize(new Dimension(28, 28));
            JLabel nl = new JLabel(name); nl.setFont(UITheme.FONT_NORMAL); nl.setForeground(UITheme.TEXT_PRIMARY);
            cell.add(av); cell.add(nl);
            return cell;
        }
    }

    private void timTheoCanBo() {
        if (clientUI == null) return;
        String kw = txtTimKiemCanBo.getText().trim().toLowerCase();
        if (kw.isEmpty()) return;
        List<PhanCong> ketQua = clientUI.getPhanCongPanel().getDanhSachPhanCong().stream()
            .filter(pc -> pc.getCanBo().getMaCB().toLowerCase().contains(kw) || pc.getCanBo().getHoTen().toLowerCase().contains(kw))
            .sorted(Comparator.comparingInt(PhanCong::getCaThi)).collect(Collectors.toList());
        fillTable(ketQua);
    }

    private void timTheoPhong() {
        if (clientUI == null) return;
        String kw = txtTimKiemPhong.getText().trim().toUpperCase();
        if (kw.isEmpty()) return;
        List<PhanCong> ketQua = clientUI.getPhanCongPanel().getDanhSachPhanCong().stream()
            .filter(pc -> pc.getPhongThi().getMaPhong().toUpperCase().contains(kw))
            .sorted(Comparator.comparingInt(PhanCong::getCaThi)).collect(Collectors.toList());
        fillTable(ketQua);
    }

    private void fillTable(List<PhanCong> list) {
        tableModel.setRowCount(0); int stt = 1;
        for (PhanCong pc : list)
            tableModel.addRow(new Object[]{stt++, pc.getCaThi(), pc.getPhongThi().getMaPhong(),
                pc.getViTri() == 1 ? "Giam thi 1" : "Giam thi 2", pc.getCanBo().getMaCB(), pc.getCanBo().getHoTen()});
        if (list.isEmpty()) JOptionPane.showMessageDialog(this, "Khong tim thay ket qua!");
    }

    public JTextField getTxtTimKiemCanBo()   { return txtTimKiemCanBo; }
    public JTextField getTxtTimKiemPhong()   { return txtTimKiemPhong; }
    public JButton getBtnTimKiemCanBo()      { return btnTimKiemCanBo; }
    public JButton getBtnTimKiemPhong()      { return btnTimKiemPhong; }
    public JTable getTableKetQua()           { return tableKetQua; }
    public DefaultTableModel getTableModel() { return tableModel; }
    public ClientUI getClientUI()            { return clientUI; }
}
