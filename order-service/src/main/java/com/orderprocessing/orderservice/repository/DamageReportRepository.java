package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.DamageReportRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DamageReportRepository extends JpaRepository<DamageReportRecord, UUID> {
    Optional<DamageReportRecord> findByOrderId(UUID orderId);

    List<DamageReportRecord> findAllByCustomerIdOrderByCreatedAtAscIdAsc(UUID customerId);

    List<DamageReportRecord> findAllByOrderByCreatedAtAscIdAsc();
}
