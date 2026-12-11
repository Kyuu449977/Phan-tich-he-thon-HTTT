package com.sportgear.service;

import com.sportgear.dto.DatHangRequest;
import com.sportgear.entity.DonHang;
import com.sportgear.repository.DonHangRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class DonHangService {

    private final DonHangRepository donHangRepo;

    public DonHangService(DonHangRepository donHangRepo) {
        this.donHangRepo = donHangRepo;
    }

    @Transactional
    public DonHang taoDonHang(Long khachHangId, DatHangRequest request, BigDecimal tienGiam) {
        DonHang donHang = new DonHang();
        donHang.capNhatTrangThai(DonHang.TrangThaiDonHang.CHO_THANH_TOAN);
        donHang.tinhTongTien();
        return donHangRepo.save(donHang);
    }

    @Transactional
    public void capNhatTrangThai(Long donHangId, DonHang.TrangThaiDonHang trangThaiMoi) {
        DonHang donHang = donHangRepo.findById(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng: " + donHangId));
        donHang.capNhatTrangThai(trangThaiMoi);
        donHangRepo.save(donHang);
    }
}
