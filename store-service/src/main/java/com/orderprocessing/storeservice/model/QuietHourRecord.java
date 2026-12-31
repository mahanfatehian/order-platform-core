package com.orderprocessing.storeservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "quiet_hours")
public class QuietHourRecord {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "hour", nullable = false)
    private int hour;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
