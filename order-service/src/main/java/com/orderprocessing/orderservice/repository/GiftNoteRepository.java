package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.GiftNoteRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GiftNoteRepository extends JpaRepository<GiftNoteRecord, UUID> {
    Optional<GiftNoteRecord> findByOrderId(UUID orderId);

    List<GiftNoteRecord> findAllByCustomerIdOrderByCreatedAtAscIdAsc(UUID customerId);

    List<GiftNoteRecord> findAllByOrderByCreatedAtAscIdAsc();
}
