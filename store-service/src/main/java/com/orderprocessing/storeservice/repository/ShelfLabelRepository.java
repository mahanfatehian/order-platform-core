package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.ShelfLabelRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShelfLabelRepository extends JpaRepository<ShelfLabelRecord, UUID> {
    List<ShelfLabelRecord> findAllByOrderByUpdatedAtDescProductIdAsc();
}
