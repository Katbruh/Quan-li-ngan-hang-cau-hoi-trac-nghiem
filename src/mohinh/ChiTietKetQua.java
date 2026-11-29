package mohinh;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import rangbuoc.ITruyXuatMoHinh;
import tienich.NhapChuan;

public class ChiTietKetQua implements ITruyXuatMoHinh {
    private String maKQ;
    private String maCauHoi;
    private String traLoi;
    private String dapAnDung;
    private double diemDatDuoc;

    public ChiTietKetQua() {
        this.maKQ = "";
        this.maCauHoi = "";
        this.traLoi = "";
        this.dapAnDung = "";
        this.diemDatDuoc = 0;
    }

    public ChiTietKetQua(String maKQ, String maCauHoi, String traLoi, String dapAnDung, double diemDatDuoc) {
        if (!setMaKQ(maKQ)) this.maKQ = "";
        if (!setMaCauHoi(maCauHoi)) this.maCauHoi = "";
        if (!setTraLoi(traLoi)) this.traLoi = "";
        if (!setDapAnDung(dapAnDung)) this.dapAnDung = "";
        if (!setDiemDatDuoc(diemDatDuoc)) this.diemDatDuoc = 0;
    }

    public ChiTietKetQua(ChiTietKetQua x) {
        this.maKQ = x.maKQ;
        this.maCauHoi = x.maCauHoi;
        this.traLoi = x.traLoi;
        this.dapAnDung = x.dapAnDung;
        this.diemDatDuoc = x.diemDatDuoc;
    }

    public ChiTietKetQua saoChep() {
        return new ChiTietKetQua(this);
    }

    @Override
    public String[] xuat() {
        return new String[]{maKQ, maCauHoi, traLoi, dapAnDung, String.format("%.2f", diemDatDuoc)};
    }

    @Override
    public ITruyXuatMoHinh nhap() {
        setMaKQ(NhapChuan.docChuoiKhongRong("Ma ket qua"));
        setMaCauHoi(NhapChuan.docChuoiKhongRong("Ma cau hoi"));
        setTraLoi(NhapChuan.docChuoi("Tra loi"));
        setDapAnDung(NhapChuan.docChuoiKhongRong("Dap an dung"));
        setDiemDatDuoc(NhapChuan.docSoThucKhongAm("Diem dat duoc"));
        return this;
    }

    @Override
    public void ghiFile(DataOutputStream dos) throws IOException {
        dos.writeUTF(maKQ == null ? "" : maKQ);
        dos.writeUTF(maCauHoi == null ? "" : maCauHoi);
        dos.writeUTF(traLoi == null ? "" : traLoi);
        dos.writeUTF(dapAnDung == null ? "" : dapAnDung);
        dos.writeDouble(diemDatDuoc);
    }

    @Override
    public void docFile(DataInputStream dis) throws IOException {
        this.maKQ = dis.readUTF();
        this.maCauHoi = dis.readUTF();
        this.traLoi = dis.readUTF();
        this.dapAnDung = dis.readUTF();
        this.diemDatDuoc = dis.readDouble();
    }

    public String getMaKQ() { return maKQ; }
    public String getMaCauHoi() { return maCauHoi; }
    public String getTraLoi() { return traLoi; }
    public String getDapAnDung() { return dapAnDung; }
    public double getDiemDatDuoc() { return diemDatDuoc; }

    public boolean setMaKQ(String maKQ) {
        if (maKQ == null || maKQ.trim().isEmpty()) return false;
        this.maKQ = maKQ.trim();
        return true;
    }

    public boolean setMaCauHoi(String maCauHoi) {
        if (maCauHoi == null || maCauHoi.trim().isEmpty()) return false;
        this.maCauHoi = maCauHoi.trim();
        return true;
    }

    public boolean setTraLoi(String traLoi) {
        if (traLoi == null) return false;
        this.traLoi = traLoi.trim();
        return true;
    }

    public boolean setDapAnDung(String dapAnDung) {
        if (dapAnDung == null || dapAnDung.trim().isEmpty()) return false;
        this.dapAnDung = dapAnDung.trim();
        return true;
    }

    public boolean setDiemDatDuoc(double diemDatDuoc) {
        if (diemDatDuoc < 0 || Double.isNaN(diemDatDuoc)) return false;
        this.diemDatDuoc = diemDatDuoc;
        return true;
    }
}
