package util;

import model.CanBo;
import model.PhongThi;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelReader {

    private File file;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ExcelReader() {
    }

    public ExcelReader(File file) {
        this.file = file;
    }

    public ExcelReader(String filePath) {
        this.file = new File(filePath);
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    /**
     * Đọc file CANBOCOITHI.XLSX
     *
     * Cột: STT | Họ và tên | Ngày sinh | Mã cán bộ | Đơn vị công tác
     *       0      1           2           3            4
     */
    public List<CanBo> readCanBoList() {
        List<CanBo> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {

            // Tìm sheet cán bộ linh hoạt (hỗ trợ có/không dấu)
            Sheet sheet = findSheetFlexible(workbook, "Danh sách cán bộ", "Danh sach can bo", "Cán bộ", "Can bo");
            if (sheet == null) {
                // Tìm sheet có chứa từ "can bo" trong tên
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    String name = workbook.getSheetAt(i).getSheetName().toLowerCase();
                    if (name.contains("can bo") || name.contains("cán bộ") || name.contains("canbo")) {
                        sheet = workbook.getSheetAt(i);
                        break;
                    }
                }
            }
            if (sheet == null) {
                sheet = workbook.getSheetAt(0);
            }
            Iterator<Row> rowIterator = sheet.iterator();

            // Bỏ qua dòng tiêu đề
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();

                // Theo file thực tế của người dùng:
                // 0: TT | 1: Mã GV | 2: Họ Tên | 3: Ngày sinh | 4: Đơn vị công tác
                String maCB = getCellString(row, 1);
                String hoTen = getCellString(row, 2);
                String ngaySinhStr = getCellString(row, 3);
                String donVi = getCellString(row, 4);

                // Bỏ qua dòng trống
                if (maCB == null || maCB.trim().isEmpty()) {
                    continue;
                }

                LocalDate ngaySinh = null;
                if (ngaySinhStr != null && !ngaySinhStr.trim().isEmpty()) {
                    try {
                        ngaySinh = LocalDate.parse(ngaySinhStr.trim(), DATE_FMT);
                    } catch (Exception e) {
                        // Nếu parse lỗi thì để null
                    }
                }

                result.add(new CanBo(maCB.trim(), hoTen != null ? hoTen.trim() : "",
                        ngaySinh, donVi != null ? donVi.trim() : ""));
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file CANBOCOITHI: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * Đọc file PHONGTHI.XLSX
     *
     * Cột: STT | Phòng thi | Địa điểm
     *       0      1          2
     */
    public List<PhongThi> readPhongThiList() {
        List<PhongThi> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {

            // Tìm sheet phòng thi linh hoạt (hỗ trợ có/không dấu)
            Sheet sheet = findSheetFlexible(workbook, "DS phòng thi", "DS phong thi", "Phòng thi", "Phong thi", "PhongThi");
            if (sheet == null) {
                // Tìm sheet có chứa từ "phong" trong tên
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    String name = workbook.getSheetAt(i).getSheetName().toLowerCase();
                    if (name.contains("phong") || name.contains("phòng")) {
                        sheet = workbook.getSheetAt(i);
                        break;
                    }
                }
            }
            if (sheet == null) {
                sheet = workbook.getSheetAt(0);
            }
            Iterator<Row> rowIterator = sheet.iterator();

            // Bỏ qua dòng tiêu đề
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();

                String maPhong = getCellString(row, 1);
                String diaDiem = getCellString(row, 2);

                // Bỏ qua dòng trống
                if (maPhong == null || maPhong.trim().isEmpty()) {
                    continue;
                }

                result.add(new PhongThi(maPhong.trim(), diaDiem != null ? diaDiem.trim() : ""));
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file PHONGTHI: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * Đọc giá trị ô dưới dạng String. Hỗ trợ Date, Numeric, String.
     */
    /**
     * Tìm sheet theo nhiều tên có thể (hỗ trợ có dấu / không dấu).
     */
    private Sheet findSheetFlexible(Workbook workbook, String... names) {
        for (String name : names) {
            Sheet s = workbook.getSheet(name);
            if (s != null) return s;
        }
        // Thử tìm case-insensitive
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            String sheetName = workbook.getSheetAt(i).getSheetName().trim();
            for (String name : names) {
                if (sheetName.equalsIgnoreCase(name.trim())) {
                    return workbook.getSheetAt(i);
                }
            }
        }
        return null;
    }

    private String getCellString(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    // Nếu là ô Ngày tháng trong Excel
                    return cell.getLocalDateTimeCellValue().format(DATE_FMT);
                }
                // Xử lý số (ví dụ Mã GV dạng số hoặc STT)
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    return String.valueOf((long) val);
                }
                return String.valueOf(val);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }
}
