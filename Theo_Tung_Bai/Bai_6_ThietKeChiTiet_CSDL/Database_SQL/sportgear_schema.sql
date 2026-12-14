-- ============================================================================
-- SPORTGEAR E-COMMERCE DATABASE SCHEMA (PostgreSQL 16)
-- Môn học: INT 1342 - Nhóm 12
-- Ánh xạ 1-1 từ Design Class Diagram & ERD (Chương 8)
-- Chiến lược kế thừa: Joined Table (NGUOI_DUNG -> KHACH_HANG / QUAN_TRI_VIEN)
-- ============================================================================

CREATE TABLE NGUOI_DUNG (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(120) NOT NULL UNIQUE,
    mat_khau_hash   VARCHAR(255) NOT NULL,
    ho_ten          VARCHAR(100) NOT NULL,
    so_dien_thoai   VARCHAR(20),
    loai_tai_khoan  VARCHAR(20)  NOT NULL CHECK (loai_tai_khoan IN ('KHACH_HANG', 'QUAN_TRI_VIEN')),
    ngay_tao        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE KHACH_HANG (
    nguoi_dung_id    BIGINT PRIMARY KEY REFERENCES NGUOI_DUNG(id) ON DELETE CASCADE,
    dia_chi_mac_dinh TEXT,
    diem_tich_luy    INT NOT NULL DEFAULT 0 CHECK (diem_tich_luy >= 0)
);

CREATE TABLE QUAN_TRI_VIEN (
    nguoi_dung_id BIGINT PRIMARY KEY REFERENCES NGUOI_DUNG(id) ON DELETE CASCADE,
    ma_nhan_vien  VARCHAR(20) NOT NULL UNIQUE,
    vai_tro       VARCHAR(30) NOT NULL CHECK (vai_tro IN ('ADMIN', 'NHAN_VIEN_KHO'))
);

CREATE TABLE DANH_MUC (
    id           BIGSERIAL PRIMARY KEY,
    ten_danh_muc VARCHAR(100) NOT NULL UNIQUE,
    mo_ta        TEXT
);

CREATE TABLE SAN_PHAM (
    id           BIGSERIAL PRIMARY KEY,
    danh_muc_id  BIGINT NOT NULL REFERENCES DANH_MUC(id),
    ten_sp       VARCHAR(150) NOT NULL,
    thuong_hieu  VARCHAR(80)  NOT NULL,
    mo_ta        TEXT,
    dang_ban     BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE BIEN_THE_SAN_PHAM (
    id           BIGSERIAL PRIMARY KEY,
    san_pham_id  BIGINT NOT NULL REFERENCES SAN_PHAM(id) ON DELETE CASCADE,
    sku          VARCHAR(40)    NOT NULL UNIQUE,
    size         VARCHAR(15)    NOT NULL,
    mau_sac      VARCHAR(30)    NOT NULL,
    gia_ban      DECIMAL(12, 2) NOT NULL CHECK (gia_ban > 0),
    so_luong_ton INT            NOT NULL CHECK (so_luong_ton >= 0),
    version      BIGINT         NOT NULL DEFAULT 0 -- Optimistic Locking (@Version)
);

CREATE TABLE GIO_HANG (
    id             BIGSERIAL PRIMARY KEY,
    khach_hang_id  BIGINT NOT NULL UNIQUE REFERENCES KHACH_HANG(nguoi_dung_id) ON DELETE CASCADE,
    ngay_cap_nhat  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE CHI_TIET_GIO_HANG (
    id           BIGSERIAL PRIMARY KEY,
    gio_hang_id  BIGINT NOT NULL REFERENCES GIO_HANG(id) ON DELETE CASCADE,
    bien_the_id  BIGINT NOT NULL REFERENCES BIEN_THE_SAN_PHAM(id),
    so_luong     INT    NOT NULL CHECK (so_luong > 0),
    UNIQUE (gio_hang_id, bien_the_id)
);

CREATE TABLE MA_GIAM_GIA (
    id               BIGSERIAL PRIMARY KEY,
    ma_code          VARCHAR(30)    NOT NULL UNIQUE,
    loai_giam        VARCHAR(20)    NOT NULL CHECK (loai_giam IN ('PHAN_TRAM', 'SO_TIEN')),
    gia_tri_giam     DECIMAL(12, 2) NOT NULL CHECK (gia_tri_giam > 0),
    don_toi_thieu    DECIMAL(12, 2) NOT NULL DEFAULT 0 CHECK (don_toi_thieu >= 0),
    so_luot_con_lai  INT            NOT NULL CHECK (so_luot_con_lai >= 0),
    han_su_dung      TIMESTAMP      NOT NULL
);

CREATE TABLE DON_HANG (
    id                BIGSERIAL PRIMARY KEY,
    khach_hang_id     BIGINT         NOT NULL REFERENCES KHACH_HANG(nguoi_dung_id),
    ma_giam_gia_id    BIGINT         REFERENCES MA_GIAM_GIA(id),
    ma_don            VARCHAR(30)    NOT NULL UNIQUE,
    dia_chi_giao      TEXT           NOT NULL,
    tam_tinh          DECIMAL(12, 2) NOT NULL CHECK (tam_tinh >= 0),
    tien_giam         DECIMAL(12, 2) NOT NULL DEFAULT 0 CHECK (tien_giam >= 0),
    tong_tien         DECIMAL(12, 2) NOT NULL CHECK (tong_tien >= 0),
    trang_thai        VARCHAR(30)    NOT NULL CHECK (trang_thai IN (
        'MOI_TAO', 'CHO_THANH_TOAN', 'DA_THANH_TOAN', 'DANG_GIAO', 'HOAN_THANH', 'DA_HUY'
    )),
    ngay_tao          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE CHI_TIET_DON_HANG (
    id               BIGSERIAL PRIMARY KEY,
    don_hang_id      BIGINT         NOT NULL REFERENCES DON_HANG(id) ON DELETE CASCADE,
    bien_the_id      BIGINT         NOT NULL REFERENCES BIEN_THE_SAN_PHAM(id),
    so_luong         INT            NOT NULL CHECK (so_luong > 0),
    don_gia_luc_mua  DECIMAL(12, 2) NOT NULL CHECK (don_gia_luc_mua > 0)
);

CREATE TABLE THANH_TOAN (
    id                  BIGSERIAL PRIMARY KEY,
    don_hang_id         BIGINT         NOT NULL UNIQUE REFERENCES DON_HANG(id) ON DELETE CASCADE,
    phuong_thuc         VARCHAR(20)    NOT NULL CHECK (phuong_thuc IN ('VNPAY', 'MOMO', 'COD')),
    so_tien             DECIMAL(12, 2) NOT NULL CHECK (so_tien >= 0),
    ma_giao_dich_ngoai  VARCHAR(80),
    trang_thai          VARCHAR(30)    NOT NULL CHECK (trang_thai IN ('DANG_XU_LY', 'THANH_CONG', 'THAT_BAI', 'HOAN_TIEN')),
    ngay_thanh_toan     TIMESTAMP
);

CREATE TABLE VAN_DON (
    id               BIGSERIAL PRIMARY KEY,
    don_hang_id      BIGINT      NOT NULL UNIQUE REFERENCES DON_HANG(id) ON DELETE CASCADE,
    ma_van_don       VARCHAR(50) NOT NULL UNIQUE,
    don_vi_vc        VARCHAR(50) NOT NULL,
    trang_thai_giao  VARCHAR(30) NOT NULL CHECK (trang_thai_giao IN ('CHO_LAY_HANG', 'DANG_VAN_CHUYEN', 'DA_GIAO', 'GIAO_THAT_BAI')),
    ngay_cap_nhat    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes tối ưu truy vấn thường gặp
CREATE INDEX idx_don_hang_khach ON DON_HANG(khach_hang_id, ngay_tao DESC);
CREATE INDEX idx_bien_the_sp ON BIEN_THE_SAN_PHAM(san_pham_id);
