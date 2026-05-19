package client.panels;

import model.PhanCong;
import client.Client;
import client.ClientUI;
import util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PhanCongPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSoCa, txtSoPhong, txtSoCB, txtTimKiem;
    private JButton btnPhanCong, btnSua, btnExport;
    private JComboBox<String> cboCaFilter, cboPhongFilter;

    private ClientUI clientUI;
    private List<PhanCong> danhSachPhanCong = new ArrayList<>();
    private List<PhanCong> danhSachGoc      = new ArrayList<>();

    private static final String[] COLS = {"STT", "Ma GV", "Ho va ten", "Giam thi 1", "Giam thi 2", "Phong thi", "Ca thi"};

    public PhanCongPanel() { initComponents(); }
    public PhanCongPanel(ClientUI clientUI) { this.clientUI = clientUI; initComponents(); }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.pageHeader("Phan cong tu dong", "Phan cong giam thi vao phong thi theo ca"), BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 0));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ── Control row ───────────────────────────────────────────────────────
        JPanel ctrlRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrlRow.setOpaque(false);

        JLabel lblSoCa = new JLabel("So ca thi:");
        lblSoCa.setFont(UITheme.FONT_BOLD);
        lblSoCa.setForeground(UITheme.TEXT_SECONDARY);
        txtSoCa = UITheme.styledInput();
        txtSoCa.setPreferredSize(new Dimension(60, 38));
        txtSoCa.setText("1");

        JLabel lblSoPhong = new JLabel("So phong thi:");
        lblSoPhong.setFont(UITheme.FONT_BOLD);
        lblSoPhong.setForeground(UITheme.TEXT_SECONDARY);
        txtSoPhong = UITheme.styledInput();
        txtSoPhong.setPreferredSize(new Dimension(60, 38));
        txtSoPhong.setToolTipText("De trong = dung tat ca phong");

        JLabel lblSoCB = new JLabel("So can bo:");
        lblSoCB.setFont(UITheme.FONT_BOLD);
        lblSoCB.setForeground(UITheme.TEXT_SECONDARY);
        txtSoCB = UITheme.styledInput();
        txtSoCB.setPreferredSize(new Dimension(60, 38));
        txtSoCB.setToolTipText("De trong = dung tat ca can bo");

        btnPhanCong = UITheme.primaryButton("Phan cong tu dong");
        btnExport   = UITheme.outlineButton("\u2193 Xuat Excel");
        btnSua      = UITheme.outlineButton("Sua");
        btnExport.setEnabled(false);
        btnSua.setEnabled(false);

        ctrlRow.add(lblSoCa);
        ctrlRow.add(txtSoCa);
        ctrlRow.add(Box.createHorizontalStrut(6));
        ctrlRow.add(lblSoPhong);
        ctrlRow.add(txtSoPhong);
        ctrlRow.add(Box.createHorizontalStrut(6));
        ctrlRow.add(lblSoCB);
        ctrlRow.add(txtSoCB);
        ctrlRow.add(Box.createHorizontalStrut(6));
        ctrlRow.add(btnPhanCong);
        ctrlRow.add(Box.createHorizontalStrut(10));
        ctrlRow.add(btnExport);
        ctrlRow.add(btnSua);

        // ── Filter row ────────────────────────────────────────────────────────
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        filterRow.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JLabel lblCa   = new JLabel("Loc ca:");   lblCa.setFont(UITheme.FONT_BOLD);   lblCa.setForeground(UITheme.TEXT_SECONDARY);
        JLabel lblPhong = new JLabel("Phong:"); lblPhong.setFont(UITheme.FONT_BOLD); lblPhong.setForeground(UITheme.TEXT_SECONDARY);
        JLabel lblTim  = new JLabel("Tim GV:"); lblTim.setFont(UITheme.FONT_BOLD);   lblTim.setForeground(UITheme.TEXT_SECONDARY);

        cboCaFilter    = new JComboBox<>(); cboCaFilter.setFont(UITheme.FONT_NORMAL);   cboCaFilter.setPreferredSize(new Dimension(100, 36));
        cboPhongFilter = new JComboBox<>(); cboPhongFilter.setFont(UITheme.FONT_NORMAL); cboPhongFilter.setPreferredSize(new Dimension(100, 36));
        txtTimKiem     = UITheme.searchField("Ma, ten giao vien..."); txtTimKiem.setPreferredSize(new Dimension(200, 36));

        filterRow.add(lblCa); filterRow.add(cboCaFilter);
        filterRow.add(lblPhong); filterRow.add(cboPhongFilter);
        filterRow.add(lblTim); filterRow.add(txtTimKiem);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setOpaque(false);
        topSection.add(ctrlRow, BorderLayout.NORTH);
        topSection.add(filterRow, BorderLayout.CENTER);
        card.add(topSection, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        // Avatar renderer for Ho va ten column
        table.getColumnModel().getColumn(2).setCellRenderer(new AvatarCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        wrap.add(card);
        add(wrap, BorderLayout.CENTER);

        btnPhanCong.addActionListener(e -> onPhanCong());
        btnExport.addActionListener(e -> onExport());
        cboCaFilter.addActionListener(e -> applyFilter());
        cboPhongFilter.addActionListener(e -> applyFilter());
        txtTimKiem.addActionListener(e -> applyFilter());
    }

    private static class AvatarCellRenderer extends DefaultTableCellRenderer {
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
                    g2.fillOval(0, 0, 30, 30); g2.dispose(); super.paintComponent(g);
                }
            };
            av.setForeground(ac); av.setFont(new Font("Segoe UI", Font.BOLD, 11)); av.setPreferredSize(new Dimension(30, 30));
            JLabel nl = new JLabel(name); nl.setFont(UITheme.FONT_NORMAL); nl.setForeground(UITheme.TEXT_PRIMARY);
            cell.add(av); cell.add(nl);
            return cell;
        }
    }

    private void onPhanCong() {
        if (clientUI == null || clientUI.getClient() == null || !clientUI.getClient().isConnected()) {
            JOptionPane.showMessageDialog(this, "Chua ket noi toi server!", "Loi", JOptionPane.WARNING_MESSAGE); return;
        }
        String soCaStr = txtSoCa.getText().trim();
        if (soCaStr.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui long nhap so ca thi!", "Loi", JOptionPane.WARNING_MESSAGE); return; }
        int soCa;
        try { soCa = Integer.parseInt(soCaStr); if (soCa < 1) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "So ca phai la so nguyen >= 1!", "Loi", JOptionPane.WARNING_MESSAGE); return; }

        String soPhongStr = txtSoPhong.getText().trim();
        String soCBStr = txtSoCB.getText().trim();
        int soPhongVal = 0; // 0 = dung tat ca
        int soCBVal = 0;    // 0 = dung tat ca
        try { if (!soPhongStr.isEmpty()) { soPhongVal = Integer.parseInt(soPhongStr); if (soPhongVal < 1) throw new NumberFormatException(); } }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "So phong phai la so nguyen >= 1!", "Loi", JOptionPane.WARNING_MESSAGE); return; }
        try { if (!soCBStr.isEmpty()) { soCBVal = Integer.parseInt(soCBStr); if (soCBVal < 1) throw new NumberFormatException(); } }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "So can bo phai la so nguyen >= 1!", "Loi", JOptionPane.WARNING_MESSAGE); return; }
        final int soPhong = soPhongVal;
        final int soCB = soCBVal;

        btnPhanCong.setEnabled(false);

        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                Client client = clientUI.getClient();
                client.getNetworkUtil().sendMessage("PHAN_CONG_REQUEST|" + soCa + "|" + soPhong + "|" + soCB);
                String response = client.getNetworkUtil().receiveMessage();
                if (response == null || !response.startsWith("PHAN_CONG_RESPONSE|OK"))
                    throw new Exception("Loi tu server: " + response);
                Object listPC = client.getNetworkUtil().getOis().readObject();
                Object listGS = client.getNetworkUtil().getOis().readObject();
                return new Object[]{listPC, listGS};
            }
            @SuppressWarnings("unchecked")
            @Override protected void done() {
                btnPhanCong.setEnabled(true);
                try {
                    Object[] result = get();
                    List<PhanCong> pcList = (List<PhanCong>) result[0];
                    List<model.GiamSat> gsList = (List<model.GiamSat>) result[1];
                    if (pcList != null && !pcList.isEmpty()) {
                        capNhatDuLieu(pcList);
                        if (clientUI.getGiamSatPanel() != null) clientUI.getGiamSatPanel().capNhatDuLieu(gsList);
                        if (clientUI.getThongKePanel() != null) clientUI.getThongKePanel().capNhat();
                        JOptionPane.showMessageDialog(PhanCongPanel.this,
                            "Phan cong thanh cong! " + pcList.size() + " phan cong, " + gsList.size() + " giam sat.",
                            "Thanh cong", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(PhanCongPanel.this, "Loi phan cong: " + msg, "Loi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void onExport() {
        if (danhSachPhanCong.isEmpty()) { JOptionPane.showMessageDialog(this, "Chua co du lieu phan cong!", "Loi", JOptionPane.WARNING_MESSAGE); return; }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("DANHSACHPHANCONG.xlsx"));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel Files", "xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".xlsx")) file = new File(file.getAbsolutePath() + ".xlsx");
            try { new util.ExcelWriter(file).writePhanCongList(danhSachPhanCong); JOptionPane.showMessageDialog(this, "Xuat file thanh cong!\n" + file.getAbsolutePath()); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Loi xuat file: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    public void capNhatDuLieu(List<PhanCong> data) {
        this.danhSachGoc = new ArrayList<>(data); this.danhSachPhanCong = new ArrayList<>(data);
        updateFilterCombos(); refreshTable();
        btnExport.setEnabled(!data.isEmpty()); btnSua.setEnabled(!data.isEmpty());
    }

    private void updateFilterCombos() {
        Set<Integer> caSet = new HashSet<>(); Set<String> phongSet = new HashSet<>();
        for (PhanCong pc : danhSachGoc) { caSet.add(pc.getCaThi()); phongSet.add(pc.getPhongThi().getMaPhong()); }
        cboCaFilter.removeAllItems(); cboCaFilter.addItem("Tat ca"); caSet.stream().sorted().forEach(ca -> cboCaFilter.addItem("Ca " + ca));
        cboPhongFilter.removeAllItems(); cboPhongFilter.addItem("Tat ca"); phongSet.stream().sorted().forEach(cboPhongFilter::addItem);
        txtTimKiem.setText("");
    }

    private void applyFilter() {
        String ca = (String) cboCaFilter.getSelectedItem();
        String phong = (String) cboPhongFilter.getSelectedItem();
        String kw = txtTimKiem.getText().trim().toLowerCase();
        danhSachPhanCong = danhSachGoc.stream().filter(pc -> {
            if (ca != null && !ca.equals("Tat ca")) { int c = Integer.parseInt(ca.replace("Ca ", "")); if (pc.getCaThi() != c) return false; }
            if (phong != null && !phong.equals("Tat ca") && !pc.getPhongThi().getMaPhong().equals(phong)) return false;
            if (!kw.isEmpty()) { if (!pc.getCanBo().getMaCB().toLowerCase().contains(kw) && !pc.getCanBo().getHoTen().toLowerCase().contains(kw)) return false; }
            return true;
        }).collect(Collectors.toList());
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0); int stt = 1;
        for (PhanCong pc : danhSachPhanCong)
            tableModel.addRow(new Object[]{stt++, pc.getCanBo().getMaCB(), pc.getCanBo().getHoTen(),
                pc.getViTri() == 1 ? "X" : "", pc.getViTri() == 2 ? "X" : "", pc.getPhongThi().getMaPhong(), pc.getCaThi()});
    }

    public JTable getTable()                           { return table; }
    public DefaultTableModel getTableModel()           { return tableModel; }
    public JTextField getTxtSoCa()                     { return txtSoCa; }
    public JComboBox<String> getCboCaFilter()          { return cboCaFilter; }
    public JComboBox<String> getCboPhongFilter()       { return cboPhongFilter; }
    public JTextField getTxtTimKiem()                  { return txtTimKiem; }
    public JButton getBtnPhanCong()                    { return btnPhanCong; }
    public JButton getBtnExport()                      { return btnExport; }
    public JButton getBtnSua()                         { return btnSua; }
    public ClientUI getClientUI()                      { return clientUI; }
    public void setClientUI(ClientUI c)                { this.clientUI = c; }
    public List<PhanCong> getDanhSachPhanCong()        { return danhSachPhanCong; }
    public void setDanhSachPhanCong(List<PhanCong> l)  { this.danhSachPhanCong = l; }
}
