package com.orderprocessing.storeservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "shop_closures")
public class ShopClosure {
    @Id
    @Column(name = "closed_on", nullable = false, updatable = false)
    private LocalDate closedOn;

    @Column(name = "reason", nullable = false, length = 80)
    private String reason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
