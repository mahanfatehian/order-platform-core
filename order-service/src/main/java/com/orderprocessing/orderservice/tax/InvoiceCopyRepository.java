package com.orderprocessing.orderservice.tax;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceCopyRepository extends JpaRepository<InvoiceCopyRow, UUID> {
    Optional<InvoiceCopyRow> findByOrderId(UUID orderId);

    List<InvoiceCopyRow> findAllByOrderByCopiedAtDescIdDesc(Pageable pageable);
}
