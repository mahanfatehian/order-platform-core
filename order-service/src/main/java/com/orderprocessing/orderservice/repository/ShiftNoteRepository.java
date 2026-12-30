package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.ShiftNoteRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShiftNoteRepository extends JpaRepository<ShiftNoteRecord, LocalDate> {
    List<ShiftNoteRecord> findAllByOrderByNoteDateDesc();
}
