package com.sportgear.dto;

import java.math.BigDecimal;

public class KetQuaDatHangDTO {
    private final String maDon;
    private final BigDecimal tongTien;
    private final String trangThai;
    private final String urlThanhToan;

    public KetQuaDatHangDTO(String maDon, BigDecimal tongTien, String trangThai, String urlThanhToan) {
        this.maDon = maDon;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
        this.urlThanhToan = urlThanhToan;
    }

    public String getMaDon() { return maDon; }
    public BigDecimal getTongTien() { return tongTien; }
    public String getTrangThai() { return trangThai; }
    public String getUrlThanhToan() { return urlThanhToan; }
}
