package com.orderprocessing.orderservice.model;

import java.util.UUID;
import java.time.Instant;
import java.util.List;
import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {

    public enum Status {
        PENDING, CONFIRMED, PACKAGED, SHIPPED, DELIVERED, CANCELLED, FAILED
    }

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "tracking_reference", length = 100)
    private String trackingReference;

    @Column(name = "ship_recipient", length = 200)
    private String shipRecipient;

    @Column(name = "ship_line1", length = 200)
    private String shipLine1;

    @Column(name = "ship_line2", length = 200)
    private String shipLine2;

    @Column(name = "ship_city", length = 100)
    private String shipCity;

    @Column(name = "ship_region", length = 100)
    private String shipRegion;

    @Column(name = "ship_postal_code", length = 20)
    private String shipPostalCode;

    @Column(name = "ship_phone", length = 32)
    private String shipPhone;

    @Column(name = "ship_country", length = 2)
    private String shipCountry;

    @Column(name = "wallet_hold_id")
    private UUID walletHoldId;

    @Column(name = "wallet_amount_minor")
    private Long walletAmountMinor;

    @Column(name = "wallet_capture_entry_id")
    private UUID walletCaptureEntryId;

    @Column(name = "tax_rate_bps", nullable = false)
    private Integer taxRateBps = 0;

    @Column(name = "tax_amount_minor", nullable = false)
    private Long taxAmountMinor = 0L;

    @Column(name = "return_days_snapshot", nullable = false)
    private Integer returnDaysSnapshot = 30;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "courier_note", nullable = false, length = 240)
    private String courierNote = "";

    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Paged listings load orders through a {@code Specification}, which cannot
     * join-fetch without moving pagination into memory. Batching the lazy
     * collection keeps pagination in the database while resolving the items of
     * a whole page in a single {@code IN (...)} query instead of one per order.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 100)
    private List<OrderItem> items = new java.util.ArrayList<>();

    public boolean hasCompleteShipSnapshot() {
        return present(shipRecipient) && present(shipLine1) && present(shipCity)
                && present(shipRegion) && present(shipPostalCode) && present(shipPhone)
                && "IR".equals(shipCountry);
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}

