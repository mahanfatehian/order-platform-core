package com.orderprocessing.orderservice.carrier;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CarrierRejectionRepository extends JpaRepository<CarrierRejectionRow, UUID> {
    List<CarrierRejectionRow> findAllByOrderByRejectedAtDescIdDesc(Pageable pageable);
}
