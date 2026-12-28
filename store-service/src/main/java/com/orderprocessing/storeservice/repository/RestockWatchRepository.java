package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.RestockWatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestockWatchRepository extends JpaRepository<RestockWatchRecord, UUID> {
    Optional<RestockWatchRecord> findByUserIdAndProductId(UUID userId, UUID productId);

    List<RestockWatchRecord> findByUserIdOrderByCreatedAtDescIdDesc(UUID userId);

    List<RestockWatchRecord> findAllByOrderByCreatedAtAscIdAsc();

    void deleteByUserIdAndProductId(UUID userId, UUID productId);
}
