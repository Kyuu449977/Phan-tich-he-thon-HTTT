package com.sportgear.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class MaGiamGiaService {

    public BigDecimal tinhGiamGia(String maVoucher, BigDecimal tamTinh) {
        if (maVoucher == null || maVoucher.isBlank()) {
            return BigDecimal.ZERO;
        }
        // Minh họa: kiểm tra hợp lệ và tính số tiền giảm (tối đa 500.000 đ)
        if ("SPORT10".equalsIgnoreCase(maVoucher.trim()) && tamTinh.compareTo(new BigDecimal("2000000")) >= 0) {
            BigDecimal giam = tamTinh.multiply(new BigDecimal("0.10"));
            return giam.min(new BigDecimal("500000"));
        }
        throw new IllegalArgumentException("Mã giảm giá không hợp lệ hoặc chưa đạt giá trị tối thiểu");
    }
}
