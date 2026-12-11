package com.sportgear.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "BIEN_THE_SAN_PHAM")
public class BienTheSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 15)
    private String size;

    @Column(name = "mau_sac", nullable = false, length = 30)
    private String mauSac;

    @Column(name = "gia_ban", nullable = false, precision = 12, scale = 2)
    private BigDecimal giaBan;

    @Column(name = "so_luong_ton", nullable = false)
    private Integer soLuongTon;

    @Version
    private Long version;

    public void giuTonKho(Integer soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng đặt phải lớn hơn 0");
        }
        if (this.soLuongTon < soLuong) {
            throw new IllegalStateException("Sản phẩm " + sku + " không đủ tồn kho");
        }
        this.soLuongTon -= soLuong;
    }

    public void hoanTonKho(Integer soLuong) {
        this.soLuongTon += soLuong;
    }
}
