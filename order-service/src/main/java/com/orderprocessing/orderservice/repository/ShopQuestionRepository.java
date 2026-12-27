package com.orderprocessing.orderservice.repository;

import com.orderprocessing.orderservice.model.ShopQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShopQuestionRepository extends JpaRepository<ShopQuestion, UUID> {
    Optional<ShopQuestion> findByUserIdAndClientToken(UUID userId, String clientToken);

    List<ShopQuestion> findByUserIdOrderByCreatedAtDescIdDesc(UUID userId);

    List<ShopQuestion> findAllByOrderByCreatedAtAscIdAsc();
}
