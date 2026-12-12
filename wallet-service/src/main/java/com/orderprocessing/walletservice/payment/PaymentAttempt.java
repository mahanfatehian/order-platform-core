package com.orderprocessing.walletservice.payment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "payment_attempts")
public class PaymentAttempt {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "intent_id", nullable = false, updatable = false)
    private UUID intentId;

    @Column(name = "outcome", nullable = false, length = 16)
    private String outcome;

    @Column(name = "authority", length = 200)
    private String authority;

    @Column(name = "reported_amount")
    private Long reportedAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
