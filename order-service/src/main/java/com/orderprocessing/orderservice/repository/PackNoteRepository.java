package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.PackNoteRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PackNoteRepository extends JpaRepository<PackNoteRecord, UUID> {
    List<PackNoteRecord> findAllByOrderByCreatedAtDescOrderIdAsc();
}
