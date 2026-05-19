package server;

import model.CanBo;
import model.GiamSat;
import model.PhanCong;
import model.PhongThi;

import java.util.*;

public class PhanCongService {

    private List<CanBo> danhSachCanBo;
    private List<PhongThi> danhSachPhongThi;
    private int soCa;
    private static final int MAX_RETRIES = 100;

    // Luu thu tu sau khi shuffle Ca 1 de dung nhat quan cho giam sat hanh lang
    private List<CanBo> shuffledCanBoSauCa1 = null;

    public PhanCongService() {}
    public PhanCongService(List<CanBo> dsCanBo, List<PhongThi> dsPT, int soCa) {
        this.danhSachCanBo = dsCanBo;
        this.danhSachPhongThi = dsPT;
        this.soCa = soCa;
    }

    public List<CanBo> getDanhSachCanBo() { return danhSachCanBo; }
    public void setDanhSachCanBo(List<CanBo> l) { this.danhSachCanBo = l; }
    public List<PhongThi> getDanhSachPhongThi() { return danhSachPhongThi; }
    public void setDanhSachPhongThi(List<PhongThi> l) { this.danhSachPhongThi = l; }
    public int getSoCa() { return soCa; }
    public void setSoCa(int s) { this.soCa = s; }

    // =========================================================================
    // PHAN CONG TU DONG
    //
    // Rang buoc:
    //   Ca 1 : moi phong 2 giam thi, tu do, shuffle ngau nhien.
    //   Ca 2+: a) CB khong duoc ve phong da ngoi o CA 1 (VINH VIEN).
    //          b) CB khong duoc ve phong da ngoi o CA LIEN TRUOC.
    //          c) Hai CB da tung cung phong bat ky ca nao => khong duoc cung phong (LUY TIEN).
    //   TAT CA m nguoi (ke ca giam sat hanh lang) deu duoc dung lam giam thi.
    // =========================================================================
    public List<PhanCong> phanCongTuDong(List<CanBo> dsCanBo, List<PhongThi> dsPhong, int soCa) {
        List<PhanCong> ketQua = new ArrayList<>();
        int n = dsPhong.size();
        int m = dsCanBo.size();

        if (m < 2 * n)
            throw new IllegalArgumentException("So giam thi (" + m + ") phai >= 2 * so phong (" + 2 * n + ")");
        if (soCa < 1)
            throw new IllegalArgumentException("So ca phai >= 1");

        // Dung toan bo m nguoi cho tat ca cac ca
        List<CanBo> tatCaCanBo = new ArrayList<>(dsCanBo);

        // --- Cac cau truc rang buoc ---
        // phong -> CB ngoi CA LIEN TRUOC (reset moi ca)
        Map<String, Set<String>> phongCbCaTruoc = new HashMap<>();
        for (PhongThi p : dsPhong) phongCbCaTruoc.put(p.getMaPhong(), new HashSet<>());

        // CB -> set phong da ngoi CA 1 (VINH VIEN)
        Map<String, Set<String>> cbPhongCa1 = new HashMap<>();
        for (CanBo cb : tatCaCanBo) cbPhongCa1.put(cb.getMaCB(), new HashSet<>());

        // Cap CB da tung cung phong (LUY TIEN)
        Set<String> capDaTungCungPhong = new HashSet<>();

        // ── CA 1: Tu do (shuffle 1 lan, ghi nho thu tu) ───────────────────────
        Collections.shuffle(tatCaCanBo);
        shuffledCanBoSauCa1 = new ArrayList<>(tatCaCanBo); // luu lai cho giam sat HL

        Map<String, Set<String>> phongCbCa1 = new HashMap<>();
        for (int i = 0; i < n; i++) {
            CanBo gt1 = tatCaCanBo.get(2 * i);
            CanBo gt2 = tatCaCanBo.get(2 * i + 1);
            PhongThi phong = dsPhong.get(i);

            ketQua.add(new PhanCong(gt1, phong, 1, 1));
            ketQua.add(new PhanCong(gt2, phong, 2, 1));

            Set<String> cap = new HashSet<>();
            cap.add(gt1.getMaCB()); cap.add(gt2.getMaCB());
            phongCbCa1.put(phong.getMaPhong(), cap);
            capDaTungCungPhong.add(taoKeyCap(gt1.getMaCB(), gt2.getMaCB()));
            cbPhongCa1.get(gt1.getMaCB()).add(phong.getMaPhong());
            cbPhongCa1.get(gt2.getMaCB()).add(phong.getMaPhong());
        }
        phongCbCaTruoc.clear();
        phongCbCaTruoc.putAll(phongCbCa1);

        // ── CA 2 TRO DI ───────────────────────────────────────────────────────
        for (int ca = 2; ca <= soCa; ca++) {
            boolean assigned = false;

            for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
                List<PhanCong> caResult = new ArrayList<>();
                Map<String, Set<String>> caPhongCB = new HashMap<>();
                Set<String> daDungTrongCa = new HashSet<>();
                boolean success = true;

                List<PhongThi> shuffledPhong = new ArrayList<>(dsPhong);
                Collections.shuffle(shuffledPhong);
                List<CanBo> shuffledCB = new ArrayList<>(tatCaCanBo);
                Collections.shuffle(shuffledCB);

                for (PhongThi phong : shuffledPhong) {
                    Set<String> cbLienTruoc = phongCbCaTruoc.getOrDefault(
                            phong.getMaPhong(), Collections.emptySet());

                    String gt1 = timGiamThi(shuffledCB, null, phong.getMaPhong(),
                            cbLienTruoc, Collections.emptySet(), daDungTrongCa,
                            capDaTungCungPhong, cbPhongCa1);
                    if (gt1 == null) { success = false; break; }
                    daDungTrongCa.add(gt1);

                    String gt2 = timGiamThi(shuffledCB, gt1, phong.getMaPhong(),
                            cbLienTruoc, Collections.singleton(gt1), daDungTrongCa,
                            capDaTungCungPhong, cbPhongCa1);
                    if (gt2 == null) { success = false; break; }
                    daDungTrongCa.add(gt2);

                    CanBo cb1 = timCanBoTheoMa(tatCaCanBo, gt1);
                    CanBo cb2 = timCanBoTheoMa(tatCaCanBo, gt2);
                    caResult.add(new PhanCong(cb1, phong, 1, ca));
                    caResult.add(new PhanCong(cb2, phong, 2, ca));

                    Set<String> cap = new HashSet<>();
                    cap.add(gt1); cap.add(gt2);
                    caPhongCB.put(phong.getMaPhong(), cap);
                }

                if (success && caResult.size() == 2 * n) {
                    ketQua.addAll(caResult);
                    for (Set<String> cap : caPhongCB.values()) {
                        List<String> list = new ArrayList<>(cap);
                        if (list.size() == 2)
                            capDaTungCungPhong.add(taoKeyCap(list.get(0), list.get(1)));
                    }
                    phongCbCaTruoc.clear();
                    phongCbCaTruoc.putAll(caPhongCB);
                    assigned = true;
                    break;
                }
            }

            if (!assigned)
                throw new RuntimeException("Khong the phan cong ca " + ca + " sau " + MAX_RETRIES
                        + " lan thu. Co the so giam thi khong du cho " + soCa + " ca voi rang buoc.");
        }

        return ketQua;
    }

    private String timGiamThi(List<CanBo> dsCB, String truGiamThi,
                               String maPhong,
                               Set<String> cbLienTruoc,
                               Set<String> truTrongCa,
                               Set<String> daDungTrongCa,
                               Set<String> capDaTungCungPhong,
                               Map<String, Set<String>> cbPhongCa1) {
        for (CanBo cb : dsCB) {
            String ma = cb.getMaCB();
            if (truGiamThi != null && ma.equals(truGiamThi)) continue;
            if (daDungTrongCa.contains(ma)) continue;
            if (cbLienTruoc.contains(ma)) continue;
            if (cbPhongCa1.getOrDefault(ma, Collections.emptySet()).contains(maPhong)) continue;
            if (truGiamThi != null && capDaTungCungPhong.contains(taoKeyCap(truGiamThi, ma))) continue;
            return ma;
        }
        return null;
    }

    private String taoKeyCap(String a, String b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    private CanBo timCanBoTheoMa(List<CanBo> ds, String ma) {
        for (CanBo cb : ds) if (cb.getMaCB().equals(ma)) return cb;
        return null;
    }

    // =========================================================================
    // PHAN CONG GIAM SAT HANH LANG
    //
    // De bai: "So giam thi con thua la lam can bo giam sat hanh lang
    //          (so can bo giam sat hanh lang duoc chia deu cho tat ca cac phong thi)"
    //   => ALL m - 2n nguoi du la giam sat hanh lang.
    //   => Cac PHONG THI duoc chia deu cho ho:
    //      soDu <= n: moi nguoi phu trach floor(n/soDu) hoac ceil(n/soDu) phong.
    //      soDu >  n: moi phong co 1-2 giam sat, moi nguoi phu trach dung 1 phong.
    // =========================================================================
    public List<GiamSat> phanCongGiamSatHanhLang(List<CanBo> dsCanBo, List<PhongThi> dsPhong) {
        List<GiamSat> ketQua = new ArrayList<>();
        int n = dsPhong.size();
        int m = dsCanBo.size();
        int soDu = m - 2 * n;

        if (soDu <= 0) return ketQua;

        List<CanBo> sourceList = (shuffledCanBoSauCa1 != null) ? shuffledCanBoSauCa1 : dsCanBo;
        List<CanBo> canBoDu = new ArrayList<>(sourceList.subList(2 * n, m));

        if (soDu <= n) {
            // Binh thuong: it giam sat hon phong => moi nguoi co >= 1 phong
            int soPhongMin = n / soDu;
            int soNguoiNhieuHon = n % soDu;
            int chiSoPhong = 0;
            for (int i = 0; i < canBoDu.size(); i++) {
                int soPhong = soPhongMin + (i < soNguoiNhieuHon ? 1 : 0);
                List<PhongThi> phongPhuTrach = new ArrayList<>();
                for (int j = 0; j < soPhong && chiSoPhong < n; j++)
                    phongPhuTrach.add(dsPhong.get(chiSoPhong++));
                ketQua.add(new GiamSat(canBoDu.get(i), phongPhuTrach));
            }
        } else {
            // Giam sat > phong: moi phong co 1-2 giam sat, moi nguoi 1 phong
            int gsPerPhong    = soDu / n;
            int phongNhieuHon = soDu % n;
            int chiSoGS = 0;
            for (int i = 0; i < n && chiSoGS < soDu; i++) {
                int soGsPhongNay = gsPerPhong + (i < phongNhieuHon ? 1 : 0);
                List<PhongThi> phongNay = Collections.singletonList(dsPhong.get(i));
                for (int j = 0; j < soGsPhongNay && chiSoGS < soDu; j++)
                    ketQua.add(new GiamSat(canBoDu.get(chiSoGS++), new ArrayList<>(phongNay)));
            }
        }

        return ketQua;
    }
}
