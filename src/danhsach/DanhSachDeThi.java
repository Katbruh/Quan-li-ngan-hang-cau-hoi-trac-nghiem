package danhsach;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import mohinh.DeThi;
import mohinh.GiangVien;
import rangbuoc.IDanhSach;
import tienich.FormatBang;
import tienich.LuuTru;
import tienich.NhapChuan;
import tienich.QuanLyDanhSach;
import tienich.XuLyThi;

public class DanhSachDeThi implements IDanhSach {
    private DeThi[] ds;
    private int soLuong;

    public DanhSachDeThi() {
        this.ds = new DeThi[0];
        this.soLuong = 0;
    }

    public DanhSachDeThi(DanhSachDeThi x) {
        this.soLuong = x.soLuong;
        this.ds = new DeThi[x.soLuong];
        for (int i = 0; i < x.soLuong; i++) this.ds[i] = x.ds[i].saoChep();
    }

    // sao chep ra 1 danh sach moi
    @Override
    public IDanhSach saoChep() { return new DanhSachDeThi(this); }

    // doc so luong cua danh sach
    @Override
    public int getSoLuong() { return soLuong; }

    // ======================================================
    // ghi du lieu danh sach xuong file
    @Override
    public void xuatDanhSachRaFile() throws IOException {
        DataOutputStream dos = new DataOutputStream(new FileOutputStream(LuuTru.FILEDSDT));
        dos.writeInt(soLuong);
        for (int i = 0; i < soLuong; i++) ds[i].ghiFile(dos);
        dos.close();
    }

    // doc du lieu danh sach vao chuong trinh
    @Override
    public void nhapDanhSachTuFile() throws IOException {
        DataInputStream dis = new DataInputStream(new FileInputStream(LuuTru.FILEDSDT));
        soLuong = dis.readInt();
        ds = new DeThi[soLuong];
        for (int i = 0; i < soLuong; i++) {
            ds[i] = new DeThi();
            ds[i].docFile(dis);
        }
        dis.close();
    }

    // ======================================================
    // phuong thuc noi bo, dung de tao chuoi xu ly cho gon, dau vao phai duoc kiem tra truoc
    // tim vi tri de thi
    private int timViTri(String maDe) {
        if (maDe == null) return -1;
        String key = maDe.trim();
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMaDe().equalsIgnoreCase(key)) return i;
        }
        return -1;
    }

    // them, xoa 1 de thi
    private void them(DeThi dt) {
        if (dt == null) return;
        ds = Arrays.copyOf(ds, soLuong + 1);
        ds[soLuong++] = dt.saoChep();
    }

    private void xoa(int viTri) {
        for (int i = viTri; i < soLuong - 1; i++) ds[i] = ds[i + 1];
        soLuong--;
        ds[soLuong] = null;
        ds = Arrays.copyOf(ds, soLuong);
    }

    // ======================================================
    // cac phuong thuc giao tiep ra ben ngoai
    // kiem tra ma nay da ton tai trong danh sach chua, co roi thi tra ve true, chua thi false
    public boolean kiemTraMa(String maDe) { return timViTri(maDe) != -1; }

    // tra ra ban sao cua de thi
    public DeThi timKiemMa(String maDe) {
        int vt = timViTri(maDe);
        return vt == -1 ? null : ds[vt].saoChep();
    }

    // tim danh sach de thi chua tu khoa trong ten de
    public DanhSachDeThi timKiemTen(String tuKhoa) {
        DanhSachDeThi dsTam = new DanhSachDeThi();
        if (tuKhoa == null) return dsTam;
        String key = tuKhoa.trim().toLowerCase();
        for (int i = 0; i < soLuong; i++) {
            if (!QuanLyDanhSach.coQuyen(ds[i].getMaGV())) continue;
            if (ds[i].getTenDe().toLowerCase().contains(key)) dsTam.them(ds[i]);
        }
        return dsTam;
    }

    // lay ban sao de thi theo vi tri trong danh sach
    public DeThi docPhanTu(int i) { return (i < 0 || i >= soLuong) ? null : ds[i].saoChep(); }

    // kiem tra giang vien nay da tao de thi nao chua
    public boolean kiemTraTonTaiGiangVien(String maGV) {
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMaGV().equalsIgnoreCase(maGV)) return true;
        }
        return false;
    }

    // tao ma de thi moi tang dan theo tien to DT
    public String taoMaMoi() {
        int max = 0;
        for (int i = 0; i < soLuong; i++) {
            String ma = ds[i].getMaDe();
            if (ma.startsWith("DT")) {
                try {
                    int so = Integer.parseInt(ma.substring(2));
                    if (so > max) max = so;
                } catch (NumberFormatException e) {}
            }
        }
        return "DT" + String.format("%03d", max + 1);
    }

    // them ban sao cua de thi ben ngoai vao danh sach
    public void themVaoDanhSach(DeThi dt) { them(dt); }

    // ------------------------------------
    // cac phuong thuc giao dien
    @Override
    public void nhapTimKiem() {
        System.out.println("1. Tim theo ma de thi\n2. Tim theo ten de thi");
        int chon = NhapChuan.docSoNguyenTrongKhoang("Chon", 1, 2);
        DanhSachDeThi dsTam;
        if (chon == 1) {
            DeThi dt = timKiemMa(NhapChuan.docChuoiKhongRong("Nhap ma de thi"));
            if (dt == null || !QuanLyDanhSach.coQuyen(dt.getMaGV())) { System.out.println("Khong tim thay de thi!"); return; }
            dsTam = new DanhSachDeThi();
            dsTam.them(dt);
        } else {
            dsTam = timKiemTen(NhapChuan.docChuoiKhongRong("Nhap ten de thi can tim"));
            if (dsTam.getSoLuong() == 0) { System.out.println("Khong tim thay de thi!"); return; }
        }
        dsTam.xuatDanhSach();
    }

    // them, sua, xoa tu ban phim
    @Override
    public void nhapThem() {
        XuLyThi.taoDeThi();
    }

    @Override
    public void nhapSua() {
        do {
            String ma = NhapChuan.docChuoi("Nhap ma de thi can sua (Enter de huy)");
            if (ma.isEmpty()) break;
            int vt = timViTri(ma);
            if (vt == -1) { System.out.println("Khong tim thay de thi!"); }
            else if (!QuanLyDanhSach.coQuyen(ds[vt].getMaGV())) {
                System.out.println("Ban chi duoc sua de thi cua minh!");
            } else if (QuanLyDanhSach.DS_KETQUA.kiemTraTonTaiDeThi(ds[vt].getMaDe())) {
                System.out.println("Khong the sua! De thi da co sinh vien thi.");
            } else {
                // giu nguyen mon va loai neu de da co cau hoi
                String maMonCu = ds[vt].getMaMonHoc();
                int loaiCu = ds[vt].getLoaiCauHoi();
                boolean daCoCau = QuanLyDanhSach.DS_CHITIETDETHI.demTheoMa(ds[vt].getMaDe()) > 0;
                ds[vt].nhap();
                if (daCoCau) {
                    ds[vt].setMaMonHoc(maMonCu);
                    ds[vt].setLoaiCauHoi(loaiCu);
                    System.out.println("De da co cau hoi nen giu nguyen mon (" + maMonCu + ") va loai cau hoi!");
                }
                System.out.println("Da cap nhat de thi!");
            }
        } while (NhapChuan.docYesNo("Co tiep tuc khong", false));
    }

    // xoa de thi dong thoi xoa chi tiet de thi neu chua co ai thi
    @Override
    public void nhapXoa() {
        do {
            String ma = NhapChuan.docChuoi("Nhap ma de thi can xoa (Enter de huy)");
            if (ma.isEmpty()) break;
            int vt = timViTri(ma);
            if (vt == -1) { System.out.println("Khong tim thay de thi!"); }
            else if (!QuanLyDanhSach.coQuyen(ds[vt].getMaGV())) {
                System.out.println("Ban chi duoc xoa de thi cua minh!");
            } else if (QuanLyDanhSach.DS_KETQUA.kiemTraTonTaiDeThi(ds[vt].getMaDe())) {
                System.out.println("Khong the xoa! De thi da co sinh vien thi.");
            } else {
                // xoa de thi dong thoi xoa chi tiet de kem theo
                String maDe = ds[vt].getMaDe();
                xoa(vt);
                QuanLyDanhSach.DS_CHITIETDETHI.xoaTheoMa(maDe);
                System.out.println("Da xoa de thi va chi tiet kem theo!");
            }
        } while (NhapChuan.docYesNo("Co tiep tuc khong", false));
    }

    // xuat danh sach voi cac dong du lieu duoc format bang
    @Override
    public void xuatDanhSach() {
        String[][] bang = new String[1][9];
        bang[0] = new String[]{"Ma de", "Ten de", "Ma mon", "Loai", "Thoi gian", "Ngay thi", "Ky thi", "Doi tuong", "Ma GV"};
        for (int i = 0; i < soLuong; i++) {
            if (!QuanLyDanhSach.coQuyen(ds[i].getMaGV())) continue;
            bang = Arrays.copyOf(bang, bang.length + 1);
            bang[bang.length - 1] = ds[i].xuat();
        }
        FormatBang.inBangDuLieu("DANH SACH DE THI", bang);
        System.out.println("So luong: " + (bang.length - 1));
    }
}
