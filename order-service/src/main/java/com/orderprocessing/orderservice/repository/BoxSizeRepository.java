package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.BoxSizeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BoxSizeRepository extends JpaRepository<BoxSizeRecord, UUID> {
    List<BoxSizeRecord> findAllByOrderByCreatedAtDescOrderIdAsc();
}
