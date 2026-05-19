package client.panels;

import model.GiamSat;
import model.PhongThi;
import client.ClientUI;
import util.ExcelWriter;
import util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GiamSatPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JButton btnExport;
    private JTextField txtSearch;
    private JComboBox<String> cmbLoaiPhong; // loc: "Tat ca", "Co phong", "Khong co phong"
    private ClientUI clientUI;
    private List<GiamSat> danhSachGiamSat = new ArrayList<>();
    private static final String[] COLS = {"STT", "Ma GV", "Ho va ten", "Phong thi giam sat"};

    public GiamSatPanel(ClientUI clientUI) {
        this.clientUI = clientUI;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        initComponents();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(UITheme.pageHeader("Giam sat hanh lang",
                "Danh sach can bo giam sat hanh lang — phu trach phong thi"), BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ── Action row: export button ──────────────────────────────────────────
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        btnExport = UITheme.outlineButton("\u2193 Xuat Excel");
        btnExport.setEnabled(false);
        actionRow.add(btnExport);

        // So ket qua
        JLabel lblCount = new JLabel("0 can bo");
        lblCount.setFont(UITheme.FONT_NORMAL);
        lblCount.setForeground(UITheme.TEXT_SECONDARY);
        actionRow.add(Box.createHorizontalStrut(10));
        actionRow.add(lblCount);
        card.add(actionRow, BorderLayout.NORTH);

        // ── Filter/search row ──────────────────────────────────────────────────
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        filterRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        // Search box
        JLabel lbSearch = new JLabel("Tim kiem:");
        lbSearch.setFont(UITheme.FONT_BOLD);
        lbSearch.setForeground(UITheme.TEXT_SECONDARY);
        filterRow.add(lbSearch);

        txtSearch = UITheme.styledInput();
        txtSearch.setPreferredSize(new Dimension(220, 34));
        txtSearch.putClientProperty("JTextField.placeholderText", "Ma GV hoac Ho ten...");
        filterRow.add(txtSearch);

        // Filter combo
        JLabel lbLoc = new JLabel("Loc phong:");
        lbLoc.setFont(UITheme.FONT_BOLD);
        lbLoc.setForeground(UITheme.TEXT_SECONDARY);
        filterRow.add(Box.createHorizontalStrut(6));
        filterRow.add(lbLoc);

        cmbLoaiPhong = new JComboBox<>(new String[]{"Tat ca", "Co phong giam sat", "Chua co phong"});
        cmbLoaiPhong.setFont(UITheme.FONT_NORMAL);
        cmbLoaiPhong.setPreferredSize(new Dimension(180, 34));
        filterRow.add(cmbLoaiPhong);

        // Reset button
        JButton btnReset = UITheme.outlineButton("Xoa loc");
        filterRow.add(btnReset);

        card.add(filterRow, BorderLayout.CENTER);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(2).setCellRenderer(new AvatarCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);

        card.add(UITheme.scrollPane(table), BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        wrap.add(card);
        add(wrap, BorderLayout.CENTER);

        // ── Listeners ─────────────────────────────────────────────────────────
        btnExport.addActionListener(e -> onExport());

        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbLoaiPhong.setSelectedIndex(0);
            applyFilter();
        });

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });

        cmbLoaiPhong.addActionListener(e -> applyFilter());

        // Update count label when filter changes
        sorter.addRowSorterListener(e -> {
            int visible = table.getRowCount();
            int total   = tableModel.getRowCount();
            lblCount.setText(visible == total ? total + " can bo" : visible + "/" + total + " can bo");
        });
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        int loai = cmbLoaiPhong.getSelectedIndex(); // 0=all, 1=co phong, 2=chua co

        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        if (!keyword.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword), 1, 2));
        }

        if (loai == 1) {
            // Co phong giam sat: col 3 khong rong
            filters.add(RowFilter.regexFilter(".+", 3));
        } else if (loai == 2) {
            // Chua co phong: col 3 rong
            filters.add(RowFilter.regexFilter("^$", 3));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else if (filters.size() == 1) {
            sorter.setRowFilter(filters.get(0));
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    private static class AvatarCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            String name = val != null ? val.toString() : "";
            cell.setBackground(sel ? UITheme.TABLE_SELECT
                    : (row % 2 == 0 ? UITheme.TABLE_ROW_ODD : UITheme.TABLE_ROW_EVEN));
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
            av.setForeground(ac); av.setFont(new Font("Segoe UI", Font.BOLD, 11));
            av.setPreferredSize(new Dimension(30, 30));
            JLabel nl = new JLabel(name); nl.setFont(UITheme.FONT_NORMAL); nl.setForeground(UITheme.TEXT_PRIMARY);
            cell.add(av); cell.add(nl);
            return cell;
        }
    }

    private void onExport() {
        if (danhSachGiamSat.isEmpty()) { JOptionPane.showMessageDialog(this, "Chua co du lieu!"); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("DANHSACHGIAMSAT.xlsx"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().endsWith(".xlsx")) f = new File(f.getAbsolutePath() + ".xlsx");
        try {
            new ExcelWriter(f).writeGiamSatList(danhSachGiamSat);
            JOptionPane.showMessageDialog(this, "Xuat file thanh cong!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Loi: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void capNhatDuLieu(List<GiamSat> data) {
        this.danhSachGiamSat = data != null ? data : new ArrayList<>();
        tableModel.setRowCount(0);
        int stt = 1;
        for (GiamSat gs : danhSachGiamSat) {
            tableModel.addRow(new Object[]{
                stt++,
                gs.getCanBo().getMaCB(),
                gs.getCanBo().getHoTen(),
                taoChuoi(gs.getDanhSachPhong())
            });
        }
        btnExport.setEnabled(!danhSachGiamSat.isEmpty());
        applyFilter();
    }

    private String taoChuoi(List<PhongThi> ds) {
        if (ds == null || ds.isEmpty()) return "";
        if (ds.size() == 1) return "Phong " + ds.get(0).getMaPhong();
        return "Tu " + ds.get(0).getMaPhong() + " den " + ds.get(ds.size()-1).getMaPhong();
    }

    public JTable getTable()                            { return table; }
    public DefaultTableModel getTableModel()            { return tableModel; }
    public List<GiamSat> getDanhSachGiamSat()           { return danhSachGiamSat; }
    public void setDanhSachGiamSat(List<GiamSat> list) { capNhatDuLieu(list); }
    public JButton getBtnExport()                       { return btnExport; }
    public ClientUI getClientUI()                       { return clientUI; }
}
