package com.sportgear.controller;

import com.sportgear.dto.DatHangRequest;
import com.sportgear.dto.KetQuaDatHangDTO;
import com.sportgear.facade.CheckoutFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/don-hang")
public class DatHangController {

    private final CheckoutFacade checkoutFacade;

    public DatHangController(CheckoutFacade checkoutFacade) {
        this.checkoutFacade = checkoutFacade;
    }

    @PostMapping
    public ResponseEntity<KetQuaDatHangDTO> datHang(
            @RequestBody DatHangRequest request,
            @RequestHeader("X-Khach-Hang-Id") Long khachHangId) {
        return ResponseEntity.ok(checkoutFacade.datVaThanhToan(request, khachHangId));
    }
}
