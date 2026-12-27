package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.SavedProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedProductRepository extends JpaRepository<SavedProduct, UUID> {
    Optional<SavedProduct> findByUserIdAndProductId(UUID userId, UUID productId);

    List<SavedProduct> findByUserIdOrderByCreatedAtDescIdDesc(UUID userId);

    void deleteByUserIdAndProductId(UUID userId, UUID productId);
}
