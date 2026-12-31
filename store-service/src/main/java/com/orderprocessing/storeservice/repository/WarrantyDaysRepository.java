package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.WarrantyDaysRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WarrantyDaysRepository extends JpaRepository<WarrantyDaysRecord, UUID> {
    List<WarrantyDaysRecord> findAllByOrderByUpdatedAtDescProductIdAsc();
}
