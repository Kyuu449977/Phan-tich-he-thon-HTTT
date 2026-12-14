package com.sportgear.factory;

import com.sportgear.dto.ThanhToanDTO;
import com.sportgear.entity.DonHang;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Giao diện chung cho các cổng thanh toán (Khái quát hóa từ UC2).
 */
public interface PaymentGateway {
    ThanhToanDTO khoiTaoThanhToan(DonHang donHang);
    boolean xacThucWebhook(Map<String, String> payload);
}

/**
 * Factory Method Pattern: Đóng gói logic khởi tạo cổng thanh toán theo cấu hình.
 */
@Component
class PaymentGatewayFactory {
    private final Map<String, PaymentGateway> gatewayMap;

    public PaymentGatewayFactory(Map<String, PaymentGateway> gatewayMap) {
        this.gatewayMap = gatewayMap;
    }

    public PaymentGateway getGateway(String phuongThuc) {
        PaymentGateway gateway = gatewayMap.get(phuongThuc.toUpperCase());
        if (gateway == null) {
            throw new IllegalArgumentException("Phương thức thanh toán không được hỗ trợ: " + phuongThuc);
        }
        return gateway;
    }
}

@Service("VNPAY")
class VnPayGateway implements PaymentGateway {
    @Override
    public ThanhToanDTO khoiTaoThanhToan(DonHang donHang) {
        return new ThanhToanDTO("VNPAY", "https://sandbox.vnpayment.vn/pay?order=" + donHang.getMaDon());
    }

    @Override
    public boolean xacThucWebhook(Map<String, String> payload) {
        return payload.containsKey("vnp_SecureHash");
    }
}

@Service("MOMO")
class MoMoGateway implements PaymentGateway {
    @Override
    public ThanhToanDTO khoiTaoThanhToan(DonHang donHang) {
        return new ThanhToanDTO("MOMO", "https://test-payment.momo.vn/pay?order=" + donHang.getMaDon());
    }

    @Override
    public boolean xacThucWebhook(Map<String, String> payload) {
        return payload.containsKey("signature");
    }
}

@Service("COD")
class CodPaymentHandler implements PaymentGateway {
    @Override
    public ThanhToanDTO khoiTaoThanhToan(DonHang donHang) {
        return new ThanhToanDTO("COD", null);
    }

    @Override
    public boolean xacThucWebhook(Map<String, String> payload) {
        return true;
    }
}
