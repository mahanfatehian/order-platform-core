package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.CheckoutSheetRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CheckoutSheetRepository extends JpaRepository<CheckoutSheetRecord, UUID> {
    List<CheckoutSheetRecord> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);

    List<CheckoutSheetRecord> findTop50ByOrderByCreatedAtDesc();
}
