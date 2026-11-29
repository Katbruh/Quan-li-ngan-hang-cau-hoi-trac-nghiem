# Hệ thống Quản lý Ngân hàng Câu hỏi & Thi Trắc nghiệm (`OOP-QuestionBank`)

Đồ án môn **Lập trình Hướng đối tượng (Java)** — Trường Đại học Sài Gòn (SGU).

- **Nhóm thực hiện:** Nhóm 14
- **Thành viên:** Nguyễn Ngô Hoài Phong, Liêu Kim Bảo, Đoàn Cao Kỳ, Trương Vũ Hoàng Lộc

## 1. Tổng quan kỹ thuật

- **Ngôn ngữ & nền tảng:** Java 8+ (ứng dụng Console thuần, hỗ trợ xóa màn hình và in bảng khung Unicode tự động căn độ rộng cột qua `FormatBang`).
- **Quy mô mã nguồn:** 28 lớp/giao diện Java tổ chức thành 4 package phẳng (`rangbuoc/`, `mohinh/`, `danhsach/`, `tienich/`) và `Main.java`.
- **Cấu trúc dữ liệu:** Mảng thuần `[]` kết hợp `Arrays.copyOf` (không sử dụng `ArrayList`, `HashMap`, Generics hay `Thread`).
- **Lưu trữ dữ liệu:** 6 tệp nhị phân trong thư mục `data/` (`DataOutputStream` / `DataInputStream`), tự động nạp khi khởi động và tự động lưu khi tạo đề thi, nộp bài thi, đăng xuất hoặc chọn `0. Thoat va luu du lieu`.

## 2. Chức năng hệ thống theo 3 vai trò

Hệ thống áp dụng phân quyền 2 tầng: điều hướng menu theo loại tài khoản (`QuanTriVien`, `GiangVien`, `SinhVien`) và kiểm tra quyền sở hữu dữ liệu theo mã giảng viên qua `QuanLyDanhSach.coQuyen(maGV)`.

### Quản trị viên (`QuanTriVien`)
- **Quản lý Người dùng:** Xem bảng, thêm, sửa, xóa và tìm kiếm tài khoản theo mã người dùng hoặc theo một phần họ tên (`timKiemMa`, `timKiemTen`); chặn xóa nếu giảng viên hoặc sinh viên đã phát sinh dữ liệu liên quan.
- **Quản lý Câu hỏi:** Xem, thêm, sửa, xóa và tìm kiếm toàn bộ câu hỏi theo mã câu hỏi hoặc theo một phần nội dung (`timKiemMa`, `timKiemNoiDung`, tự hiển thị chi tiết 4 đáp án A–D khi khớp 1 câu); hỗ trợ 2 loại câu hỏi (Một đáp án `Mxxx`, Nhiều đáp án `Nxxx`); chặn sửa/xóa câu hỏi đang được sử dụng trong đề thi.
- **Tạo đề thi:** Tạo đề mới theo môn học, loại câu hỏi, thời gian làm bài, ngày thi, kỳ thi và đối tượng giao đề; tự động bốc ngẫu nhiên câu hỏi từ ngân hàng và phân bổ điểm tối đa cho từng câu.
- **Quản lý Đề thi:** Xem, thêm, sửa, xóa và tìm kiếm toàn bộ đề thi theo mã đề hoặc theo một phần tên đề (`timKiemMa`, `timKiemTen`); khóa đổi môn/loại nếu đề đã có câu hỏi; xóa đề thi đồng thời xóa các bản ghi chi tiết đề thi kèm theo.
- **Xem kết quả & chi tiết bài làm:** Xem toàn bộ kết quả thi và tra cứu chi tiết từng câu trả lời theo mã kết quả (`maKQ`).
- **Thống kê:** Truy cập đầy đủ 3 báo cáo thống kê.
- **Xem chi tiết đề thi / chi tiết kết quả:** Xem danh sách và tìm kiếm theo mã đề, mã kết quả hoặc mã câu hỏi.

### Giảng viên (`GiangVien`)
- **Quản lý Câu hỏi (của mình):** Xem, thêm, sửa, xóa và tìm kiếm (theo mã hoặc nội dung) các câu hỏi thuộc mã giảng viên đăng nhập; khi thêm mới tự động gán `maGV` và `maMonHoc` theo giảng viên.
- **Tạo đề thi:** Tạo đề thi mới và bốc câu hỏi từ ngân hàng.
- **Quản lý Đề thi (của mình):** Xem, thêm, sửa, xóa và tìm kiếm (theo mã đề hoặc tên đề) các đề thi do mình phụ trách.
- **Xem kết quả đề thi:** Lọc và xem kết quả thi của sinh viên trên các đề thi do mình tạo.
- **Thống kê:** Xem 3 báo cáo thống kê của hệ thống.

### Sinh viên (`SinhVien`)
- **Thi đề được giao:** Hiển thị các đề thi phù hợp với đối tượng sinh viên, làm bài trực tiếp trên console, tự động chấm điểm đa hình theo loại câu hỏi, tính thời gian làm bài (giây) và lưu kết quả + chi tiết bài làm.
- **Xem lịch sử kết quả:** Xem bảng điểm toàn bộ các lượt thi đã thực hiện của bản thân.
- **Xem chi tiết bài đã làm:** Tra cứu lại từng câu hỏi, câu trả lời đã chọn, đáp án chuẩn và điểm đạt được theo mã kết quả (`maKQ`).

## 3. Hệ thống thống kê

1. **Câu hỏi theo Môn & Loại:** Tổng hợp số lượng câu hỏi Một đáp án, Nhiều đáp án và Tổng cộng cho từng môn học.
2. **Kết quả theo Đề thi:** Thống kê Số sinh viên đã thi, Điểm trung bình, Điểm cao nhất và Điểm thấp nhất cho từng mã đề.
3. **Lượt thi theo Quý/Năm:** Thống kê số lượt thi theo Quý 1, Quý 2, Quý 3, Quý 4 và Tổng cộng của năm nhập vào.

## 4. Kiến trúc OOP

### Hai cây kế thừa chính
- **`CauHoi` (abstract)** → `CauHoiMotDapAn` (chấm điểm tuyệt đối `char`) và `CauHoiNhieuDapAn` (chuẩn hóa đáp án `A–D` không trùng, chấm điểm theo tỷ lệ số đáp án chọn đúng).
- **`NguoiDung` (abstract)** → `QuanTriVien`, `GiangVien` (`maMonHoc`), `SinhVien` (`lop`).

### Giao diện (`rangbuoc/`) & Tính đa hình
- `ITruyXuatMoHinh`: Chuẩn hóa `nhap()`, `xuat()`, `ghiFile(DataOutputStream)`, `docFile(DataInputStream)` cho mọi lớp mô hình.
- `ITruyVanDanhSach`: Chuẩn hóa `saoChep()`, `getSoLuong()`, `xuatDanhSachRaFile()`, `nhapDanhSachTuFile()`, `xuatDanhSach()`, `nhapTimKiem()`.
- `IDanhSach` (kế thừa `ITruyVanDanhSach`): Bổ sung `nhapThem()`, `nhapSua()`, `nhapXoa()` cho 3 danh sách CRUD chính (`DanhSachCauHoi`, `DanhSachNguoiDung`, `DanhSachDeThi`).
- `IChiTietDanhSach` (kế thừa `ITruyVanDanhSach`): Dùng cho 2 danh sách chi tiết (`DanhSachChiTietDeThi`, `DanhSachChiTietKetQua`).
- **Áp dụng đa hình:** `Menu.menuDanhSach(IDanhSach)` xử lý chung CRUD cho cả 3 danh sách; `QuanLyDanhSach.DANHSACHTRUYCAPFILE` đọc/ghi đồng loạt 6 tệp `.dat`; mảng lớp cha `CauHoi[]` và `NguoiDung[]` gọi đa hình `nhap()`, `xuat()`, `ghiFile()`, `docFile()`, `saoChep()` và `chamDiem()`.

## 5. Cấu trúc thư mục

```text
oop/
├── run.bat                          # Biên dịch và chạy nhanh trên Windows
├── data/                            # 6 file dữ liệu nhị phân (.dat)
│   ├── DS_CauHoi.dat                # 250 câu hỏi
│   ├── DS_NguoiDung.dat             # 42 người dùng
│   ├── DS_DeThi.dat                 # 15 đề thi
│   ├── DS_ChiTietDeThi.dat          # 161 chi tiết đề thi
│   ├── DS_KetQua.dat                # 20 kết quả thi
│   └── DS_ChiTietKetQua.dat         # 167 chi tiết kết quả
└── src/
    ├── Main.java                    # Điểm vào chương trình (gọi Menu.run())
    ├── rangbuoc/                    # 4 interface ràng buộc hành vi
    ├── mohinh/                      # 11 lớp thực thể (CauHoi*, NguoiDung*, DeThi, KetQuaThi, ChiTiet*)
    ├── danhsach/                    # 6 lớp quản lý danh sách (DanhSach*)
    └── tienich/                     # 6 lớp tiện ích (Menu, QuanLyDanhSach, XuLyThi, LuuTru, NhapChuan, FormatBang)
```

## 6. Hướng dẫn chạy chương trình

### Yêu cầu
- Cài đặt **JDK 8** trở lên (`javac` và `java` có trong `PATH`).

### Cách chạy
- **Cách 1 (Windows — khuyên dùng):** Chạy trực tiếp tệp `run.bat` tại thư mục gốc dự án.
- **Cách 2 (Dòng lệnh thủ công):**
  ```bash
  mkdir bin
  javac -encoding UTF-8 -d bin src/Main.java src/rangbuoc/*.java src/mohinh/*.java src/danhsach/*.java src/tienich/*.java
  java -cp bin Main
  ```

### Tài khoản mẫu để kiểm thử

| Vai trò | Tên đăng nhập | Mật khẩu | Ghi chú |
| :--- | :--- | :--- | :--- |
| Quản trị viên | `admin` | `123456` | Toàn quyền quản lý hệ thống |
| Giảng viên | `GV48217` | `123456` | Quản lý câu hỏi & đề thi của mình |
| Sinh viên | `SV48217` | `123456` | Làm bài thi được giao & xem kết quả |
