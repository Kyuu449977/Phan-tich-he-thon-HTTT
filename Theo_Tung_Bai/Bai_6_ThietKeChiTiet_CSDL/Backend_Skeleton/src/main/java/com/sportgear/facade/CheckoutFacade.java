package com.sportgear.facade;

import com.sportgear.dto.DatHangRequest;
import com.sportgear.dto.KetQuaDatHangDTO;
import com.sportgear.dto.ThanhToanDTO;
import com.sportgear.entity.DonHang;
import com.sportgear.factory.PaymentGateway;
import com.sportgear.factory.PaymentGatewayFactory;
import com.sportgear.service.DonHangService;
import com.sportgear.service.MaGiamGiaService;
import com.sportgear.service.TonKhoService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Facade Pattern: Đơn giản hóa luồng phối hợp giữa Tồn kho, Khuyến mãi, Đơn hàng và Cổng thanh toán.
 */
@Component
public class CheckoutFacade {

    private final TonKhoService tonKhoService;
    private final MaGiamGiaService maGiamGiaService;
    private final DonHangService donHangService;
    private final PaymentGatewayFactory gatewayFactory;

    public CheckoutFacade(TonKhoService tonKhoService,
                          MaGiamGiaService maGiamGiaService,
                          DonHangService donHangService,
                          PaymentGatewayFactory gatewayFactory) {
        this.tonKhoService = tonKhoService;
        this.maGiamGiaService = maGiamGiaService;
        this.donHangService = donHangService;
        this.gatewayFactory = gatewayFactory;
    }

    @Transactional(rollbackFor = Exception.class)
    public KetQuaDatHangDTO datVaThanhToan(DatHangRequest request, Long khachHangId) {
        // 1. Khóa và giữ tồn kho an toàn (tránh bán vượt tồn kho)
        tonKhoService.giuTonKhoAnToan(request.getDanhSachSanPham());

        // 2. Tính tiền giảm giá (nếu có voucher)
        BigDecimal tienGiam = maGiamGiaService.tinhGiamGia(request.getMaVoucher(), request.getTamTinh());

        // 3. Tạo đơn hàng ở trạng thái CHO_THANH_TOAN
        DonHang donHang = donHangService.taoDonHang(khachHangId, request, tienGiam);

        // 4. Factory Method chọn cổng thanh toán (VNPay / MoMo / COD)
        PaymentGateway gateway = gatewayFactory.getGateway(request.getPhuongThucThanhToan());
        ThanhToanDTO thanhToan = gateway.khoiTaoThanhToan(donHang);

        return new KetQuaDatHangDTO(donHang.getMaDon(), donHang.getTongTien(),
                donHang.getTrangThai().name(), thanhToan.getUrlChuyenHuong());
    }
}
