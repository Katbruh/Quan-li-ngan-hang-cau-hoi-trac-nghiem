package danhsach;

import java.io.*;
import java.util.Arrays;
import mohinh.*;
import rangbuoc.IDanhSach;
import tienich.*;

public class DanhSachNguoiDung implements IDanhSach {
    private NguoiDung[] ds;
    private int soLuong;

    public DanhSachNguoiDung() {
        this.ds = new NguoiDung[0];
        this.soLuong = 0;
    }

    public DanhSachNguoiDung(DanhSachNguoiDung x) {
        this.soLuong = x.soLuong;
        this.ds = new NguoiDung[x.soLuong];
        for (int i = 0; i < x.soLuong; i++) {
            this.ds[i] = x.ds[i].saoChep();
        }
    }

    // sao chep ra 1 danh sach moi
    @Override
    public IDanhSach saoChep() { return new DanhSachNguoiDung(this); }

    // doc so luong cua danh sach
    @Override
    public int getSoLuong() { return soLuong; }

    // ======================================================
    // ghi du lieu danh sach xuong file
    @Override
    public void xuatDanhSachRaFile() throws IOException {
        DataOutputStream dos = new DataOutputStream(new FileOutputStream(LuuTru.FILEDSND));
        dos.writeInt(soLuong);
        for (int i = 0; i < soLuong; i++) {
            dos.writeInt(ds[i] instanceof SinhVien ? 1 : 2);
            ds[i].ghiFile(dos);
        }
        dos.close();
    }

    // doc du lieu danh sach vao chuong trinh
    @Override
    public void nhapDanhSachTuFile() throws IOException {
        DataInputStream dis = new DataInputStream(new FileInputStream(LuuTru.FILEDSND));
        soLuong = dis.readInt();
        ds = new NguoiDung[soLuong];
        for (int i = 0; i < soLuong; i++) {
            int loai = dis.readInt();
            if (loai != 1 && loai != 2) throw new IOException("Loai nguoi dung khong hop le: " + loai);
            ds[i] = (loai == 1) ? new SinhVien() : new GiangVien();
            ds[i].docFile(dis);
        }
        dis.close();
    }

    // ======================================================
    // phuong thuc noi bo, dung de tao chuoi xu ly cho gon, dau vao phai duoc kiem tra truoc
    // tim vi tri nguoi dung
    private int timViTri(String ma) {
        if (ma == null) return -1;
        String key = ma.trim();
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getMa().equalsIgnoreCase(key)) return i;
        }
        return -1;
    }

    // them, xoa 1 nguoi dung
    private void them(NguoiDung nd) {
        if (nd == null) return;
        ds = Arrays.copyOf(ds, soLuong + 1);
        ds[soLuong++] = nd.saoChep();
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
    public boolean kiemTraMa(String ma) { return timViTri(ma) != -1; }

    // tra ra ban sao cua nguoi dung
    public NguoiDung timKiemMa(String ma) {
        int vt = timViTri(ma);
        return vt == -1 ? null : ds[vt].saoChep();
    }

    // tim danh sach nguoi dung chua tu khoa trong ho ten
    public DanhSachNguoiDung timKiemTen(String tuKhoa) {
        DanhSachNguoiDung dsTam = new DanhSachNguoiDung();
        if (tuKhoa == null) return dsTam;
        String key = tuKhoa.trim().toLowerCase();
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getHoTen().toLowerCase().contains(key)) dsTam.them(ds[i]);
        }
        return dsTam;
    }

    // lay ban sao nguoi dung theo vi tri trong danh sach
    public NguoiDung docPhanTu(int i) {
        return (i < 0 || i >= soLuong) ? null : ds[i].saoChep();
    }

    // kiem tra ten dang nhap, mat khau va tra ra ban sao nguoi dung
    public NguoiDung dangNhap(String user, String pass) {
        for (int i = 0; i < soLuong; i++) {
            if (ds[i].getTenDangNhap().equals(user) && ds[i].getMatKhau().equals(pass)) {
                return ds[i].saoChep();
            }
        }
        return null;
    }

    // tao ma nguoi dung moi tang dan theo loai
    public String taoMaMoi(int loai) {
        String prefix = loai == 1 ? "SV" : "GV";
        int max = 0;
        for (int i = 0; i < soLuong; i++) {
            String ma = ds[i].getMa();
            if (ma.startsWith(prefix)) {
                try {
                    int so = Integer.parseInt(ma.substring(prefix.length()));
                    if (so > max) max = so;
                } catch (NumberFormatException e) {}
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    // them ban sao cua nguoi dung ben ngoai vao danh sach
    public void themVaoDanhSach(NguoiDung nd) { them(nd); }

    // ------------------------------------
    // cac phuong thuc giao dien
    @Override
    public void nhapTimKiem() {
        System.out.println("1. Tim theo ma nguoi dung\n2. Tim theo ho ten");
        int chon = NhapChuan.docSoNguyenTrongKhoang("Chon", 1, 2);
        DanhSachNguoiDung dsTam;
        if (chon == 1) {
            NguoiDung nd = timKiemMa(NhapChuan.docChuoiKhongRong("Nhap ma nguoi dung"));
            if (nd == null) { System.out.println("Khong tim thay nguoi dung!"); return; }
            dsTam = new DanhSachNguoiDung();
            dsTam.them(nd);
        } else {
            dsTam = timKiemTen(NhapChuan.docChuoiKhongRong("Nhap ho ten can tim"));
            if (dsTam.getSoLuong() == 0) { System.out.println("Khong tim thay nguoi dung!"); return; }
        }
        dsTam.xuatDanhSach();
    }

    // them, sua, xoa tu ban phim
    @Override
    public void nhapThem() {
        int loai = NhapChuan.docSoNguyenTrongKhoang("Loai nguoi dung (1: Sinh vien, 2: Giang vien)", 1, 2);
        String ma = taoMaMoi(loai);
        if (loai == 1) {
            SinhVien sv = new SinhVien();
            sv.nhap();
            sv.setMaSV(ma);
            sv.setTenDangNhap(ma);
            sv.setMatKhau("123456");
            them(sv);
        } else {
            GiangVien gv = new GiangVien();
            gv.nhap();
            gv.setMaGV(ma);
            gv.setTenDangNhap(ma);
            gv.setMatKhau("123456");
            them(gv);
        }
        System.out.println("Da them nguoi dung: " + ma + " (mat khau mac dinh: 123456)");
    }

    @Override
    public void nhapSua() {
        do {
            String ma = NhapChuan.docChuoi("Nhap ma nguoi dung can sua (Enter de huy)");
            if (ma.isEmpty()) break;
            int vt = timViTri(ma);
            if (vt == -1) { System.out.println("Khong tim thay nguoi dung!"); }
            else {
                ds[vt].nhap();
                System.out.println("Da cap nhat nguoi dung!");
            }
        } while (NhapChuan.docYesNo("Co tiep tuc khong", false));
    }

    @Override
    public void nhapXoa() {
        do {
            String maNhap = NhapChuan.docChuoi("Nhap ma nguoi dung can xoa (Enter de huy)");
            if (maNhap.isEmpty()) break;
            int vt = timViTri(maNhap);
            if (vt == -1) { System.out.println("Khong tim thay nguoi dung!"); }
            else {
                String ma = ds[vt].getMa();
                // chan xoa neu GV hoac SV da co du lieu lien quan
                if (ds[vt] instanceof GiangVien && (QuanLyDanhSach.DS_CAUHOI.kiemTraTonTaiGiangVien(ma)
                        || QuanLyDanhSach.DS_DETHI.kiemTraTonTaiGiangVien(ma))) {
                    System.out.println("Khong the xoa! Giang vien dang co cau hoi hoac de thi.");
                } else if (ds[vt] instanceof SinhVien && QuanLyDanhSach.DS_KETQUA.kiemTraTonTaiSinhVien(ma)) {
                    System.out.println("Khong the xoa! Sinh vien da co ket qua thi.");
                } else {
                    xoa(vt);
                    System.out.println("Da xoa nguoi dung!");
                }
            }
        } while (NhapChuan.docYesNo("Co tiep tuc khong", false));
    }

    // xuat danh sach voi cac dong du lieu duoc format bang
    @Override
    public void xuatDanhSach() {
        String[][] bang = new String[soLuong + 1][5];
        bang[0] = new String[]{"Ma ND", "Ho ten", "Ten dang nhap", "Vai tro", "Lop / Mon"};
        for (int i = 0; i < soLuong; i++) bang[i + 1] = ds[i].xuat();
        FormatBang.inBangDuLieu("DANH SACH NGUOI DUNG", bang);
        System.out.println("So luong: " + soLuong);
    }
}
