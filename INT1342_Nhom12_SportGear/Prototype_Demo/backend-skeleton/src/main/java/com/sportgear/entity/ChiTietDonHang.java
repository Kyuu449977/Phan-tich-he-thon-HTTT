package com.sportgear.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "CHI_TIET_DON_HANG")
public class ChiTietDonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", nullable = false)
    private DonHang donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_the_id", nullable = false)
    private BienTheSanPham bienThe;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "don_gia_luc_mua", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGiaLucMua;

    public BigDecimal tinhThanhTien() {
        return donGiaLucMua.multiply(BigDecimal.valueOf(soLuong));
    }
}
