package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.CheckoutSheetLineRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CheckoutSheetLineRepository extends JpaRepository<CheckoutSheetLineRecord, UUID> {
    List<CheckoutSheetLineRecord> findBySheetId(UUID sheetId);
}
