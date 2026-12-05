package com.orderprocessing.orderservice.carrier;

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
@Table(name = "carrier_rejections")
public class CarrierRejectionRow {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "tracking_reference", nullable = false, updatable = false, length = 100)
    private String trackingReference;

    @Column(name = "reason", nullable = false, updatable = false, length = 200)
    private String reason;

    @Column(name = "rejected_at", nullable = false, updatable = false)
    private Instant rejectedAt;

    public CarrierRejection toRejection() {
        return new CarrierRejection(orderId, trackingReference, reason, rejectedAt);
    }

    public static CarrierRejectionRow from(CarrierRejection rejection) {
        CarrierRejectionRow row = new CarrierRejectionRow();
        row.setId(UUID.randomUUID());
        row.setOrderId(rejection.orderId());
        row.setTrackingReference(rejection.trackingReference());
        row.setReason(rejection.reason());
        row.setRejectedAt(rejection.rejectedAt());
        return row;
    }
}
