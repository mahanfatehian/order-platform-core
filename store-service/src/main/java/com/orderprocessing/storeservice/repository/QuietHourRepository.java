package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.QuietHourRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuietHourRepository extends JpaRepository<QuietHourRecord, Integer> {
}
