package client.panels;

import model.PhongThi;
import client.ClientUI;
import util.ExcelReader;
import util.ExcelWriter;
import util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PhongThiPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMaPhong, txtDiaDiem, txtTimKiem;
    private JComboBox<String> cboDiaDiemFilter;
    private JButton btnThem, btnSua, btnXoa, btnTimKiem, btnImport, btnExport, btnXoaTatCa;

    private ClientUI clientUI;
    private List<PhongThi> danhSachPhongThi = new ArrayList<>();
    private List<PhongThi> danhSachGoc      = new ArrayList<>();
    private static final String[] COLS = {"STT", "Phong thi", "Dia diem"};

    public PhongThiPanel(ClientUI clientUI) {
        this.clientUI = clientUI;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        initComponents();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.pageHeader("Quan ly Phong thi", "Danh sach phong thi va dia diem to chuc"), BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Action row
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        btnThem   = UITheme.primaryButton("+ Them phong moi");
        btnImport = UITheme.outlineButton("\u2191 Nhap Excel");
        btnExport = UITheme.outlineButton("\u2193 Xuat Excel");
        btnXoaTatCa = UITheme.outlineButton("Xoa tat ca");
        btnXoaTatCa.setForeground(UITheme.DANGER);
        actionRow.add(btnThem); actionRow.add(btnImport); actionRow.add(btnExport);
        actionRow.add(Box.createHorizontalStrut(20)); actionRow.add(btnXoaTatCa);

        // Search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        searchRow.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        txtTimKiem = UITheme.searchField("Tim ma phong, dia diem...");
        txtTimKiem.setPreferredSize(new Dimension(260, 38));
        btnTimKiem = UITheme.outlineButton("Tim kiem");
        btnTimKiem.setPreferredSize(new Dimension(90, 38));
        cboDiaDiemFilter = new JComboBox<>();
        cboDiaDiemFilter.setFont(UITheme.FONT_NORMAL);
        cboDiaDiemFilter.setPreferredSize(new Dimension(200, 38));
        searchRow.add(txtTimKiem); searchRow.add(btnTimKiem); searchRow.add(cboDiaDiemFilter);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(actionRow, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });
        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        // Form
        card.add(buildFormPanel(), BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        wrap.add(card);
        add(wrap, BorderLayout.CENTER);

        btnImport.addActionListener(e -> onImport());
        btnExport.addActionListener(e -> onExport());
        btnXoaTatCa.addActionListener(e -> onXoaTatCa());
        btnThem.addActionListener(e -> onThem());
        btnSua.addActionListener(e -> onSua());
        btnXoa.addActionListener(e -> onXoa());
        btnTimKiem.addActionListener(e -> onTimKiem());
        txtTimKiem.addActionListener(e -> onTimKiem());
        cboDiaDiemFilter.addActionListener(e -> onFilter());
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
            BorderFactory.createEmptyBorder(14, 0, 4, 0)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6); g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; p.add(lbl("Ma phong:"), g);
        g.gridx = 1; txtMaPhong = UITheme.styledInput(); txtMaPhong.setPreferredSize(new Dimension(120, 34)); p.add(txtMaPhong, g);
        g.gridx = 2; p.add(lbl("Dia diem:"), g);
        g.gridx = 3; g.gridwidth = 3; txtDiaDiem = UITheme.styledInput(); txtDiaDiem.setPreferredSize(new Dimension(260, 34)); p.add(txtDiaDiem, g);

        g.gridy = 1; g.gridx = 0; g.gridwidth = 6;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnRow.setOpaque(false);
        btnSua = UITheme.outlineButton("Sua"); btnXoa = UITheme.dangerButton("Xoa");
        btnRow.add(btnSua); btnRow.add(btnXoa);
        p.add(btnRow, g);
        return p;
    }

    private JLabel lbl(String t) { JLabel l = new JLabel(t); l.setFont(UITheme.FONT_BOLD); l.setForeground(UITheme.TEXT_SECONDARY); return l; }

    private void onImport() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel", "xlsx", "xls"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<PhongThi> data = new ExcelReader(fc.getSelectedFile()).readPhongThiList();
            if (data != null && !data.isEmpty()) {
                if (clientUI.getClient() != null && clientUI.getClient().isConnected()) {
                    clientUI.getClient().sendExcelFile(fc.getSelectedFile(), client.Client.IMPORT_TYPE_PHONG);
                    String resp = clientUI.getClient().receiveMessage();
                    if (resp == null || !resp.startsWith("FILE_RESPONSE|OK|")) {
                        JOptionPane.showMessageDialog(this, "Loi tu server: " + resp, "Loi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    clientUI.loadDataFromServer();
                    JOptionPane.showMessageDialog(this, "Import server thanh cong: " + resp);
                } else {
                    setDanhSachPhongThi(data);
                    JOptionPane.showMessageDialog(this, "Import thanh cong " + data.size() + " phong thi!");
                }
            } else JOptionPane.showMessageDialog(this, "Khong co du lieu hop le!", "Canh bao", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Loi import: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
    }

    private void onExport() {
        if (danhSachPhongThi.isEmpty()) { JOptionPane.showMessageDialog(this, "Chua co du lieu!"); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("PHONGTHI.xlsx"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().endsWith(".xlsx")) f = new File(f.getAbsolutePath() + ".xlsx");
        try { new ExcelWriter(f).writePhongThiList(danhSachPhongThi); JOptionPane.showMessageDialog(this, "Export thanh cong!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Loi: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
    }

    private void onXoaTatCa() {
        if (clientUI == null || clientUI.getClient() == null || !clientUI.getClient().isConnected()) {
            JOptionPane.showMessageDialog(this, "Chua ket noi toi server!", "Loi", JOptionPane.WARNING_MESSAGE); return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Ban co chac muon xoa TOAN BO phong thi trong database?\nHan dong nay khong the hoan tac!",
            "Xac nhan xoa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            String resp = clientUI.getClient().deleteAllPhongThi();
            if (resp != null && resp.contains("OK")) {
                danhSachGoc.clear();
                danhSachPhongThi.clear();
                refreshTable();
                JOptionPane.showMessageDialog(this, "Da xoa toan bo phong thi!");
            } else {
                JOptionPane.showMessageDialog(this, "Loi tu server: " + resp, "Loi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Loi: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onThem() {
        String ma = txtMaPhong.getText().trim(), dd = txtDiaDiem.getText().trim();
        if (ma.isEmpty()) { JOptionPane.showMessageDialog(this, "Ma phong khong duoc trong!"); return; }
        for (PhongThi pt : danhSachGoc) if (pt.getMaPhong().equals(ma)) { JOptionPane.showMessageDialog(this, "Ma phong da ton tai!"); return; }
        danhSachGoc.add(new PhongThi(ma, dd)); danhSachPhongThi = new ArrayList<>(danhSachGoc); updateFilter(); refreshTable(); clearForm();
    }

    private void onSua() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chon phong can sua!"); return; }
        danhSachPhongThi.get(row).setDiaDiem(txtDiaDiem.getText().trim());
        danhSachPhongThi = new ArrayList<>(danhSachGoc); updateFilter(); refreshTable(); clearForm();
    }

    private void onXoa() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chon phong can xoa!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xac nhan xoa?", "Xoa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            danhSachGoc.remove(danhSachPhongThi.get(row)); danhSachPhongThi = new ArrayList<>(danhSachGoc); updateFilter(); refreshTable(); clearForm();
        }
    }

    private void onTimKiem() {
        String kw = txtTimKiem.getText().trim().toLowerCase();
        danhSachPhongThi = kw.isEmpty() ? new ArrayList<>(danhSachGoc)
            : danhSachGoc.stream().filter(pt -> pt.getMaPhong().toLowerCase().contains(kw) || (pt.getDiaDiem() != null && pt.getDiaDiem().toLowerCase().contains(kw))).collect(Collectors.toList());
        refreshTable();
    }

    private void onFilter() {
        String dd = (String) cboDiaDiemFilter.getSelectedItem();
        danhSachPhongThi = (dd == null || dd.equals("Tat ca")) ? new ArrayList<>(danhSachGoc)
            : danhSachGoc.stream().filter(pt -> dd.equals(pt.getDiaDiem())).collect(Collectors.toList());
        refreshTable();
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= danhSachPhongThi.size()) return;
        PhongThi pt = danhSachPhongThi.get(row);
        txtMaPhong.setText(pt.getMaPhong()); txtDiaDiem.setText(pt.getDiaDiem());
    }

    private void clearForm() { txtMaPhong.setText(""); txtDiaDiem.setText(""); table.clearSelection(); }

    private void updateFilter() {
        Set<String> ddSet = new LinkedHashSet<>();
        danhSachGoc.forEach(pt -> { if (pt.getDiaDiem() != null && !pt.getDiaDiem().isEmpty()) ddSet.add(pt.getDiaDiem()); });
        String sel = (String) cboDiaDiemFilter.getSelectedItem();
        cboDiaDiemFilter.removeAllItems(); cboDiaDiemFilter.addItem("Tat ca");
        ddSet.stream().sorted().forEach(cboDiaDiemFilter::addItem);
        if (sel != null) cboDiaDiemFilter.setSelectedItem(sel);
    }

    private void refreshTable() {
        tableModel.setRowCount(0); int stt = 1;
        for (PhongThi pt : danhSachPhongThi)
            tableModel.addRow(new Object[]{stt++, pt.getMaPhong(), pt.getDiaDiem()});
    }

    public void setEditEnabled(boolean en) { btnThem.setEnabled(en); btnSua.setEnabled(en); btnXoa.setEnabled(en); btnImport.setEnabled(en); }
    public JTable getTable() { return table; }
    public DefaultTableModel getTableModel() { return tableModel; }
    public List<PhongThi> getDanhSachPhongThi() { return danhSachPhongThi; }
    public void setDanhSachPhongThi(List<PhongThi> list) { this.danhSachPhongThi = list; this.danhSachGoc = new ArrayList<>(list); updateFilter(); refreshTable(); }
    public JButton getBtnImport() { return btnImport; }
    public ClientUI getClientUI() { return clientUI; }
}
