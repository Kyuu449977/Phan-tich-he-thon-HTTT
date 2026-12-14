package com.sportgear.service;

import com.sportgear.dto.ItemDatHangDTO;
import com.sportgear.entity.BienTheSanPham;
import com.sportgear.repository.BienTheSanPhamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class TonKhoService {

    private final BienTheSanPhamRepository bienTheRepo;

    public TonKhoService(BienTheSanPhamRepository bienTheRepo) {
        this.bienTheRepo = bienTheRepo;
    }

    /**
     * Khóa bi quan (PESSIMISTIC_WRITE) theo thứ tự bienTheId tăng dần để tránh Deadlock
     * và ngăn chặn tuyệt đối tình trạng bán vượt tồn kho khi truy cập đồng thời.
     */
    @Transactional
    public void giuTonKhoAnToan(List<ItemDatHangDTO> items) {
        List<ItemDatHangDTO> sorted = items.stream()
                .sorted(Comparator.comparing(ItemDatHangDTO::getBienTheId))
                .toList();

        for (ItemDatHangDTO item : sorted) {
            BienTheSanPham bienThe = bienTheRepo.findByIdForUpdate(item.getBienTheId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biến thể SP: " + item.getBienTheId()));
            bienThe.giuTonKho(item.getSoLuong());
            bienTheRepo.save(bienThe);
        }
    }
}
