package com.sportgear.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "DON_HANG")
public class DonHang {

    public enum TrangThaiDonHang {
        MOI_TAO, CHO_THANH_TOAN, DA_THANH_TOAN, DANG_GIAO, HOAN_THANH, DA_HUY
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_don", nullable = false, unique = true, length = 30)
    private String maDon;

    @Column(name = "tam_tinh", nullable = false, precision = 12, scale = 2)
    private BigDecimal tamTinh;

    @Column(name = "tien_giam", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienGiam = BigDecimal.ZERO;

    @Column(name = "tong_tien", nullable = false, precision = 12, scale = 2)
    private BigDecimal tongTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 30)
    private TrangThaiDonHang trangThai = TrangThaiDonHang.MOI_TAO;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();

    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietDonHang> chiTiets = new ArrayList<>();

    public BigDecimal tinhTongTien() {
        BigDecimal sum = chiTiets.stream()
                .map(ChiTietDonHang::tinhThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.tamTinh = sum;
        this.tongTien = sum.subtract(tienGiam).max(BigDecimal.ZERO);
        return this.tongTien;
    }

    public void capNhatTrangThai(TrangThaiDonHang trangThaiMoi) {
        this.trangThai = trangThaiMoi;
    }

    public String getMaDon() { return maDon; }
    public BigDecimal getTongTien() { return tongTien; }
    public TrangThaiDonHang getTrangThai() { return trangThai; }
}
