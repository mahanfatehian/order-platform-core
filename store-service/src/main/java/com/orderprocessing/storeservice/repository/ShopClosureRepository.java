package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.ShopClosure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShopClosureRepository extends JpaRepository<ShopClosure, LocalDate> {
    List<ShopClosure> findAllByOrderByClosedOnAsc();
}
