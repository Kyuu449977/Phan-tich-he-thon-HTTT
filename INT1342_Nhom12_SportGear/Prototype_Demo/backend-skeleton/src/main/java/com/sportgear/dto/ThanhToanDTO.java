package com.sportgear.dto;

public class ThanhToanDTO {
    private final String phuongThuc;
    private final String urlChuyenHuong;

    public ThanhToanDTO(String phuongThuc, String urlChuyenHuong) {
        this.phuongThuc = phuongThuc;
        this.urlChuyenHuong = urlChuyenHuong;
    }

    public String getPhuongThuc() { return phuongThuc; }
    public String getUrlChuyenHuong() { return urlChuyenHuong; }
}
