package danhsach;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import mohinh.KetQuaThi;
import rangbuoc.ITruyVanDanhSach;
import tienich.FormatBang;
import tienich.LuuTru;
import tienich.NhapChuan;

public class DanhSachKetQua implements ITruyVanDanhSach {
    private KetQuaThi[] ds;
    private int soLuong;

    public DanhSachKetQua() {
        this.ds = new KetQuaThi[0];
        this.soLuong = 0;
    }

    public DanhSachKetQua(DanhSachKetQua x) {
        this.soLuong = x.soLuong;
        this.ds = new KetQuaThi[x.soLuong];
        for (int i = 0; i < x.soLuong; i++) this.ds[i] = x.ds[i].saoChep();
    }

    // sao chep ra 1 danh sach moi
    @Override
    public ITruyVanDanhSach saoChep() { return new DanhSachKetQua(this); }

    // doc so luong cua danh sach
    @Override
    public int getSoLuong() { return soLuong; }

    // ======================================================
    // ghi du lieu danh sach xuong file
    @Override
    public void xuatDanhSachRaFile() throws IOException {
        new File("data").mkdirs();
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(LuuTru.FILEDSKQ))) {
            dos.writeInt(soLuong);
            for (int i = 0; i < soLuong; i++) ds[i].ghiFile(dos);
        }
    }

    // doc du lieu danh sach vao chuong trinh
    @Override
    public void nhapDanhSachTuFile() throws IOException {
        File f = new File(LuuTru.FILEDSKQ);
        if (!f.exists()) { ds = new KetQuaThi[0]; soLuong = 0; return; }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(f))) {
            int n = dis.readInt();
            ds = new KetQuaThi[n > 0 ? n : 0];
            soLuong = 0;
            for (int i = 0; i < n; i++) {
                KetQuaThi kq = new KetQuaThi();
                kq.docFile(dis);
                ds[soLuong++] = kq;
            }
        }
    }

    // ======================================================
    // phuong thuc noi bo, dung de tao chuoi xu ly cho gon, dau vao phai duoc kiem tra truoc
    // tim vi tri ket qua
    private int timViTri(String maKQ) {
        if (maKQ == null) return -1;
        String key = maKQ.trim();
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMaKQ().equalsIgnoreCase(key)) return i;
        }
        return -1;
    }

    // them 1 ket qua
    private void them(KetQuaThi kq) {
        if (kq == null) return;
        ds = Arrays.copyOf(ds, soLuong + 1);
        ds[soLuong++] = kq.saoChep();
    }

    // ======================================================
    // cac phuong thuc giao tiep ra ben ngoai
    // kiem tra ma nay da ton tai trong danh sach chua, co roi thi tra ve true, chua thi false
    public boolean kiemTraMa(String maKQ) { return timViTri(maKQ) != -1; }

    // tra ra ban sao cua ket qua
    public KetQuaThi timKiemMa(String maKQ) {
        int vt = timViTri(maKQ);
        return vt == -1 ? null : ds[vt].saoChep();
    }

    // lay ban sao ket qua theo vi tri trong danh sach
    public KetQuaThi docPhanTu(int i) { return (i < 0 || i >= soLuong) ? null : ds[i].saoChep(); }

    // tao ma ket qua moi tang dan theo tien to KQ
    public String taoMaMoi() {
        int max = 0;
        for (int i = 0; i < soLuong; i++) {
            String ma = ds[i].getMaKQ();
            if (ma.startsWith("KQ")) {
                try {
                    int so = Integer.parseInt(ma.substring(2));
                    if (so > max) max = so;
                } catch (NumberFormatException e) {}
            }
        }
        return "KQ" + String.format("%03d", max + 1);
    }

    // them ban sao cua ket qua ben ngoai vao danh sach
    public void themVaoDanhSach(KetQuaThi kq) { them(kq); }

    // kiem tra sinh vien da thi de nay hay chua
    public boolean daThi(String maSV, String maDe) {
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMaSV().equalsIgnoreCase(maSV) && ds[i].getMaDe().equalsIgnoreCase(maDe)) return true;
        }
        return false;
    }

    // kiem tra de thi da co ket qua nao hay chua
    public boolean kiemTraTonTaiDeThi(String maDe) {
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMaDe().equalsIgnoreCase(maDe)) return true;
        }
        return false;
    }

    // kiem tra sinh vien da co ket qua thi nao hay chua
    public boolean kiemTraTonTaiSinhVien(String maSV) {
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMaSV().equalsIgnoreCase(maSV)) return true;
        }
        return false;
    }

    // ------------------------------------
    // cac phuong thuc giao dien
    // ho tro tim theo ma ket qua, ma de, ma sinh vien hoac diem
    @Override
    public void nhapTimKiem() {
        int chon = NhapChuan.docSoNguyenTrongKhoang("Tim theo (1: Ma KQ, 2: Ma de, 3: Ma SV, 4: Diem)", 1, 4);
        DanhSachKetQua dsTam = new DanhSachKetQua();
        if (chon == 4) {
            String target = String.format(Locale.US, "%.2f", NhapChuan.docSoThucKhongAm("Nhap diem can tim"));
            for (int i = 0; i < soLuong; i++) {
                if (String.format(Locale.US, "%.2f", ds[i].getDiem()).equals(target)) dsTam.them(ds[i]);
            }
        } else {
            String key = NhapChuan.docChuoiKhongRong("Nhap ma can tim");
            for (int i = 0; i < soLuong; i++) {
                String giaTri = chon == 1 ? ds[i].getMaKQ() : (chon == 2 ? ds[i].getMaDe() : ds[i].getMaSV());
                if (giaTri.equalsIgnoreCase(key)) dsTam.them(ds[i]);
            }
        }
        if (dsTam.getSoLuong() == 0) System.out.println("Khong tim thay ket qua!");
        else dsTam.xuatDanhSach();
    }

    // xuat danh sach voi cac dong du lieu duoc format bang
    @Override
    public void xuatDanhSach() {
        String[][] bang = new String[soLuong + 1][7];
        bang[0] = new String[]{"Ma KQ", "Ma SV", "Ma de", "Ngay thi", "Dung/Tong", "Diem", "Thoi gian"};
        for (int i = 0; i < soLuong; i++) bang[i + 1] = ds[i].xuat();
        FormatBang.inBangDuLieu("DANH SACH KET QUA THI", bang);
        System.out.println("So luong: " + soLuong);
    }
}
