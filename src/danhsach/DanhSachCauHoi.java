package danhsach;

import java.io.*;
import java.util.Arrays;
import mohinh.*;
import rangbuoc.IDanhSach;
import tienich.*;

public class DanhSachCauHoi implements IDanhSach {
    private CauHoi[] ds;
    private int soLuong;

    public DanhSachCauHoi() {
        this.ds = new CauHoi[0];
        this.soLuong = 0;
    }

    public DanhSachCauHoi(DanhSachCauHoi x) {
        this.soLuong = x.soLuong;
        this.ds = new CauHoi[x.soLuong];
        for (int i = 0; i < x.soLuong; i++) this.ds[i] = x.ds[i].saoChep();
    }

    // sao chep ra 1 danh sach moi
    @Override
    public IDanhSach saoChep() { return new DanhSachCauHoi(this); }

    // doc so luong cua danh sach
    @Override
    public int getSoLuong() { return soLuong; }

    // ======================================================
    // ghi du lieu danh sach xuong file
    @Override
    public void xuatDanhSachRaFile() throws IOException {
        DataOutputStream dos = new DataOutputStream(new FileOutputStream(LuuTru.FILEDSCH));
        dos.writeInt(soLuong);
        for (int i = 0; i < soLuong; i++) {
            dos.writeInt(ds[i].getLoaiCauHoi());
            ds[i].ghiFile(dos);
        }
        dos.close(); //tránh tình trạng mất dữ liệu hoặc lỗi file khi tắt chương trình
    }

    //[ 250 ] [ 1 ] [ "M001" ] [ "OOP" ] ... [ 2 ] [ "N001" ] ...
    //   ^
    //đầu đọc lúc mới mở file, khi gọi dis.readInt() nó sẽ gán 4 byte tại vị trí hiện tại, sau đó di chuyển về sau 4 byte

    // doc du lieu danh sach vao chuong trinh
    @Override
    public void nhapDanhSachTuFile() throws IOException {
        DataInputStream dis = new DataInputStream(new FileInputStream(LuuTru.FILEDSCH));
        soLuong = dis.readInt();
        ds = new CauHoi[soLuong];
        for (int i = 0; i < soLuong; i++) { 
            int loai = dis.readInt();
            if (loai != 1 && loai != 2) throw new IOException("Loai cau hoi khong hop le: " + loai);
            ds[i] = (loai == 1) ? new CauHoiMotDapAn() : new CauHoiNhieuDapAn();
            ds[i].docFile(dis);
        }
        dis.close();
    }

    // ======================================================
    // phuong thuc noi bo, dung de tao chuoi xu ly cho gon, dau vao phai duoc kiem tra truoc
    // tim vi tri cau hoi
    private int timViTri(String maCauHoi) {
        if (maCauHoi == null) return -1;
        String key = maCauHoi.trim();
        for (int i = 0; i < soLuong; i++) { if (ds[i].getMaCauHoi().equalsIgnoreCase(key)) return i; }
        return -1;
    }

    // them, xoa 1 cau hoi
    private void them(CauHoi ch) {
        if (ch == null) return;
        ds = Arrays.copyOf(ds, soLuong + 1);
        ds[soLuong++] = ch.saoChep();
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
    public boolean kiemTraMa(String maCauHoi) { return timViTri(maCauHoi) != -1; }

    // tra ra ban sao cua cau hoi
    public CauHoi timKiemMa(String maCauHoi) {
        int vt = timViTri(maCauHoi);
        return vt == -1 ? null : ds[vt].saoChep();
    }

    // tim danh sach cau hoi chua tu khoa trong noi dung
    public DanhSachCauHoi timKiemNoiDung(String tuKhoa) {
        DanhSachCauHoi dsTam = new DanhSachCauHoi();
        if (tuKhoa == null) return dsTam;
        String key = tuKhoa.trim().toLowerCase();
        for (int i = 0; i < soLuong; i++) {
            if (!QuanLyDanhSach.coQuyen(ds[i].getMaGV())) continue;
            if (ds[i].getNoiDung().toLowerCase().contains(key)) dsTam.them(ds[i]);
        }
        return dsTam;
    }

    // lay ban sao cau hoi theo vi tri trong danh sach
    public CauHoi docPhanTu(int i) { return (i < 0 || i >= soLuong) ? null : ds[i].saoChep(); }

    // kiem tra giang vien nay da co cau hoi trong danh sach chua
    public boolean kiemTraTonTaiGiangVien(String maGV) {
        for (int i = 0; i < soLuong; i++) { if (ds[i].getMaGV().equalsIgnoreCase(maGV)) return true; }
        return false;
    }

    // tao ma cau hoi moi tang dan theo loai
    public String taoMaMoi(int loai) {
        String prefix = loai == 1 ? "M" : "N";
        int max = 0;
        for (int i = 0; i < soLuong; i++) {
            String ma = ds[i].getMaCauHoi();
            if (ma.startsWith(prefix)) {
                try { int so = Integer.parseInt(ma.substring(1)); if (so > max) max = so; } catch (NumberFormatException e) {}
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    // them ban sao cua cau hoi ben ngoai vao danh sach
    public void themVaoDanhSach(CauHoi ch) { them(ch); }

    public void nhap() { nhapThem(); }

    // ------------------------------------
    // cac phuong thuc giao dien
    @Override
    public void nhapTimKiem() {
        System.out.println("1. Tim theo ma cau hoi\n2. Tim theo noi dung");
        int chon = NhapChuan.docSoNguyenTrongKhoang("Chon", 1, 2);
        DanhSachCauHoi dsTam;
        if (chon == 1) {
            CauHoi ch = timKiemMa(NhapChuan.docChuoiKhongRong("Nhap ma cau hoi"));
            if (ch == null || !QuanLyDanhSach.coQuyen(ch.getMaGV())) { System.out.println("Khong tim thay cau hoi!"); return; }
            dsTam = new DanhSachCauHoi();
            dsTam.them(ch);
        } else {
            dsTam = timKiemNoiDung(NhapChuan.docChuoiKhongRong("Nhap noi dung can tim"));
            if (dsTam.getSoLuong() == 0) { System.out.println("Khong tim thay cau hoi!"); return; }
        }
        dsTam.xuatDanhSach();
        if (dsTam.getSoLuong() == 1) dsTam.docPhanTu(0).xuatChiTiet();
    }

    // them, sua, xoa tu ban phim
    @Override
    public void nhapThem() {
        int loai = NhapChuan.docSoNguyenTrongKhoang("Loai cau hoi (1: Mot DA, 2: Nhieu DA)", 1, 2);
        CauHoi ch = loai == 1 ? new CauHoiMotDapAn() : new CauHoiNhieuDapAn();
        ch.nhap(); //nhap nd cauhoi, lua chon 1, 2 ,3 ,4, dap an dung (1) hoac cac dap an dung (2)
        ch.setMaCauHoi(taoMaMoi(loai)); //tu tao ma moi theo loai cauhoi, vd: M001 (mot dap an) hoac N001 (nhieu dapan)
        // gan maGV va maMonHoc theo quyen dang nhap
        if (QuanLyDanhSach.nguoiDungHienTai instanceof GiangVien) {
            GiangVien gv = (GiangVien) QuanLyDanhSach.nguoiDungHienTai;
            ch.setMaGV(gv.getMa());
            ch.setMaMonHoc(gv.getMaMonHoc());
        } else {
            String maGV = NhapChuan.docChuoiKhongRong("Ma giang vien");
            if (!(QuanLyDanhSach.DS_NGUOIDUNG.timKiemMa(maGV) instanceof GiangVien)) {
                System.out.println("Khong tim thay giang vien " + maGV + "!");
                return;
            }
            ch.setMaGV(maGV);
        }
        them(ch);
        System.out.println("Da them cau hoi: " + ch.getMaCauHoi());
    }

    @Override
    public void nhapSua() {
        do {
            String ma = NhapChuan.docChuoi("Nhap ma cau hoi can sua (Enter de huy)");
            if (ma.isEmpty()) break;
            int vt = timViTri(ma);
            if (vt == -1) { System.out.println("Khong tim thay cau hoi!"); }
            else if (!QuanLyDanhSach.coQuyen(ds[vt].getMaGV())) {
                System.out.println("Ban chi duoc sua cau hoi cua minh!");
            } else if (QuanLyDanhSach.DS_CHITIETDETHI.kiemTraTonTaiCauHoi(ds[vt].getMaCauHoi())) {
                System.out.println("Khong the sua! Cau hoi dang co trong de thi.");
            } else {
                ds[vt].nhap();
                System.out.println("Da cap nhat cau hoi!");
            }
        } while (NhapChuan.docYesNo("Co tiep tuc khong", false));
    }

    @Override
    public void nhapXoa() {
        do {
            String ma = NhapChuan.docChuoi("Nhap ma cau hoi can xoa (Enter de huy)");
            if (ma.isEmpty()) break;
            int vt = timViTri(ma);
            if (vt == -1) { System.out.println("Khong tim thay cau hoi!"); }
            else if (!QuanLyDanhSach.coQuyen(ds[vt].getMaGV())) {
                System.out.println("Ban chi duoc xoa cau hoi cua minh!");
            } else if (QuanLyDanhSach.DS_CHITIETDETHI.kiemTraTonTaiCauHoi(ds[vt].getMaCauHoi())) {
                System.out.println("Khong the xoa! Cau hoi dang co trong de thi.");
            } else {
                xoa(vt);
                System.out.println("Da xoa cau hoi!");
            }
        } while (NhapChuan.docYesNo("Co tiep tuc khong", false));
    }

    // xuat danh sach voi cac dong du lieu duoc format bang
    @Override
    public void xuatDanhSach() {
        String[][] bang = new String[1][6];
        bang[0] = new String[]{"Ma CH", "Ma mon", "Noi dung", "Ma GV", "Loai", "Dap an"};
        for (int i = 0; i < soLuong; i++) {
            if (!QuanLyDanhSach.coQuyen(ds[i].getMaGV())) continue;
            bang = Arrays.copyOf(bang, bang.length + 1);
            bang[bang.length - 1] = ds[i].xuat();
        }
        FormatBang.inBangDuLieu("DANH SACH CAU HOI", bang);
        System.out.println("So luong: " + (bang.length - 1));
    }
}
