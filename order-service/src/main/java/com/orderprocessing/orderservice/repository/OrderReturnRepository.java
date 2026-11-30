package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.OrderReturn;
import com.orderprocessing.orderservice.model.ReturnStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderReturnRepository extends JpaRepository<OrderReturn, UUID> {
    Optional<OrderReturn> findByOrderId(UUID orderId);

    List<OrderReturn> findByStatusOrderByRequestedAtAsc(ReturnStatus status, Pageable pageable);
}
