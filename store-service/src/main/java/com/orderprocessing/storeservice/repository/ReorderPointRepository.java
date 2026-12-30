package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.ReorderPointRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReorderPointRepository extends JpaRepository<ReorderPointRecord, UUID> {
    List<ReorderPointRecord> findAllByOrderByUpdatedAtDescProductIdAsc();
}
