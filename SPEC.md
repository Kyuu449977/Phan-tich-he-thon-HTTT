# Spec: Bài Tập Lớn INT 1342 — Nền tảng Thương mại Điện tử Vật dụng Thể thao (SportGear) — V1

## 1. Objective (Mục tiêu & Phạm vi)
Xây dựng trọn bộ hồ sơ Phân tích & Thiết kế Hệ thống Thông tin cho **Đề tài 2: Nền tảng Thương mại điện tử chuyên bán vật dụng thể thao (`SportGear`)**, đáp ứng 100% 6 yêu cầu và 4 cột Rubric (4 × 25%) của học phần **INT 1342** (PTIT — Khoa CNTT 2, GV: Nguyễn Văn Sáu), sẵn sàng đóng gói nộp theo đúng quy chuẩn `INT1342_Nhom[XX]_SportGear.zip`.

- **01/04/2026 — Thông tin nhóm:** Nhóm 12 (`Nhom12`), tên thương hiệu **`SportGear`**. Các thông tin cá nhân (Họ tên, MSV) để dạng placeholder `[HoTen_X]`, `[MSV_X]` để điền sau.

### Bối cảnh & 2 Use Case cốt lõi (Đã chốt)
- **Ngách nghiệp vụ:** Cửa hàng bán vật dụng thể thao trực tuyến (giày chạy/đá bóng, vợt cầu lông/tennis, trang phục, phụ kiện) có biến thể sản phẩm (size, màu sắc, thông số), tồn kho giới hạn trong đợt khuyến mãi, mã giảm giá (Voucher), thanh toán trực tuyến và theo dõi giao vận.
- **Quy trình phát triển (SDLC):** **Agile / Scrum** (chia Sprint 2 tuần, gắn ưu tiên **MoSCoW**).
- **Kiến trúc tổng thể:** **3-Tier Architecture** (Presentation – Business – Data) + Phân rã Subsystem theo **High Cohesion – Low Coupling** với Facade/API công khai.
- **02 Use Case cốt lõi (xuyên suốt YC 2 → YC 3 → YC 6 → Prototype):**
  1. **UC1 — Đặt hàng & Áp mã giảm giá:** Khách hàng chọn sản phẩm từ giỏ hàng, kiểm tra tồn kho (tránh bán vượt tồn kho), xác thực tài khoản (`<<include>>`), áp mã giảm giá tùy chọn (`<<extend>>`), tạo đơn hàng ở trạng thái `CHO_THANH_TOAN`.
  2. **UC2 — Thanh toán trực tuyến & Xác nhận đơn hàng:** Khách hàng chọn phương thức thanh toán (**Khái quát hóa:** `Thanh toán VNPay`, `Thanh toán MoMo`, `Thanh toán COD` kế thừa `Thanh toán đơn hàng`), xử lý giao dịch qua cổng thanh toán ngoài, xử lý lỗi/timeout và cập nhật trạng thái `DonHang`.
- **Thực thể trung tâm cho State Machine Diagram:** `DonHang` (`MOI_TAO` → `CHO_THANH_TOAN` → `DA_THANH_TOAN` → `DANG_GIAO` → `HOAN_THANH` / `DA_HUY`).

### Khóa Truy Vết Toàn Dự Án (Single Source of Truth — Traceability Lock)
Mọi biểu đồ, báo cáo và mã nguồn đều phải dùng thống nhất bộ định danh cốt lõi sau:
- **Actors:** `KhachVangLai`, `KhachHang` (kế thừa `KhachVangLai`), `NhanVienKho`, `QuanTriVien`, `CongThanhToan` (External System), `DonViVanChuyen` (External System).
- **8 Lớp Thực thể (`<<entity>>`) cốt lõi:**
  1. `NguoiDung` (lớp cha trừu tượng / kế thừa → `KhachHang`, `QuanTriVien`)
  2. `DanhMuc`
  3. `SanPham` (kèm biến thể `BienTheSanPham` — size/màu/tồn kho)
  4. `GioHang` & `ChiTietGioHang`
  5. `MaGiamGia`
  6. `DonHang` & `ChiTietDonHang`
  7. `ThanhToan`
  8. `VanDon`
- **Subsystems (Ch.6):** `QuanLyDanhMucSanPham`, `QuanLyDatHang`, `QuanLyKhuyenMai`, `QuanLyThanhToan`, `QuanLyGiaoVan`, `QuanLyTaiKhoan`.
- **Design Patterns áp dụng (Ch.8):**
  1. **Facade (`CheckoutFacade`):** Đơn giản hóa luồng phối hợp giữa `TonKhoService`, `MaGiamGiaService`, `DonHangService`, `ThanhToanService`.
  2. **Factory Method (`PaymentGatewayFactory`):** Khởi tạo linh hoạt cổng thanh toán (`VnPayGateway`, `MoMoGateway`, `CodPaymentHandler`) theo lựa chọn của khách hàng.
  3. **Repository / DAO (`DonHangRepository`, `BienTheSanPhamRepository`...):** Tách tầng truy cập dữ liệu khỏi tầng nghiệp vụ (Spring Data JPA).

---

## 2. Tech Stack (Chốt cho YC 5, YC 6 & Prototype_Demo)
- **Client Tier:** React 19 + TypeScript (Web SPA) — minh họa Wireframe tương tác bằng HTML/CSS/JS thuần mở trực tiếp trên trình duyệt không cần build.
- **Middle Tier:** Java 21 + **Spring Boot 3.x** (Spring Web, Spring Security + JWT/OAuth2, Spring Data JPA / Hibernate).
- **Data Tier:** **PostgreSQL 16** (RDBMS — hỗ trợ ACID, `SELECT ... FOR UPDATE` / Optimistic Locking `@Version` tránh bán vượt tồn kho).
- **Protocols & Integration:** HTTPS (TLS 1.3), RESTful API / JSON, JDBC over TLS, Webhook (nhận kết quả từ cổng thanh toán).
- **Công cụ sơ đồ & tài liệu:** Draw.io (`.drawio` XML gốc → xuất `.png` độ phân giải cao), tài liệu báo cáo xuất song song `.docx` và `.pdf`.

---

## 3. Commands (Quy trình kiểm tra & đóng gói)
```powershell
# 1. Kiểm tra tính hợp lệ cấu trúc XML của toàn bộ file nguồn .drawio
python scripts/verify_drawio.py Diagrams_Source/

# 2. Kiểm tra tính nhất quán giữa SQL DDL, Java Skeleton và danh mục thực thể
python scripts/verify_traceability.py

# 3. Sinh báo cáo .docx và chuyển sang .pdf chuẩn định dạng
python scripts/build_report.py

# 4. Đóng gói hồ sơ cuối kỳ theo đúng quy chuẩn đặt tên đề bài
Compress-Archive -Path "INT1342_Nhom[XX]_SportGear\*" -DestinationPath "INT1342_Nhom[XX]_SportGear.zip" -Force
```

---

## 4. Project Structure (Cấu trúc sản phẩm bàn giao)
```text
INT1342_Nhom[XX]_SportGear/
├── BaoCao_INT1342_Nhom[XX]_SportGear.docx        # Báo cáo tổng hợp 6 giai đoạn (Word)
├── BaoCao_INT1342_Nhom[XX]_SportGear.pdf         # Báo cáo tổng hợp 6 giai đoạn (PDF)
├── Diagrams_Source/
│   ├── [MaNhom]_SportGear_UseCase.drawio
│   ├── [MaNhom]_SportGear_AnalysisClass.drawio
│   ├── [MaNhom]_SportGear_Sequence_UC1_DatHang.drawio
│   ├── [MaNhom]_SportGear_Sequence_UC2_ThanhToan.drawio
│   ├── [MaNhom]_SportGear_StateMachine_DonHang.drawio
│   ├── [MaNhom]_SportGear_Subsystem.drawio
│   ├── [MaNhom]_SportGear_Deployment.drawio
│   ├── [MaNhom]_SportGear_DesignClass.drawio
│   ├── [MaNhom]_SportGear_ERD.drawio
│   └── png/                                      # Toàn bộ ảnh .png độ phân giải cao
├── Prototype_Demo/
│   ├── wireframe/                                # Wireframe HTML tương tác cho UC1 & UC2
│   │   └── index.html
│   ├── backend-skeleton/                         # Java/Spring Boot skeleton code
│   │   └── src/main/java/com/sportgear/...       # Controller, Service, Repository, DTO, Entity, Facade, Factory
│   └── database/
│       └── sportgear_schema.sql                  # Script PostgreSQL DDL đầy đủ PK/FK/Constraints
└── CamNang_BaoVe_QA.md                           # (Tài liệu riêng cho bạn ôn bảo vệ, không nén vào zip nộp)
```

---

## 5. Code & Modeling Style (Quy ước chuẩn bài giảng INT 1342)
- **UML Notation (Ch.2, 4, 5, 6, 8):**
  - `<<include>>`: mũi tên nét đứt từ UC gọi → UC được gọi.
  - `<<extend>>`: mũi tên nét đứt từ UC mở rộng → UC cơ sở.
  - Aggregation: hình thoi rỗng (`◇`); Composition: hình thoi đặc (`◆`); Generalization: tam giác rỗng (`▷`).
  - BCE Stereotypes: `<<boundary>>`, `<<control>>`, `<<entity>>` tách biệt rõ, luồng `Actor → Boundary → Control → Entity`.
  - Visibility trong Design Class Diagram: `+` (public), `-` (private), `#` (protected).
- **Java & SQL Naming Convention:**
  - Lớp: `PascalCase` (`DonHang`, `CheckoutFacade`); Phương thức/thuộc tính: `camelCase` (`xacNhanDonHang(Long donHangId)`).
  - Tiền tệ: dùng `BigDecimal` (Java) và `DECIMAL(12,2)` (PostgreSQL) — **cấm dùng `float`/`double`**.
  - Thời gian: dùng `LocalDateTime` / `TIMESTAMP`.
  - Bảng & cột SQL: `UPPER_SNAKE_CASE` cho tên bảng (`DON_HANG`, `CHI_TIET_DON_HANG`), `snake_case` cho tên cột (`don_hang_id`, `tong_tien`).

```java
// Ví dụ chuẩn phong cách Design Class & Facade (Ch.6 & Ch.8)
public class CheckoutFacade {
    private final TonKhoService tonKhoService;
    private final MaGiamGiaService maGiamGiaService;
    private final DonHangService donHangService;
    private final PaymentGatewayFactory paymentGatewayFactory;

    public KetQuaDatHangResponse datVaThanhToan(DatHangRequest request, Long khachHangId) {
        tonKhoService.giuTonKhoAnToan(request.getDanhSachSanPham());
        BigDecimal tienGiam = maGiamGiaService.tinhGiamGia(request.getMaVoucher(), request.getTamTinh());
        DonHang donHang = donHangService.taoDonHang(khachHangId, request, tienGiam);
        return paymentGatewayFactory.getGateway(request.getPhuongThucThanhToan()).khoiTaoThanhToan(donHang);
    }
}
```

---

## 6. Testing & Verification Strategy (Chiến lược kiểm định)
1. **Traceability Audit:** Đối chiếu 1-1 giữa 2 UC Spec ↔ Wireframe ↔ 2 Sequence Diagrams ↔ Analysis Class Diagram ↔ Design Class Diagram ↔ ERD/SQL (không lệch tên lớp, phương thức, bảng).
2. **UML & Visual Inspection:** Kiểm tra từng sơ đồ `.png` sau khi xuất để đảm bảo không chồng chữ, không cắt nhãn, đúng 100% ký hiệu mũi tên UML.
3. **Interactive Wireframe Check:** Mở `Prototype_Demo/wireframe/index.html` kiểm tra toàn bộ luồng chính (Happy Path), luồng thay thế (Áp mã giảm giá) và luồng ngoại lệ (Hết hàng, sai mã, thanh toán thất bại).
4. **Rubric Gate (4 × 25%):** Đánh dấu đạt đủ 100% tiêu chí chấm điểm trong `Bai_Tap_Lon_mon PTTK HTTT.pdf` trước khi nén `.zip`.

---

## 7. Boundaries (Ranh giới thực thi)
- **Always:** Giữ đồng bộ tuyệt đối tên thực thể/phương thức theo mục *Traceability Lock*; viết báo cáo trực diện, có lập luận đánh đổi (trade-off), không dùng văn mẫu sáo rỗng; giữ lại toàn bộ file nguồn `.drawio`.
- **Ask First:** Thay đổi 2 Use Case cốt lõi, đổi Tech Stack, hoặc thay đổi danh sách thành viên/mã nhóm sau khi đã khóa.
- **Never:** Ghi mật khẩu/API key thật lên Deployment Diagram hay code; dùng `float` cho tiền tệ; bỏ qua việc kiểm tra trực quan file ảnh `.png` đã xuất.

---

## 8. Success Criteria (Tiêu chí hoàn thành — Map 1-1 Rubric)
- [ ] **Rubric 1 (25% — YC 1 & 2):** Đầy đủ Proposal (SDLC Scrum + kế hoạch Sprint), Glossary, bảng FR/NFR có MoSCoW, Use Case Diagram đúng ký hiệu `<<include>>`/`<<extend>>`/Khái quát hóa, 02 bản đặc tả UC cốt lõi khớp từng bước với Wireframe.
- [ ] **Rubric 2 (25% — YC 3):** Bảng phân loại BCE rõ ràng, Analysis Class Diagram ≥ 8 lớp thực thể đủ bội số & 5 quan hệ UML, 02 Sequence Diagrams khớp Method Discovery, 01 State Machine Diagram cho `DonHang` có đủ Trigger & `[Guard]`, kèm giải trình nhất quán tĩnh–động.
- [ ] **Rubric 3 (25% — YC 4 & 5):** So sánh 2-Tier/3-Tier/Microservices, Subsystem Diagram (High Cohesion/Low Coupling + Facade), Deployment Diagram đúng Node/Artifact/Path (đã cập nhật Tech Stack Ch.7), Báo cáo Đồng thời & An toàn (Locking/Transaction/Auth/TLS/Failover), Ma trận công nghệ có trọng số (tổng 100%) kèm giả định & rủi ro.
- [ ] **Rubric 4 (25% — YC 6):** Design Class Diagram đủ kiểu dữ liệu Java, chữ ký `camelCase`, visibility `+`/`-`/`#`, phân tầng Controller–Service–Repository–DTO; ERD chuẩn hóa đủ PK/FK/Junction Table/Kế thừa/Constraints; áp dụng Facade + Factory Method + Repository kèm skeleton code; Bảng kiểm tra nhất quán toàn hệ thống.
- [ ] **Quy cách nộp:** Nén đủ `.docx`, `.pdf`, `Diagrams_Source/` (`.drawio` + `.png`), `Prototype_Demo/` thành 1 file `.zip` đúng tên.

---

## 9. Out of Scope (Deferred — Ngoài phạm vi V1)
- Triển khai production thật lên AWS/GCP/Docker Registry (chỉ thiết kế ở mức Deployment Diagram & cấu hình kiến trúc).
- Tích hợp khóa API thật của VNPay/MoMo/GHN (dùng mock gateway & skeleton code minh họa kiến trúc).
- Ứng dụng Mobile Native (iOS/Android) — V1 tập trung vào Web SPA Responsive.
- Hệ thống gợi ý sản phẩm bằng AI/ML (không nằm trong trọng tâm bài toán E-Commerce cơ bản của đề tài 2).

---

## 10. Open Questions (Cần bạn xác nhận hoặc bổ sung)
1. **Thông tin trang bìa & tên file nộp:** Mã nhóm (`NhomXX`), họ tên + MSV của bạn (và các thành viên nếu có) để điền vào trang bìa & bảng phân công? *(Nếu chưa cần điền thật ngay, tôi sẽ để mẫu `[NhomXX]`, `[HoTen]`, `[MSV]` cho bạn tự điền sau).*
2. **Tên thương hiệu cửa hàng:** Bạn có ưng tên **`SportGear`** không, hay muốn đặt tên riêng khác?
