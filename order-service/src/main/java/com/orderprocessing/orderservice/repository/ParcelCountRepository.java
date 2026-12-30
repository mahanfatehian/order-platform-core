package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.ParcelCountRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ParcelCountRepository extends JpaRepository<ParcelCountRecord, UUID> {
    List<ParcelCountRecord> findAllByOrderByCreatedAtDescOrderIdAsc();
}
