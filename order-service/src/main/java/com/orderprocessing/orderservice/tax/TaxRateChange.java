package com.orderprocessing.orderservice.tax;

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
@Table(name = "tax_rate_changes")
public class TaxRateChange {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "country", nullable = false, length = 2)
    private String country;

    @Column(name = "previous_bps", nullable = false)
    private int previousBps;

    @Column(name = "next_bps", nullable = false)
    private int nextBps;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;
}
