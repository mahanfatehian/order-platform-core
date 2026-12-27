package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.PriceChange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PriceChangeRepository extends JpaRepository<PriceChange, UUID> {
    List<PriceChange> findAllByOrderByChangedAtDescIdDesc();
}
