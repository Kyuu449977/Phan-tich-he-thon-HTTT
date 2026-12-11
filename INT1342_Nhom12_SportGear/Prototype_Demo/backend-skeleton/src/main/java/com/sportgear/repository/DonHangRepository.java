package com.sportgear.repository;

import com.sportgear.entity.DonHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonHangRepository extends JpaRepository<DonHang, Long> {
    Optional<DonHang> findByMaDon(String maDon);
}
