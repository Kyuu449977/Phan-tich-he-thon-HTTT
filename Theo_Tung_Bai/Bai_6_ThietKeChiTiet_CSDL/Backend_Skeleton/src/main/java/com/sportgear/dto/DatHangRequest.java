package com.sportgear.dto;

import java.math.BigDecimal;
import java.util.List;

public class DatHangRequest {
    private List<ItemDatHangDTO> danhSachSanPham;
    private String diaChiGiao;
    private String maVoucher;
    private String phuongThucThanhToan;
    private BigDecimal tamTinh;

    public List<ItemDatHangDTO> getDanhSachSanPham() { return danhSachSanPham; }
    public String getDiaChiGiao() { return diaChiGiao; }
    public String getMaVoucher() { return maVoucher; }
    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public BigDecimal getTamTinh() { return tamTinh; }
}
