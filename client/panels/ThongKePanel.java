package client.panels;

import model.CanBo;
import model.GiamSat;
import model.PhanCong;
import model.PhongThi;
import client.ClientUI;
import util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ThongKePanel extends JPanel {

    private JLabel lblTongPhongThi, lblTongGiamSat, lblTongGiamSatHL, lblTongCaThi;
    private JTable tableThongKe, tableChuaPC;
    private DefaultTableModel modelThongKe, modelChuaPC;
    private JButton btnRefresh;
    private ClientUI clientUI;

    public ThongKePanel(ClientUI clientUI) {
        this.clientUI = clientUI;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        initComponents();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Page header
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(UITheme.pageHeader("Thong ke tong quan", "Bao cao so lieu phan cong can bo coi thi"), BorderLayout.CENTER);
        btnRefresh = UITheme.outlineButton("Cap nhat");
        headerRow.add(btnRefresh, BorderLayout.EAST);
        add(headerRow, BorderLayout.NORTH);

        // ── Stat cards row ────────────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        String[][] statDefs = {
            {"Tong phong thi", "0", "#2563eb"},
            {"Tong giam thi",  "0", "#7c3aed"},
            {"Giam sat HL",    "0", "#059669"},
            {"Tong ca thi",    "0", "#d97706"},
        };
        lblTongPhongThi = new JLabel("0"); lblTongGiamSat = new JLabel("0");
        lblTongGiamSatHL = new JLabel("0"); lblTongCaThi = new JLabel("0");
        JLabel[] statLabels = {lblTongPhongThi, lblTongGiamSat, lblTongGiamSatHL, lblTongCaThi};

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Color accent = Color.decode(statDefs[i][2]);
            JPanel statCard = new JPanel(new GridBagLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth()-1,getHeight()-1,12,12));
                    g2.setColor(UITheme.BORDER);
                    g2.draw(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth()-1,getHeight()-1,12,12));
                    // left color bar
                    g2.setColor(accent);
                    g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,4,getHeight(),4,4));
                    g2.dispose();
                }
            };
            statCard.setOpaque(false);
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0; gc.gridy = 0; gc.anchor = GridBagConstraints.WEST;
            gc.insets = new Insets(16, 20, 4, 20);
            JLabel title = new JLabel(statDefs[i][0]);
            title.setFont(UITheme.FONT_SMALL);
            title.setForeground(UITheme.TEXT_SECONDARY);
            statCard.add(title, gc);
            gc.gridy = 1; gc.insets = new Insets(0, 20, 16, 20);
            statLabels[i].setFont(new Font("Segoe UI", Font.BOLD, 28));
            statLabels[i].setForeground(accent);
            statCard.add(statLabels[i], gc);
            statsRow.add(statCard);
        }

        // ── Split: thong ke + chua phan cong ─────────────────────────────────
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setDividerLocation(280);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setOpaque(false);

        modelThongKe = new DefaultTableModel(new String[]{"STT","Ma CB","Ho va ten","So ca da phan"}, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tableThongKe = new JTable(modelThongKe); UITheme.styleTable(tableThongKe);
        tableThongKe.getColumnModel().getColumn(2).setCellRenderer(new SimpleAvatarRenderer());
        JPanel topCard = UITheme.card(); topCard.setLayout(new BorderLayout());
        topCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));
        JLabel lblT1 = new JLabel("Thong ke so ca moi can bo"); lblT1.setFont(UITheme.FONT_BOLD); lblT1.setForeground(UITheme.TEXT_PRIMARY);
        lblT1.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
        topCard.add(lblT1, BorderLayout.NORTH);
        topCard.add(UITheme.scrollPane(tableThongKe), BorderLayout.CENTER);
        split.setTopComponent(topCard);

        modelChuaPC = new DefaultTableModel(new String[]{"STT","Ma CB","Ho va ten","Don vi"}, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tableChuaPC = new JTable(modelChuaPC); UITheme.styleTable(tableChuaPC);
        tableChuaPC.getColumnModel().getColumn(2).setCellRenderer(new SimpleAvatarRenderer());
        JPanel botCard = UITheme.card(); botCard.setLayout(new BorderLayout());
        botCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));
        JLabel lblT2 = new JLabel("Can bo chua duoc phan cong ca nao"); lblT2.setFont(UITheme.FONT_BOLD); lblT2.setForeground(UITheme.TEXT_PRIMARY);
        lblT2.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
        botCard.add(lblT2, BorderLayout.NORTH);
        botCard.add(UITheme.scrollPane(tableChuaPC), BorderLayout.CENTER);
        split.setBottomComponent(botCard);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(statsRow, BorderLayout.NORTH);
        centerWrap.add(split, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> capNhat());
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

    public void capNhat() {
        if (clientUI == null) return;
        List<CanBo> dsCB   = clientUI.getCanBoPanel().getDanhSachCanBo();
        List<PhongThi> dsPT = clientUI.getPhongThiPanel().getDanhSachPhongThi();
        List<PhanCong> dsPC = clientUI.getPhanCongPanel().getDanhSachPhanCong();
        List<GiamSat> dsGS  = clientUI.getGiamSatPanel().getDanhSachGiamSat();

        lblTongPhongThi.setText(String.valueOf(dsPT.size()));
        lblTongGiamSat.setText(String.valueOf(dsCB.size()));
        lblTongGiamSatHL.setText(String.valueOf(dsGS.size()));
        int maxCa = dsPC.stream().mapToInt(PhanCong::getCaThi).max().orElse(0);
        lblTongCaThi.setText(String.valueOf(maxCa));

        Map<String, Integer> soCaMap = new HashMap<>();
        Map<String, CanBo> cbMap = new HashMap<>();
        for (CanBo cb : dsCB) { cbMap.put(cb.getMaCB(), cb); soCaMap.put(cb.getMaCB(), 0); }
        Set<String> daPC = new HashSet<>();
        for (PhanCong pc : dsPC) { soCaMap.merge(pc.getCanBo().getMaCB(), 1, Integer::sum); daPC.add(pc.getCanBo().getMaCB()); }

        modelThongKe.setRowCount(0); int stt = 1;
        for (Map.Entry<String, Integer> e : soCaMap.entrySet()) {
            CanBo cb = cbMap.get(e.getKey());
            if (cb != null) modelThongKe.addRow(new Object[]{stt++, cb.getMaCB(), cb.getHoTen(), e.getValue()});
        }

        modelChuaPC.setRowCount(0); stt = 1;
        for (CanBo cb : dsCB)
            if (!daPC.contains(cb.getMaCB()))
                modelChuaPC.addRow(new Object[]{stt++, cb.getMaCB(), cb.getHoTen(), cb.getDonVi()});
    }

    public JLabel getLblTongPhongThi()       { return lblTongPhongThi; }
    public JLabel getLblTongGiamSat()        { return lblTongGiamSat; }
    public JLabel getLblTongGiamSatHanhLang(){ return lblTongGiamSatHL; }
    public JLabel getLblTongCaThi()          { return lblTongCaThi; }
    public JTable getTableThongKe()          { return tableThongKe; }
    public DefaultTableModel getTableModelThongKe()     { return modelThongKe; }
    public JTable getTableChuaPhanCong()                { return tableChuaPC; }
    public DefaultTableModel getTableModelChuaPhanCong(){ return modelChuaPC; }
    public ClientUI getClientUI()                       { return clientUI; }
}
