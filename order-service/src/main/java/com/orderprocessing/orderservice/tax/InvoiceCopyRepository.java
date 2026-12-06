package com.orderprocessing.orderservice.tax;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceCopyRepository extends JpaRepository<InvoiceCopyRow, UUID> {
    Optional<InvoiceCopyRow> findByOrderId(UUID orderId);

    List<InvoiceCopyRow> findAllByOrderByCopiedAtDescIdDesc(Pageable pageable);

    @Query("""
            select copy from InvoiceCopyRow copy, TaxInvoice invoice
            where copy.orderId = invoice.orderId and invoice.userId = :userId
            order by copy.copiedAt desc
            """)
    List<InvoiceCopyRow> findOwned(@Param("userId") UUID userId, Pageable pageable);
}
