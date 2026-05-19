package client.panels;

import model.CanBo;
import client.ClientUI;
import util.ExcelReader;
import util.ExcelWriter;
import util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class CanBoPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMaCB, txtHoTen, txtNgaySinh, txtDonVi;
    private JTextField txtTimKiem;
    private JComboBox<String> cboDonViFilter;
    private JButton btnThem, btnSua, btnXoa, btnTimKiem, btnImport, btnExport, btnXoaTatCa;

    private ClientUI clientUI;
    private List<CanBo> danhSachCanBo = new ArrayList<>();
    private List<CanBo> danhSachGoc   = new ArrayList<>();

    private static final String[] COLS = {"STT", "Ma CB", "Ho va ten", "Ngay sinh", "Don vi"};
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CanBoPanel(ClientUI clientUI) {
        this.clientUI = clientUI;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        initComponents();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // ── Page header ────────────────────────────────────────────────────────
        JPanel header = UITheme.pageHeader("Quan ly Can bo coi thi",
                "Danh sach va phan cong nhiem vu can bo");
        add(header, BorderLayout.NORTH);

        // ── Center card ────────────────────────────────────────────────────────
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 0));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ── Action row ────────────────────────────────────────────────────────
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);

        btnThem   = UITheme.primaryButton("+ Them can bo moi");
        btnImport = UITheme.outlineButton("\u2191 Nhap Excel");
        btnExport = UITheme.outlineButton("\u2193 Xuat Excel");
        btnXoaTatCa = UITheme.outlineButton("Xoa tat ca");
        btnXoaTatCa.setForeground(UITheme.DANGER);
        actionRow.add(btnThem);
        actionRow.add(btnImport);
        actionRow.add(btnExport);
        actionRow.add(Box.createHorizontalStrut(20));
        actionRow.add(btnXoaTatCa);

        // ── Search + filter row ───────────────────────────────────────────────
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        searchRow.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        txtTimKiem = UITheme.searchField("Tim ma, ten can bo...");
        txtTimKiem.setPreferredSize(new Dimension(260, 38));
        btnTimKiem = UITheme.outlineButton("Tim kiem");
        btnTimKiem.setPreferredSize(new Dimension(90, 38));

        cboDonViFilter = new JComboBox<>();
        cboDonViFilter.setFont(UITheme.FONT_NORMAL);
        cboDonViFilter.setPreferredSize(new Dimension(200, 38));

        searchRow.add(txtTimKiem);
        searchRow.add(btnTimKiem);
        searchRow.add(cboDonViFilter);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setOpaque(false);
        topSection.add(actionRow, BorderLayout.NORTH);
        topSection.add(searchRow, BorderLayout.CENTER);

        card.add(topSection, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        // Custom renderer: cot Ho va ten co avatar
        table.getColumnModel().getColumn(2).setCellRenderer(new AvatarNameRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(180);

        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });

        JScrollPane scroll = UITheme.scrollPane(table);
        card.add(scroll, BorderLayout.CENTER);

        // ── Form panel (bottom) ───────────────────────────────────────────────
        card.add(buildFormPanel(), BorderLayout.SOUTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        centerWrap.add(card, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        // Events
        btnImport.addActionListener(e -> onImport());
        btnExport.addActionListener(e -> onExport());
        btnXoaTatCa.addActionListener(e -> onXoaTatCa());
        btnThem.addActionListener(e -> onThem());
        btnSua.addActionListener(e -> onSua());
        btnXoa.addActionListener(e -> onXoa());
        btnTimKiem.addActionListener(e -> onTimKiem());
        txtTimKiem.addActionListener(e -> onTimKiem());
        cboDonViFilter.addActionListener(e -> onFilter());
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
            BorderFactory.createEmptyBorder(14, 0, 4, 0)
        ));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6); g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; p.add(label("Ma CB:"), g);
        g.gridx = 1; txtMaCB = UITheme.styledInput(); txtMaCB.setPreferredSize(new Dimension(100, 34)); p.add(txtMaCB, g);
        g.gridx = 2; p.add(label("Ho ten:"), g);
        g.gridx = 3; g.gridwidth = 3; txtHoTen = UITheme.styledInput(); txtHoTen.setPreferredSize(new Dimension(220, 34)); p.add(txtHoTen, g);

        g.gridy = 1; g.gridx = 0; g.gridwidth = 1; p.add(label("Ngay sinh:"), g);
        g.gridx = 1; txtNgaySinh = UITheme.styledInput(); txtNgaySinh.setPreferredSize(new Dimension(100, 34)); p.add(txtNgaySinh, g);
        g.gridx = 2; p.add(label("Don vi:"), g);
        g.gridx = 3; g.gridwidth = 3; txtDonVi = UITheme.styledInput(); txtDonVi.setPreferredSize(new Dimension(220, 34)); p.add(txtDonVi, g);

        g.gridy = 2; g.gridx = 0; g.gridwidth = 6;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnRow.setOpaque(false);
        btnSua = UITheme.outlineButton("Sua");
        btnXoa = UITheme.dangerButton("Xoa");
        btnRow.add(btnSua);
        btnRow.add(btnXoa);
        p.add(btnRow, g);
        return p;
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }

    // ── Avatar + name table cell renderer ────────────────────────────────────
    private static class AvatarNameRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focused, int row, int col) {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            String name = val != null ? val.toString() : "";
            cell.setBackground(sel ? UITheme.TABLE_SELECT : (row % 2 == 0 ? UITheme.TABLE_ROW_ODD : UITheme.TABLE_ROW_EVEN));
            cell.setOpaque(true);

            // Avatar circle
            String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            Color ac = UITheme.getAvatarColor(name);
            JLabel avatar = new JLabel(initial, SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(ac.getRed(), ac.getGreen(), ac.getBlue(), 28));
                    g2.fillOval(0, 0, 32, 32);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            avatar.setForeground(ac);
            avatar.setFont(new Font("Segoe UI", Font.BOLD, 12));
            avatar.setPreferredSize(new Dimension(32, 32));

            JLabel nameLbl = new JLabel(name);
            nameLbl.setFont(UITheme.FONT_NORMAL);
            nameLbl.setForeground(UITheme.TEXT_PRIMARY);

            cell.add(avatar);
            cell.add(nameLbl);
            return cell;
        }
    }

    // ── Logic (unchanged) ─────────────────────────────────────────────────────
    private void onImport() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel", "xlsx", "xls"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = fc.getSelectedFile();
        try {
            List<CanBo> data = new ExcelReader(file).readCanBoList();
            if (data != null && !data.isEmpty()) {
                if (clientUI.getClient() != null && clientUI.getClient().isConnected()) {
                    clientUI.getClient().sendExcelFile(file, client.Client.IMPORT_TYPE_CANBO);
                    String resp = clientUI.getClient().receiveMessage();
                    if (resp == null || !resp.startsWith("FILE_RESPONSE|OK|")) {
                        JOptionPane.showMessageDialog(this, "Loi tu server: " + resp, "Loi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    clientUI.loadDataFromServer();
                    JOptionPane.showMessageDialog(this, "Import server thanh cong: " + resp);
                } else {
                    danhSachGoc = data; danhSachCanBo = new ArrayList<>(data);
                    updateFilter(); refreshTable();
                    JOptionPane.showMessageDialog(this, "Import thanh cong " + data.size() + " can bo!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Khong tim thay du lieu hop le!", "Canh bao", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Loi import: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onExport() {
        if (danhSachCanBo.isEmpty()) { JOptionPane.showMessageDialog(this, "Chua co du lieu!"); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("CANBOCOITHI.xlsx"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().endsWith(".xlsx")) f = new File(f.getAbsolutePath() + ".xlsx");
        try { new ExcelWriter(f).writeCanBoList(danhSachCanBo); JOptionPane.showMessageDialog(this, "Export thanh cong!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Loi export: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
    }

    private void onXoaTatCa() {
        if (clientUI == null || clientUI.getClient() == null || !clientUI.getClient().isConnected()) {
            JOptionPane.showMessageDialog(this, "Chua ket noi toi server!", "Loi", JOptionPane.WARNING_MESSAGE); return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Ban co chac muon xoa TOAN BO can bo trong database?\nHan dong nay khong the hoan tac!",
            "Xac nhan xoa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            String resp = clientUI.getClient().deleteAllCanBo();
            if (resp != null && resp.contains("OK")) {
                danhSachGoc.clear();
                danhSachCanBo.clear();
                refreshTable();
                JOptionPane.showMessageDialog(this, "Da xoa toan bo can bo!");
            } else {
                JOptionPane.showMessageDialog(this, "Loi tu server: " + resp, "Loi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Loi: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onThem() {
        String ma = txtMaCB.getText().trim(), ten = txtHoTen.getText().trim();
        String nsStr = txtNgaySinh.getText().trim(), dv = txtDonVi.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) { JOptionPane.showMessageDialog(this, "Ma CB va Ho ten khong duoc trong!"); return; }
        LocalDate ns = null;
        if (!nsStr.isEmpty()) try { ns = LocalDate.parse(nsStr, DATE_FMT); } catch (Exception e) { JOptionPane.showMessageDialog(this, "Ngay sinh sai dinh dang dd/MM/yyyy!"); return; }
        for (CanBo cb : danhSachGoc) if (cb.getMaCB().equals(ma)) { JOptionPane.showMessageDialog(this, "Ma CB da ton tai!"); return; }
        danhSachGoc.add(new CanBo(ma, ten, ns, dv));
        danhSachCanBo = new ArrayList<>(danhSachGoc);
        updateFilter(); refreshTable(); clearForm();
    }

    private void onSua() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chon can bo can sua!"); return; }
        CanBo cb = danhSachCanBo.get(row);
        cb.setHoTen(txtHoTen.getText().trim()); cb.setDonVi(txtDonVi.getText().trim());
        String nsStr = txtNgaySinh.getText().trim();
        if (!nsStr.isEmpty()) try { cb.setNgaySinh(LocalDate.parse(nsStr, DATE_FMT)); } catch (Exception e) { JOptionPane.showMessageDialog(this, "Ngay sinh sai dinh dang!"); return; }
        danhSachCanBo = new ArrayList<>(danhSachGoc); updateFilter(); refreshTable(); clearForm();
    }

    private void onXoa() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chon can bo can xoa!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xac nhan xoa?", "Xoa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            danhSachGoc.remove(danhSachCanBo.get(row)); danhSachCanBo = new ArrayList<>(danhSachGoc);
            updateFilter(); refreshTable(); clearForm();
        }
    }

    private void onTimKiem() {
        String kw = txtTimKiem.getText().trim().toLowerCase();
        danhSachCanBo = kw.isEmpty() ? new ArrayList<>(danhSachGoc)
            : danhSachGoc.stream().filter(cb -> cb.getMaCB().toLowerCase().contains(kw) || cb.getHoTen().toLowerCase().contains(kw)).collect(Collectors.toList());
        refreshTable();
    }

    private void onFilter() {
        String dv = (String) cboDonViFilter.getSelectedItem();
        danhSachCanBo = (dv == null || dv.equals("Tat ca")) ? new ArrayList<>(danhSachGoc)
            : danhSachGoc.stream().filter(cb -> cb.getDonVi().equals(dv)).collect(Collectors.toList());
        refreshTable();
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= danhSachCanBo.size()) return;
        CanBo cb = danhSachCanBo.get(row);
        txtMaCB.setText(cb.getMaCB()); txtHoTen.setText(cb.getHoTen());
        txtNgaySinh.setText(cb.getNgaySinh() != null ? cb.getNgaySinh().format(DATE_FMT) : "");
        txtDonVi.setText(cb.getDonVi());
    }

    private void clearForm() {
        txtMaCB.setText(""); txtHoTen.setText(""); txtNgaySinh.setText(""); txtDonVi.setText("");
        table.clearSelection();
    }

    private void updateFilter() {
        Set<String> dvSet = new LinkedHashSet<>();
        danhSachGoc.forEach(cb -> { if (cb.getDonVi() != null && !cb.getDonVi().isEmpty()) dvSet.add(cb.getDonVi()); });
        String sel = (String) cboDonViFilter.getSelectedItem();
        cboDonViFilter.removeAllItems();
        cboDonViFilter.addItem("Tat ca");
        dvSet.stream().sorted().forEach(cboDonViFilter::addItem);
        if (sel != null) cboDonViFilter.setSelectedItem(sel);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        int stt = 1;
        for (CanBo cb : danhSachCanBo)
            tableModel.addRow(new Object[]{stt++, cb.getMaCB(), cb.getHoTen(),
                cb.getNgaySinh() != null ? cb.getNgaySinh().format(DATE_FMT) : "", cb.getDonVi()});
    }

    public void setEditEnabled(boolean en) { btnThem.setEnabled(en); btnSua.setEnabled(en); btnXoa.setEnabled(en); btnImport.setEnabled(en); }
    public JTable getTable() { return table; }
    public DefaultTableModel getTableModel() { return tableModel; }
    public List<CanBo> getDanhSachCanBo() { return danhSachCanBo; }
    public void setDanhSachCanBo(List<CanBo> list) { this.danhSachCanBo = list; this.danhSachGoc = new ArrayList<>(list); updateFilter(); refreshTable(); }
    public JButton getBtnImport() { return btnImport; }
    public JButton getBtnExport() { return btnExport; }
    public ClientUI getClientUI() { return clientUI; }
}
