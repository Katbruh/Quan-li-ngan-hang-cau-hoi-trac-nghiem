package mohinh;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import rangbuoc.ITruyXuatMoHinh;
import tienich.NhapChuan;

public class CauHoiNhieuDapAn extends CauHoi {
    private String dapAnDung;

    public CauHoiNhieuDapAn() {
        super();
        this.dapAnDung = "";
    }

    public CauHoiNhieuDapAn(String maCauHoi, String maMonHoc, String noiDung, String ndA, String ndB, String ndC, String ndD, String maGV, String dapAnDung) {
        super(maCauHoi, maMonHoc, noiDung, ndA, ndB, ndC, ndD, maGV);
        if (!setDapAnDung(dapAnDung)) this.dapAnDung = "";
    }

    public CauHoiNhieuDapAn(CauHoiNhieuDapAn x) {
        super(x);
        this.dapAnDung = x.dapAnDung;
    }

    @Override
    public CauHoi saoChep() {
        return new CauHoiNhieuDapAn(this);
    }

    @Override
    public String[] xuat() {
        String[] goc = super.xuat();
        String[] kq = Arrays.copyOf(goc, goc.length + 2);
        kq[goc.length] = "Nhieu dap an";
        kq[goc.length + 1] = getDapAnChuan();
        return kq;
    }

    @Override
    public ITruyXuatMoHinh nhap() {
        super.nhap();
        while (!setDapAnDung(NhapChuan.docChuoiKhongRong("Dap an dung (VD: ABC)"))) {
            System.out.println("Chi duoc nhap cac ky tu A, B, C, D!");
        }
        return this;
    }

    @Override
    public void ghiFile(DataOutputStream dos) throws IOException {
        super.ghiFile(dos);
        dos.writeUTF(dapAnDung == null ? "" : dapAnDung);
    }

    @Override
    public void docFile(DataInputStream dis) throws IOException {
        super.docFile(dis);
        this.dapAnDung = dis.readUTF();
    }

    public String getDapAnDung() { return dapAnDung; }
    @Override public int getLoaiCauHoi() { return 2; }
    @Override public String getDapAnChuan() { return dapAnDung; }

    public boolean setDapAnDung(String dapAnDung) { //Hàm này nhận chuỗi đáp án Giảng viên nhập, kiểm tra hợp lệ rồi chuẩn hóa
        // Chặn dữ liệu rỗng và viết hoa
        if (dapAnDung == null) return false;
        String s = dapAnDung.trim().toUpperCase();
        if (s.isEmpty()) return false;
        // lọc trùng
        boolean[] co = new boolean[4]; //[0], [1], [2], [3] tương ứng với A B C D
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'A' || c > 'D') return false;
            co[c - 'A'] = true;
        }
        //Ghép chuỗi theo thứ tự A toiws D
        String kq = "";
        for (int i = 0; i < 4; i++) {
            if (co[i]) kq += (char) ('A' + i);
        }
        this.dapAnDung = kq;
        return true;
    }

    // cham diem theo ty le so dap an chon dung
    @Override
    public double chamDiem(String traLoi, double diemToiDa) {
        if (traLoi == null || dapAnDung.isEmpty()) return 0;
        String s = traLoi.trim().toUpperCase();
        int soDung = 0;
        for (int i = 0; i < dapAnDung.length(); i++) {
            if (s.indexOf(dapAnDung.charAt(i)) != -1) soDung++;
        }
        return ((double) soDung / dapAnDung.length()) * diemToiDa;
    }
}
