package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.DeliveryAttemptRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttemptRecord, UUID> {
    int countByOrderId(UUID orderId);

    List<DeliveryAttemptRecord> findAllByOrderByCreatedAtAscIdAsc();
}
