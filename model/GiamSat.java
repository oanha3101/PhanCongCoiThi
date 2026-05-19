package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GiamSat implements Serializable {
    private static final long serialVersionUID = 1L;

    private CanBo canBo;
    private List<PhongThi> danhSachPhong;
    private int caThi;

    public GiamSat() {
        this.danhSachPhong = new ArrayList<>();
    }

    public GiamSat(CanBo canBo, List<PhongThi> danhSachPhong) {
        this(canBo, danhSachPhong, 1);
    }

    public GiamSat(CanBo canBo, List<PhongThi> danhSachPhong, int caThi) {
        this.canBo = canBo;
        this.danhSachPhong = danhSachPhong != null ? danhSachPhong : new ArrayList<>();
        this.caThi = caThi;
    }

    public CanBo getCanBo() {
        return canBo;
    }

    public void setCanBo(CanBo canBo) {
        this.canBo = canBo;
    }

    public List<PhongThi> getDanhSachPhong() {
        return danhSachPhong;
    }

    public void setDanhSachPhong(List<PhongThi> danhSachPhong) {
        this.danhSachPhong = danhSachPhong;
    }

    public int getCaThi() {
        return caThi;
    }

    public void setCaThi(int caThi) {
        this.caThi = caThi;
    }

    @Override
    public String toString() {
        return "GiamSat{" +
                "canBo=" + canBo.getMaCB() +
                ", soPhong=" + danhSachPhong.size() +
                ", caThi=" + caThi +
                '}';
    }
}
