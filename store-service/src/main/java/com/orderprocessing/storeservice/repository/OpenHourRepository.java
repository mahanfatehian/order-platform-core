package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.OpenHourRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OpenHourRepository extends JpaRepository<OpenHourRecord, Integer> {
}
