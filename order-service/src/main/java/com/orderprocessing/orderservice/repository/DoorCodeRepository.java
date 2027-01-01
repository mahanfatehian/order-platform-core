package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.DoorCodeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoorCodeRepository extends JpaRepository<DoorCodeRecord, UUID> {
    Optional<DoorCodeRecord> findByOrderId(UUID orderId);

    List<DoorCodeRecord> findAllByCustomerIdOrderByCreatedAtAscIdAsc(UUID customerId);

    List<DoorCodeRecord> findAllByOrderByCreatedAtAscIdAsc();
}
