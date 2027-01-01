package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.AskForNameRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AskForNameRepository extends JpaRepository<AskForNameRecord, UUID> {
    List<AskForNameRecord> findAllByOrderByCreatedAtDescOrderIdAsc();
}
