package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.ProductWeightRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductWeightRepository extends JpaRepository<ProductWeightRecord, UUID> {
    List<ProductWeightRecord> findAllByOrderByUpdatedAtDescProductIdAsc();
}
