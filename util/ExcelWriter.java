package util;

import model.CanBo;
import model.GiamSat;
import model.PhanCong;
import model.PhongThi;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelWriter {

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
            Sheet sheet = workbook.createSheet("Phân công");

            // --- Dòng tiêu đề ---
            String[] headers = {"STT", "Mã GV", "Họ và tên", "Giám thị 1", "Giám thị 2",
                    "Phòng thi", "Ca thi"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // --- Dữ liệu ---
            int rowNum = 1;
            int stt = 1;
            for (PhanCong pc : danhSachPhanCong) {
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

            // Tự động chỉnh độ rộng cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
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
    public void writeGiamSatList(List<GiamSat> danhSachGiamSat) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Giám sát hành lang");

            // --- Dòng tiêu đề ---
            String[] headers = {"STT", "Mã GV", "Họ và tên", "Phòng thi được giám sát"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // --- Dữ liệu ---
            int rowNum = 1;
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

            // Tự động chỉnh độ rộng cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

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
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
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
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowNum = 1, stt = 1;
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

        return style;
    }
}
