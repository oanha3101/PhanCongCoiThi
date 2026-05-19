package model;

import java.io.Serializable;

public class PhanCong implements Serializable {
    private static final long serialVersionUID = 1L;

    private CanBo canBo;
    private PhongThi phongThi;
    private int viTri;   // 1 = Giám thị 1, 2 = Giám thị 2
    private int caThi;   // số thứ tự ca, bắt đầu từ 1

    public PhanCong() {
    }

    public PhanCong(CanBo canBo, PhongThi phongThi, int viTri, int caThi) {
        this.canBo = canBo;
        this.phongThi = phongThi;
        this.viTri = viTri;
        this.caThi = caThi;
    }

    public CanBo getCanBo() {
        return canBo;
    }

    public void setCanBo(CanBo canBo) {
        this.canBo = canBo;
    }

    public PhongThi getPhongThi() {
        return phongThi;
    }

    public void setPhongThi(PhongThi phongThi) {
        this.phongThi = phongThi;
    }

    public int getViTri() {
        return viTri;
    }

    public void setViTri(int viTri) {
        this.viTri = viTri;
    }

    public int getCaThi() {
        return caThi;
    }

    public void setCaThi(int caThi) {
        this.caThi = caThi;
    }

    @Override
    public String toString() {
        return "PhanCong{" +
                "canBo=" + canBo.getMaCB() +
                ", phongThi=" + phongThi.getMaPhong() +
                ", viTri=" + viTri +
                ", caThi=" + caThi +
                '}';
    }
}
