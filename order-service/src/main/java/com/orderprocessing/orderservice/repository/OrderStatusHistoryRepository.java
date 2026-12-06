package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.OrderStatusHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, UUID> {
    List<OrderStatusHistory> findByOrderIdOrderByRecordedAtAsc(UUID orderId);

    List<OrderStatusHistory> findAllByOrderByRecordedAtDesc(Pageable pageable);
}
