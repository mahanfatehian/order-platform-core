package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.PickupCodeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PickupCodeRepository extends JpaRepository<PickupCodeRecord, UUID> {
    List<PickupCodeRecord> findAllByOrderByCreatedAtDescOrderIdAsc();
}
