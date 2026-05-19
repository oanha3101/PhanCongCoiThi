package model;

import java.io.Serializable;

public class PhongThi implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maPhong;
    private String diaDiem;

    public PhongThi() {
    }

    public PhongThi(String maPhong, String diaDiem) {
        this.maPhong = maPhong;
        this.diaDiem = diaDiem;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getDiaDiem() {
        return diaDiem;
    }

    public void setDiaDiem(String diaDiem) {
        this.diaDiem = diaDiem;
    }

    @Override
    public String toString() {
        return "PhongThi{" +
                "maPhong='" + maPhong + '\'' +
                ", diaDiem='" + diaDiem + '\'' +
                '}';
    }
}
