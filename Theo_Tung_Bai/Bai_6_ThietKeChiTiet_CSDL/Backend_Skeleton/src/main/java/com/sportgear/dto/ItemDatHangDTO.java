package com.sportgear.dto;

import java.math.BigDecimal;

public class ItemDatHangDTO {
    private Long bienTheId;
    private Integer soLuong;
    private BigDecimal donGia;

    public Long getBienTheId() { return bienTheId; }
    public Integer getSoLuong() { return soLuong; }
    public BigDecimal getDonGia() { return donGia; }
}
