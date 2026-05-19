package util;

import model.CanBo;
import model.GiamSat;
import model.PhanCong;
import model.PhongThi;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ExcelWriter {
    private static final int REPORT_HEADER_ROWS = 4;

    private File file;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ExcelWriter() {
    }

    public ExcelWriter(File file) {
        this.file = file;
    }

    public ExcelWriter(String filePath) {
        this.file = new File(filePath);
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    /**
     * Xuất file DANHSACHPHANCONG.XLSX
     *
     * Cột: STT | Mã GV | Họ và tên | Giám thị 1 | Giám thị 2 | Phòng thi | Ca thi
     */
    public void writePhanCongList(List<PhanCong> danhSachPhanCong) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Map<Integer, List<PhanCong>> theoCa = nhomPhanCongTheoCa(danhSachPhanCong);
            String[] headers = {"STT", "Mã GV", "Họ và tên", "Giám thị 1", "Giám thị 2",
                    "Phòng thi", "Ca thi"};

            for (Map.Entry<Integer, List<PhanCong>> entry : theoCa.entrySet()) {
                Sheet sheet = workbook.createSheet("Ca " + entry.getKey());
                vietHeaderBaoCao(sheet, workbook,
                        "DANH SACH PHAN CONG CAN BO COI THI - CA " + entry.getKey(),
                        headers);

                int rowNum = REPORT_HEADER_ROWS;
                int stt = 1;
                for (PhanCong pc : entry.getValue()) {
                    Row row = sheet.createRow(rowNum++);
                    CanBo cb = pc.getCanBo();
                    PhongThi pt = pc.getPhongThi();

                    row.createCell(0).setCellValue(stt++);
                    row.createCell(1).setCellValue(cb.getMaCB());
                    row.createCell(2).setCellValue(cb.getHoTen());
                    row.createCell(3).setCellValue(pc.getViTri() == 1 ? "X" : "");
                    row.createCell(4).setCellValue(pc.getViTri() == 2 ? "X" : "");
                    row.createCell(5).setCellValue(pt.getMaPhong());
                    row.createCell(6).setCellValue(pc.getCaThi());
                }

                autoSizeColumns(sheet, headers.length);
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi ghi file DANHSACHPHANCONG: " + e.getMessage(), e);
        }
    }

    /**
     * Xuất file DANHSACHGIAMSAT.XLSX
     *
     * Cột: STT | Mã GV | Họ và tên | Phòng thi được giám sát
     */
    public void writeGiamSatList(List<GiamSat> danhSachGiamSat, List<PhanCong> danhSachPhanCong) {
        writeGiamSatList(danhSachGiamSat);
    }

    public void writeGiamSatList(List<GiamSat> danhSachGiamSat) {
        try (Workbook workbook = new XSSFWorkbook()) {
            String[] headers = {"STT", "Mã GV", "Họ và tên", "Phòng thi được giám sát"};

            Sheet sheet = workbook.createSheet("Giam sat hanh lang");
            vietHeaderBaoCao(sheet, workbook, "DANH SACH GIAM SAT HANH LANG", headers);

            int rowNum = REPORT_HEADER_ROWS;
            int stt = 1;
            for (GiamSat gs : danhSachGiamSat) {
                Row row = sheet.createRow(rowNum++);
                CanBo cb = gs.getCanBo();
                List<PhongThi> dsPhong = gs.getDanhSachPhong();

                row.createCell(0).setCellValue(stt++);
                row.createCell(1).setCellValue(cb.getMaCB());
                row.createCell(2).setCellValue(cb.getHoTen());
                row.createCell(3).setCellValue(taoChuoiPhong(dsPhong));
            }

            autoSizeColumns(sheet, headers.length);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi ghi file DANHSACHGIAMSAT: " + e.getMessage(), e);
        }
    }

    /**
     * Xuất danh sách cán bộ ra file Excel (dùng cho export từ giao diện).
     *
     * Cột: STT | Họ và tên | Ngày sinh | Mã cán bộ | Đơn vị công tác
     * (khớp với readCanBoList() trong ExcelReader)
     */
    public void writeCanBoList(List<CanBo> danhSachCanBo) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Cán bộ coi thi");

            String[] headers = {"STT", "Họ và tên", "Ngày sinh", "Mã cán bộ", "Đơn vị công tác"};
            vietHeaderBaoCao(sheet, workbook, "DANH SACH CAN BO COI THI", headers);

            int rowNum = REPORT_HEADER_ROWS;
            int stt = 1;
            for (CanBo cb : danhSachCanBo) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(stt++);
                row.createCell(1).setCellValue(cb.getHoTen());
                row.createCell(2).setCellValue(
                        cb.getNgaySinh() != null ? cb.getNgaySinh().format(DATE_FMT) : "");
                row.createCell(3).setCellValue(cb.getMaCB());
                row.createCell(4).setCellValue(cb.getDonVi());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi ghi file CANBOCOITHI: " + e.getMessage(), e);
        }
    }

    /**
     * Xuat danh sach phong thi ra file Excel.
     */
    public void writePhongThiList(List<PhongThi> danhSachPhongThi) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Phong thi");
            String[] headers = {"STT", "Phong thi", "Dia diem"};
            vietHeaderBaoCao(sheet, workbook, "DANH SACH PHONG THI", headers);
            int rowNum = REPORT_HEADER_ROWS, stt = 1;
            for (PhongThi pt : danhSachPhongThi) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(stt++);
                row.createCell(1).setCellValue(pt.getMaPhong());
                row.createCell(2).setCellValue(pt.getDiaDiem() != null ? pt.getDiaDiem() : "");
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream fos = new FileOutputStream(file)) { workbook.write(fos); }
        } catch (Exception e) { throw new RuntimeException("Loi ghi file PHONGTHI: " + e.getMessage(), e); }
    }

    /**
     * Tao chuoi mo ta day phong theo dung dinh dang de bai:
     *   1 phong  -> "Phong C101"
     *   Nhieu phong -> "Tu C101 den C110"
     */
    private String taoChuoiPhong(List<PhongThi> dsPhong) {
        if (dsPhong == null || dsPhong.isEmpty()) return "";
        if (dsPhong.size() == 1) return "Phong " + dsPhong.get(0).getMaPhong();
        return "Tu " + dsPhong.get(0).getMaPhong() + " den " + dsPhong.get(dsPhong.size() - 1).getMaPhong();
    }

    private Map<Integer, List<PhanCong>> nhomPhanCongTheoCa(List<PhanCong> danhSachPhanCong) {
        Map<Integer, List<PhanCong>> theoCa = new TreeMap<>();
        for (PhanCong pc : danhSachPhanCong) {
            theoCa.computeIfAbsent(pc.getCaThi(), k -> new ArrayList<>()).add(pc);
        }
        return theoCa;
    }


    private void vietHeader(Sheet sheet, Workbook workbook, String[] headers) {
        Row headerRow = sheet.createRow(REPORT_HEADER_ROWS - 1);
        CellStyle headerStyle = createHeaderStyle(workbook);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private void vietHeaderBaoCao(Sheet sheet, Workbook workbook, String title, String[] headers) {
        int lastCol = headers.length - 1;
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, lastCol));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, lastCol));

        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title);
        titleCell.setCellStyle(createTitleStyle(workbook));
        titleRow.setHeightInPoints(24);

        Row dateRow = sheet.createRow(1);
        Cell dateCell = dateRow.createCell(0);
        dateCell.setCellValue(taoDongNgayThang());
        dateCell.setCellStyle(createDateStyle(workbook));

        sheet.createRow(2);
        vietHeader(sheet, workbook, headers);
        sheet.createFreezePane(0, REPORT_HEADER_ROWS);
    }

    private void autoSizeColumns(Sheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Style cho dòng tiêu đề: đậm, nền xám nhạt, có viền.
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setItalic(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private String taoDongNgayThang() {
        LocalDate now = LocalDate.now();
        return "Ngay " + now.getDayOfMonth() + " thang " + now.getMonthValue() + " nam " + now.getYear();
    }
}
