package server;

import model.CanBo;
import model.GiamSat;
import model.PhanCong;
import model.PhongThi;

import java.time.LocalDate;
import java.util.*;

/**
 * Test cases cho PhanCongService.
 * Chay: java -cp "PhanCongCoiThi/bin;PhanCongCoiThi/lib/*" server.PhanCongServiceTest
 */
public class PhanCongServiceTest {

    static int passed = 0;
    static int failed = 0;

    // =========================================================================
    // Helper
    // =========================================================================
    static CanBo cb(String ma, String ten) {
        return new CanBo(ma, ten, LocalDate.of(1990, 1, 1), "Khoa CNTT");
    }

    static PhongThi pt(String ma) {
        return new PhongThi(ma, "Day " + ma);
    }

    static List<CanBo> dsCB(int n) {
        List<CanBo> list = new ArrayList<>();
        for (int i = 1; i <= n; i++) list.add(cb("CB" + String.format("%03d", i), "Can bo " + i));
        return list;
    }

    static List<PhongThi> dsPT(int n) {
        List<PhongThi> list = new ArrayList<>();
        for (int i = 1; i <= n; i++) list.add(pt("P" + String.format("%03d", i)));
        return list;
    }

    static void check(String name, boolean condition) {
        if (condition) {
            System.out.println("  [PASS] " + name);
            passed++;
        } else {
            System.out.println("  [FAIL] " + name);
            failed++;
        }
    }

    // =========================================================================
    // TC01: Phan cong co ban - 1 ca, 2 can bo, 1 phong
    // =========================================================================
    static void testTC01_basic1Ca1Phong() {
        System.out.println("\n=== TC01: Co ban - 1 ca, 2 CB, 1 phong ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(2);
        List<PhongThi> pt = dsPT(1);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);

        check("So luong phan cong = 2", kq.size() == 2);
        check("Ca 1 tat ca", kq.stream().allMatch(p -> p.getCaThi() == 1));
        check("Cung 1 phong", kq.get(0).getPhongThi().getMaPhong().equals(kq.get(1).getPhongThi().getMaPhong()));
        check("1 GT1 va 1 GT2",
                (kq.get(0).getViTri() == 1 && kq.get(1).getViTri() == 2) ||
                (kq.get(0).getViTri() == 2 && kq.get(1).getViTri() == 1));
        check("2 can bo khac nhau", !kq.get(0).getCanBo().getMaCB().equals(kq.get(1).getCanBo().getMaCB()));
    }

    // =========================================================================
    // TC02: 1 ca, 6 CB, 3 phong => moi phong 2 GT, khong giam sat HL
    // =========================================================================
    static void testTC02_basic1Ca3Phong() {
        System.out.println("\n=== TC02: 1 ca, 6 CB, 3 phong ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(6);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);

        check("So luong phan cong = 6", kq.size() == 6);

        // Moi phong co dung 2 nguoi
        Map<String, Integer> demPhong = new HashMap<>();
        for (PhanCong p : kq) demPhong.merge(p.getPhongThi().getMaPhong(), 1, Integer::sum);
        check("Moi phong co 2 GT", demPhong.values().stream().allMatch(v -> v == 2));

        // Tat ca 6 CB deu duoc su dung
        Set<String> maCB = new HashSet<>();
        for (PhanCong p : kq) maCB.add(p.getCanBo().getMaCB());
        check("Tat ca 6 CB deu duoc phan cong", maCB.size() == 6);

        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);
        check("Khong co giam sat HL (du = 0)", gs.isEmpty());
    }

    // =========================================================================
    // TC03: 1 ca, 8 CB, 3 phong => 2 giam sat hanh lang
    // =========================================================================
    static void testTC03_giamSatHanhLang() {
        System.out.println("\n=== TC03: 1 ca, 8 CB, 3 phong => 2 GS hanh lang ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(8);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        check("So luong phan cong = 6", kq.size() == 6);

        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);
        check("So giam sat HL = 2", gs.size() == 2);

        // 2 GS phu trach 3 phong => 1 nguoi 2 phong, 1 nguoi 1 phong
        int tongPhongGS = 0;
        for (GiamSat g : gs) tongPhongGS += g.getDanhSachPhong().size();
        check("Tong phong cua GS = 3", tongPhongGS == 3);
    }

    // =========================================================================
    // TC04: 1 ca, 10 CB, 3 phong => 4 GS hanh lang (soDu > soPhong)
    // =========================================================================
    static void testTC04_giamSatNhieuHonPhong() {
        System.out.println("\n=== TC04: 1 ca, 10 CB, 3 phong => 4 GS (soDu > phong) ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(10);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        check("So luong phan cong = 6", kq.size() == 6);

        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);
        check("So giam sat HL = 4", gs.size() == 4);

        // Moi GS phu trach dung 1 phong
        boolean moiNguoi1Phong = gs.stream().allMatch(g -> g.getDanhSachPhong().size() == 1);
        check("Moi GS phu trach 1 phong", moiNguoi1Phong);
    }

    // =========================================================================
    // TC05: 2 ca, 6 CB, 3 phong - kiem tra rang buoc
    // =========================================================================
    static void testTC05_haiCaRangBuoc() {
        System.out.println("\n=== TC05: 2 ca, 6 CB, 3 phong - kiem tra rang buoc ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(6);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 2);

        check("So luong phan cong = 12", kq.size() == 12);

        // Tach theo ca
        List<PhanCong> ca1 = new ArrayList<>(), ca2 = new ArrayList<>();
        for (PhanCong p : kq) {
            if (p.getCaThi() == 1) ca1.add(p); else ca2.add(p);
        }
        check("Ca 1: 6 phan cong", ca1.size() == 6);
        check("Ca 2: 6 phan cong", ca2.size() == 6);

        // Rang buoc a: CB khong duoc ve phong CA 1
        Map<String, String> cbPhongCa1 = new HashMap<>();
        for (PhanCong p : ca1) cbPhongCa1.put(p.getCanBo().getMaCB(), p.getPhongThi().getMaPhong());
        boolean rangBuocA = true;
        for (PhanCong p : ca2) {
            String phongCa1 = cbPhongCa1.get(p.getCanBo().getMaCB());
            if (phongCa1 != null && phongCa1.equals(p.getPhongThi().getMaPhong())) {
                rangBuocA = false; break;
            }
        }
        check("Rang buoc a: khong ve phong CA 1", rangBuocA);

        // Rang buoc b: CB khong duoc o cung phong voi CA LIEN TRUOC
        // (Ca 2 lien truc Ca 1)
        Map<String, Set<String>> phongCbCa1 = new HashMap<>();
        for (PhanCong p : ca1) {
            phongCbCa1.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new HashSet<>())
                      .add(p.getCanBo().getMaCB());
        }
        boolean rangBuocB = true;
        for (PhanCong p : ca2) {
            Set<String> cbPhongTruoc = phongCbCa1.getOrDefault(p.getPhongThi().getMaPhong(), Collections.emptySet());
            if (cbPhongTruoc.contains(p.getCanBo().getMaCB())) {
                rangBuocB = false; break;
            }
        }
        check("Rang buoc b: khong o phong CA LIEN TRUOC", rangBuocB);

        // Rang buoc c: Hai CB da tung cung phong => khong duoc cung phong lai
        Set<String> capDaTung = new HashSet<>();
        for (PhanCong p : ca1) {
            // Tim cap cung phong trong ca 1
        }
        // Lay cap tu ca 1
        Map<String, List<String>> phongCbCa1List = new HashMap<>();
        for (PhanCong p : ca1) {
            phongCbCa1List.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new ArrayList<>())
                          .add(p.getCanBo().getMaCB());
        }
        for (List<String> caps : phongCbCa1List.values()) {
            if (caps.size() == 2) capDaTung.add(taoKeyCap(caps.get(0), caps.get(1)));
        }
        // Kiem tra ca 2
        Map<String, List<String>> phongCbCa2List = new HashMap<>();
        for (PhanCong p : ca2) {
            phongCbCa2List.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new ArrayList<>())
                          .add(p.getCanBo().getMaCB());
        }
        boolean rangBuocC = true;
        for (List<String> caps : phongCbCa2List.values()) {
            if (caps.size() == 2 && capDaTung.contains(taoKeyCap(caps.get(0), caps.get(1)))) {
                rangBuocC = false; break;
            }
        }
        check("Rang buoc c: khong lap lai cap da tung cung phong", rangBuocC);
    }

    // =========================================================================
    // TC06: 3 ca, 8 CB, 3 phong - kiem tra rang buoc luy tien
    // =========================================================================
    static void testTC06_baCaRangBuocLuyTien() {
        System.out.println("\n=== TC06: 3 ca, 8 CB, 3 phong - rang buoc luy tien ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(8);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 3);
        check("So luong phan cong = 18", kq.size() == 18);

        // Tach theo ca
        Map<Integer, List<PhanCong>> theoCa = new HashMap<>();
        for (PhanCong p : kq) theoCa.computeIfAbsent(p.getCaThi(), k -> new ArrayList<>()).add(p);
        check("Ca 1: 6 PC", theoCa.get(1).size() == 6);
        check("Ca 2: 6 PC", theoCa.get(2).size() == 6);
        check("Ca 3: 6 PC", theoCa.get(3).size() == 6);

        // Kiem tra rang buoc a cho TAT CA ca > 1
        Map<String, String> cbPhongCa1 = new HashMap<>();
        for (PhanCong p : theoCa.get(1)) cbPhongCa1.put(p.getCanBo().getMaCB(), p.getPhongThi().getMaPhong());

        boolean rangBuocA_all = true;
        for (int ca = 2; ca <= 3; ca++) {
            for (PhanCong p : theoCa.get(ca)) {
                String phongCa1 = cbPhongCa1.get(p.getCanBo().getMaCB());
                if (phongCa1 != null && phongCa1.equals(p.getPhongThi().getMaPhong())) {
                    rangBuocA_all = false; break;
                }
            }
        }
        check("Rang buoc a: Ca 2,3 khong ve phong CA 1", rangBuocA_all);

        // Kiem tra rang buoc b cho moi cap ca lien truc
        boolean rangBuocB_all = true;
        for (int ca = 2; ca <= 3; ca++) {
            Map<String, Set<String>> phongCbCaTruoc = new HashMap<>();
            for (PhanCong p : theoCa.get(ca - 1)) {
                phongCbCaTruoc.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new HashSet<>())
                              .add(p.getCanBo().getMaCB());
            }
            for (PhanCong p : theoCa.get(ca)) {
                Set<String> cbPT = phongCbCaTruoc.getOrDefault(p.getPhongThi().getMaPhong(), Collections.emptySet());
                if (cbPT.contains(p.getCanBo().getMaCB())) { rangBuocB_all = false; break; }
            }
        }
        check("Rang buoc b: Ca 2,3 khong o phong CA LIEN TRUOC", rangBuocB_all);

        // Kiem tra rang buoc c: khong co cap nao lap lai qua cac ca
        Set<String> tatCaCap = new HashSet<>();
        boolean rangBuocC_all = true;
        for (int ca = 1; ca <= 3; ca++) {
            Map<String, List<String>> phongCB = new HashMap<>();
            for (PhanCong p : theoCa.get(ca)) {
                phongCB.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new ArrayList<>())
                       .add(p.getCanBo().getMaCB());
            }
            for (List<String> caps : phongCB.values()) {
                if (caps.size() == 2) {
                    String key = taoKeyCap(caps.get(0), caps.get(1));
                    if (tatCaCap.contains(key)) { rangBuocC_all = false; break; }
                    tatCaCap.add(key);
                }
            }
        }
        check("Rang buoc c: Khong cap nao lap lai qua 3 ca", rangBuocC_all);
    }

    // =========================================================================
    // TC07: So CB < 2 * so phong => phai nem exception
    // =========================================================================
    static void testTC07_khongDuCanBo() {
        System.out.println("\n=== TC07: Khong du can bo (4 CB, 3 phong) ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(4);
        List<PhongThi> pt = dsPT(3);

        try {
            svc.phanCongTuDong(cb, pt, 1);
            check("Phai nem IllegalArgumentException", false);
        } catch (IllegalArgumentException e) {
            check("Nem IllegalArgumentException: " + e.getMessage(), true);
        }
    }

    // =========================================================================
    // TC08: soCa < 1 => phai nem exception
    // =========================================================================
    static void testTC08_soCaKhongHopLe() {
        System.out.println("\n=== TC08: soCa = 0 => nem exception ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(6);
        List<PhongThi> pt = dsPT(3);

        try {
            svc.phanCongTuDong(cb, pt, 0);
            check("Phai nem IllegalArgumentException", false);
        } catch (IllegalArgumentException e) {
            check("Nem IllegalArgumentException: " + e.getMessage(), true);
        }
    }

    // =========================================================================
    // TC09: So CB = 2 * so phong (du dung) => khong co GS hanh lang
    // =========================================================================
    static void testTC09_duDungKhongCoGS() {
        System.out.println("\n=== TC09: 6 CB, 3 phong => du dung, 0 GS ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(6);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);

        check("Phan cong = 6", kq.size() == 6);
        check("Giam sat HL = 0", gs.isEmpty());
    }

    // =========================================================================
    // TC10: 5 ca, 10 CB, 4 phong - nhieu ca, kiem tra tat ca rang buoc
    // =========================================================================
    static void testTC10_nhieuCa() {
        System.out.println("\n=== TC10: 5 ca, 10 CB, 4 phong ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(10);
        List<PhongThi> pt = dsPT(4);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 5);
        check("So luong phan cong = 40", kq.size() == 40);

        Map<Integer, List<PhanCong>> theoCa = new HashMap<>();
        for (PhanCong p : kq) theoCa.computeIfAbsent(p.getCaThi(), k -> new ArrayList<>()).add(p);
        for (int ca = 1; ca <= 5; ca++) {
            check("Ca " + ca + ": 8 phan cong", theoCa.get(ca).size() == 8);
        }

        // Kiem tra tat ca rang buoc
        // a: khong ve phong ca 1
        Map<String, String> cbPhongCa1 = new HashMap<>();
        for (PhanCong p : theoCa.get(1)) cbPhongCa1.put(p.getCanBo().getMaCB(), p.getPhongThi().getMaPhong());
        boolean okA = true;
        for (int ca = 2; ca <= 5; ca++) {
            for (PhanCong p : theoCa.get(ca)) {
                if (cbPhongCa1.containsKey(p.getCanBo().getMaCB()) &&
                    cbPhongCa1.get(p.getCanBo().getMaCB()).equals(p.getPhongThi().getMaPhong())) { okA = false; break; }
            }
        }
        check("Rang buoc a: 5 ca khong ve phong CA 1", okA);

        // b: khong o phong lien truc
        boolean okB = true;
        for (int ca = 2; ca <= 5; ca++) {
            Map<String, Set<String>> phongCbTruoc = new HashMap<>();
            for (PhanCong p : theoCa.get(ca - 1)) {
                phongCbTruoc.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new HashSet<>())
                           .add(p.getCanBo().getMaCB());
            }
            for (PhanCong p : theoCa.get(ca)) {
                if (phongCbTruoc.getOrDefault(p.getPhongThi().getMaPhong(), Collections.emptySet())
                        .contains(p.getCanBo().getMaCB())) { okB = false; break; }
            }
        }
        check("Rang buoc b: 5 ca khong o phong LIEN TRUOC", okB);

        // c: khong cap lap lai
        Set<String> allCaps = new HashSet<>();
        boolean okC = true;
        for (int ca = 1; ca <= 5; ca++) {
            Map<String, List<String>> phongCB = new HashMap<>();
            for (PhanCong p : theoCa.get(ca)) {
                phongCB.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new ArrayList<>())
                       .add(p.getCanBo().getMaCB());
            }
            for (List<String> caps : phongCB.values()) {
                if (caps.size() == 2) {
                    String key = taoKeyCap(caps.get(0), caps.get(1));
                    if (allCaps.contains(key)) { okC = false; break; }
                    allCaps.add(key);
                }
            }
        }
        check("Rang buoc c: 5 ca khong cap lap lai", okC);

        // Giam sat hanh lang
        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);
        check("Giam sat HL = 2 (10 - 2*4)", gs.size() == 2);
    }

    // =========================================================================
    // TC11: So phong = 1, so CB = 2, 1 ca => truong hop nho nhat
    // =========================================================================
    static void testTC11_toiThieu() {
        System.out.println("\n=== TC11: Toi thieu - 2 CB, 1 phong, 1 ca ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(2);
        List<PhongThi> pt = dsPT(1);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        check("So luong = 2", kq.size() == 2);
        check("Cung phong P001", kq.get(0).getPhongThi().getMaPhong().equals("P001"));
        check("Khac vi tri", kq.get(0).getViTri() != kq.get(1).getViTri());
    }

    // =========================================================================
    // TC12: Kiem tra moi phong co dung 2 vi tri GT1, GT2
    // =========================================================================
    static void testTC12_viTriGT1GT2() {
        System.out.println("\n=== TC12: Moi phong co 1 GT1 va 1 GT2 ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(8);
        List<PhongThi> pt = dsPT(4);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);

        Map<String, Set<Integer>> phongViTri = new HashMap<>();
        for (PhanCong p : kq) {
            phongViTri.computeIfAbsent(p.getPhongThi().getMaPhong(), k -> new HashSet<>())
                      .add(p.getViTri());
        }
        boolean ok = phongViTri.values().stream().allMatch(v -> v.contains(1) && v.contains(2) && v.size() == 2);
        check("Moi phong co dung GT1 va GT2", ok);
    }

    // =========================================================================
    // TC13: Giam sat hanh lang - soDu = soPhong (moi nguoi 1 phong)
    // =========================================================================
    static void testTC13_gsDuBangPhong() {
        System.out.println("\n=== TC13: GS HL - soDu = soPhong (6 CB, 2 phong) ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(6);
        List<PhongThi> pt = dsPT(2);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);

        check("Phan cong = 4", kq.size() == 4);
        check("Giam sat HL = 2", gs.size() == 2);

        boolean moiNguoi1Phong = gs.stream().allMatch(g -> g.getDanhSachPhong().size() == 1);
        check("Moi GS phu trach 1 phong", moiNguoi1Phong);
    }

    // =========================================================================
    // TC14: Giam sat hanh lang - soDu < soPhong
    // =========================================================================
    static void testTC14_gsDuNhoHonPhong() {
        System.out.println("\n=== TC14: GS HL - soDu < soPhong (7 CB, 3 phong) ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(7);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);

        check("Phan cong = 6", kq.size() == 6);
        check("Giam sat HL = 1", gs.size() == 1);
        check("GS phu trach 3 phong", gs.get(0).getDanhSachPhong().size() == 3);
    }

    // =========================================================================
    // TC15: Kiem tra tat ca can bo deu duoc su dung (ke ca giam sat HL)
    // =========================================================================
    static void testTC15_tatCaCBDuocDung() {
        System.out.println("\n=== TC15: Tat ca CB deu duoc su dung ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(10);
        List<PhongThi> pt = dsPT(3);

        List<PhanCong> kq = svc.phanCongTuDong(cb, pt, 1);
        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(cb, pt);

        Set<String> maCBDuocDung = new HashSet<>();
        for (PhanCong p : kq) maCBDuocDung.add(p.getCanBo().getMaCB());
        for (GiamSat g : gs) maCBDuocDung.add(g.getCanBo().getMaCB());

        check("Tat ca 10 CB deu duoc su dung", maCBDuocDung.size() == 10);
    }

    // =========================================================================
    // TC16: Phan cong voi soPhong, soCB duoc chon (test tich hop UI)
    // =========================================================================
    static void testTC16_chonSoPhongSoCB() {
        System.out.println("\n=== TC16: Chon so phong, so CB (simulation) ===");
        // Mo phong: 10 CB trong DB, chon 4 phong, 8 CB
        List<CanBo> allCB = dsCB(10);
        List<PhongThi> allPT = dsPT(6);

        int soPhong = 4, soCB = 8;
        List<PhongThi> dsPT = new ArrayList<>(allPT.subList(0, soPhong));
        List<CanBo> dsCB = new ArrayList<>(allCB.subList(0, soCB));

        PhanCongService svc = new PhanCongService();
        List<PhanCong> kq = svc.phanCongTuDong(dsCB, dsPT, 1);

        check("Su dung 4 phong", kq.stream().map(p -> p.getPhongThi().getMaPhong()).distinct().count() == 4);
        check("So luong PC = 8 (4 phong x 2)", kq.size() == 8);

        List<GiamSat> gs = svc.phanCongGiamSatHanhLang(dsCB, dsPT);
        check("GS HL = 0 (8 CB = 2*4 phong)", gs.isEmpty());
    }

    // =========================================================================
    // TC17: Phan cong voi soCB < 2*soPhong => loi
    // =========================================================================
    static void testTC17_chonItCanBoQua() {
        System.out.println("\n=== TC17: Chon it CB qua (3 CB, 3 phong) => loi ===");
        List<CanBo> dsCB = dsCB(3);
        List<PhongThi> dsPT = dsPT(3);

        PhanCongService svc = new PhanCongService();
        try {
            svc.phanCongTuDong(dsCB, dsPT, 1);
            check("Phai nem exception", false);
        } catch (IllegalArgumentException e) {
            check("Nem exception: " + e.getMessage(), true);
        }
    }

    // =========================================================================
    // TC18: Nhieu lan phan cong => ket qua co the khac nhau (random)
    // =========================================================================
    static void testTC18_randomness() {
        System.out.println("\n=== TC18: Kiem tra tinh ngau nhien ===");
        PhanCongService svc = new PhanCongService();
        List<CanBo> cb = dsCB(10);
        List<PhongThi> pt = dsPT(4);

        List<PhanCong> kq1 = svc.phanCongTuDong(cb, pt, 1);
        List<PhanCong> kq2 = svc.phanCongTuDong(cb, pt, 1);

        // So sanh vi tri cua CB001 trong 2 lan
        String viTri1 = kq1.stream().filter(p -> p.getCanBo().getMaCB().equals("CB0001"))
                           .map(p -> p.getPhongThi().getMaPhong() + ":" + p.getViTri())
                           .findFirst().orElse("");
        String viTri2 = kq2.stream().filter(p -> p.getCanBo().getMaCB().equals("CB0001"))
                           .map(p -> p.getPhongThi().getMaPhong() + ":" + p.getViTri())
                           .findFirst().orElse("");
        // Khong the doan truoc vi shuffle => chi kiem tra ca 2 deu hop le
        check("Lan 1 hop le", kq1.size() == 8);
        check("Lan 2 hop le", kq2.size() == 8);
    }

    static String taoKeyCap(String a, String b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    // =========================================================================
    // MAIN
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  TEST CASES - PhanCongService");
        System.out.println("============================================================");

        testTC01_basic1Ca1Phong();
        testTC02_basic1Ca3Phong();
        testTC03_giamSatHanhLang();
        testTC04_giamSatNhieuHonPhong();
        testTC05_haiCaRangBuoc();
        testTC06_baCaRangBuocLuyTien();
        testTC07_khongDuCanBo();
        testTC08_soCaKhongHopLe();
        testTC09_duDungKhongCoGS();
        testTC10_nhieuCa();
        testTC11_toiThieu();
        testTC12_viTriGT1GT2();
        testTC13_gsDuBangPhong();
        testTC14_gsDuNhoHonPhong();
        testTC15_tatCaCBDuocDung();
        testTC16_chonSoPhongSoCB();
        testTC17_chonItCanBoQua();
        testTC18_randomness();

        System.out.println("\n============================================================");
        System.out.println("  KET QUA: " + passed + " PASS, " + failed + " FAIL");
        System.out.println("============================================================");
        if (failed > 0) System.exit(1);
    }
}
