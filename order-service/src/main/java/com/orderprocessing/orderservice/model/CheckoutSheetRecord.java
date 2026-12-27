package com.orderprocessing.orderservice.model;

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
@Table(name = "checkout_sheets")
public class CheckoutSheetRecord {
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "goods_rials", nullable = false)
    private long goodsRials;
    @Column(name = "rate_bps", nullable = false)
    private int rateBps;
    @Column(name = "tax_rials", nullable = false)
    private long taxRials;
    @Column(name = "charged_rials", nullable = false)
    private long chargedRials;
    @Column(name = "shortfall_rials", nullable = false)
    private long shortfallRials;
    @Column(name = "minimum_rials", nullable = false)
    private long minimumRials;
    @Column(name = "shop_open", nullable = false)
    private boolean shopOpen;
    @Column(name = "may_place", nullable = false)
    private boolean mayPlace;
    @Column(nullable = false)
    private String problems;
    @Column(nullable = false)
    private String notes;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "courier_note", nullable = false, length = 240)
    private String courierNote = "";
}
