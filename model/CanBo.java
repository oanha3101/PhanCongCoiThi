package model;

import java.io.Serializable;
import java.time.LocalDate;

public class CanBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maCB;
    private String hoTen;
    private LocalDate ngaySinh;
    private String donVi;

    public CanBo() {
    }

    public CanBo(String maCB, String hoTen, LocalDate ngaySinh, String donVi) {
        this.maCB = maCB;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.donVi = donVi;
    }

    public String getMaCB() {
        return maCB;
    }

    public void setMaCB(String maCB) {
        this.maCB = maCB;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    @Override
    public String toString() {
        return "CanBo{" +
                "maCB='" + maCB + '\'' +
                ", hoTen='" + hoTen + '\'' +
                ", ngaySinh=" + ngaySinh +
                ", donVi='" + donVi + '\'' +
                '}';
    }
}
