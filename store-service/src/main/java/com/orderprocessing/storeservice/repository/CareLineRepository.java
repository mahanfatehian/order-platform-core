package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.CareLineRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CareLineRepository extends JpaRepository<CareLineRecord, UUID> {
}
