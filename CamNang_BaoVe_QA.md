# Cẩm nang Ôn tập Bảo vệ Bài tập lớn — INT 1342 (Nhóm 12 — SportGear)

*(Tài liệu nội bộ giúp nhóm nắm chắc bản chất thiết kế để trả lời vấn đáp của Giảng viên, không nén vào file `.zip` nộp).*

---

## 1. Câu hỏi về Quy trình & Yêu cầu (Chương 1, 3, 4)
1. **Tại sao nhóm chọn Agile/Scrum mà không chọn Waterfall hay RUP?**
   - *Trả lời:* Theo tiêu chí Chương 3, bài toán E-Commerce (`SportGear`) có nghiệp vụ khuyến mãi/voucher và tích hợp cổng thanh toán dễ thay đổi theo phản hồi người dùng, nhóm có 4 thành viên tự quản tốt và cần bàn giao tăng trưởng mỗi 2 tuần (Sprint) theo ưu tiên MoSCoW để có MVP sớm thay vì đợi cuối kỳ.
2. **Phân biệt `<<include>>`, `<<extend>>` và Khái quát hóa trong Use Case Diagram của nhóm?**
   - `<<include>>`: Bắt buộc phải chạy (`UC1: Đặt hàng` và `UC2: Thanh toán` đều bắt buộc `Xác thực tài khoản`). Mũi tên từ **UC gọi → UC được gọi**.
   - `<<extend>>`: Tùy điều kiện (`Áp mã giảm giá` mở rộng cho `UC1`). Mũi tên từ **UC mở rộng → UC cơ sở**.
   - Khái quát hóa: `Thanh toán VNPay`, `MoMo`, `COD` là các trường hợp chuyên biệt của `UC2: Thanh toán trực tuyến`.

## 2. Câu hỏi về Phân tích Tĩnh & Động (Chương 2, 5)
3. **Tại sao phải tách lớp thành Boundary – Control – Entity (BCE)?**
   - Để tách biệt trách nhiệm (Separation of Concerns): `ManHinhDatHang` (`<<boundary>>`) chỉ lo giao diện, không chứa logic tính tiền/giữ kho; `DatHangController` (`<<control>>`) điều phối luồng; `DonHang`/`BienTheSanPham` (`<<entity>>`) giữ dữ liệu & trạng thái nghiệp vụ.
4. **Phân biệt Aggregation (`◇`) và Composition (`◆`) trong sơ đồ lớp của nhóm?**
   - `DanhMuc ◇── SanPham` là **Aggregation** vì nếu xóa một danh mục (hoặc chuyển danh mục), sản phẩm vẫn có thể tồn tại độc lập.
   - `DonHang ◆── ChiTietDonHang` và `SanPham ◆── BienTheSanPham` là **Composition** vì chi tiết đơn hàng hay biến thể size/màu không có ý nghĩa tồn tại độc lập nếu xóa đơn hàng hoặc sản phẩm cha.
5. **State Machine của `DonHang` có những điều kiện gác (`[Guard]`) nào quan trọng?**
   - Chỉ chuyển từ `MOI_TAO → CHO_THANH_TOAN` khi `[conTonKho]`.
   - Chỉ chuyển từ `DA_THANH_TOAN → DA_HUY` khi `[chuaXuatKho]` (và kèm hành động `hoanTien() & hoanTonKho()`).

## 3. Câu hỏi về Kiến trúc, Công nghệ & CSDL (Chương 6, 7, 8)
6. **Nếu 2 khách hàng cùng mua chiếc giày Size 42 cuối cùng tại cùng một mili-giây, hệ thống xử lý thế nào?**
   - Trong `TonKhoService.giuTonKhoAnToan()`, nhóm dùng `@Transactional` kết hợp khóa bi quan (`SELECT ... FOR UPDATE` / `PESSIMISTIC_WRITE`) trên bảng `BIEN_THE_SAN_PHAM`. Giao dịch đến sau phải chờ giao dịch trước commit xong; khi đọc lại `so_luong_ton = 0`, hệ thống ném ngoại lệ, rollback và báo lỗi E1 cho khách sau. Để tránh **Deadlock** khi giỏ hàng có nhiều sản phẩm, các `bienTheId` được sắp xếp tăng dần trước khi khóa.
7. **Tại sao chọn chiến lược Joined Table cho `NGUOI_DUNG → KHACH_HANG / QUAN_TRI_VIEN`?**
   - So với Single Table (dồn tất cả vào 1 bảng gây nhiều cột `NULL` và khó đặt `NOT NULL`), Joined Table giữ chuẩn hóa cao, tách riêng `dia_chi_mac_dinh` của khách và `ma_nhan_vien` của quản trị viên, dùng `nguoi_dung_id` vừa là PK vừa là FK.
8. **Design Pattern Facade và Factory Method giải quyết vấn đề gì?**
   - `CheckoutFacade`: giúp `DatHangController` chỉ cần gọi 1 hàm duy nhất `datVaThanhToan()`, che giấu sự phức tạp khi phối hợp 4 service (`TonKho`, `MaGiamGia`, `DonHang`, `PaymentGatewayFactory`).
   - `PaymentGatewayFactory`: giúp thêm cổng thanh toán mới (VD: ZaloPay) bằng cách tạo thêm class implement `PaymentGateway` mà không phải sửa `if/else` trong code điều phối (tuân thủ Open/Closed Principle).
