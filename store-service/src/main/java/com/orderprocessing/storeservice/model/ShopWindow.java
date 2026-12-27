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
@Table(name = "shop_window")
public class ShopWindow {
    public static final short SINGLETON_ID = 1;

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private short id = SINGLETON_ID;

    @Column(name = "display_name", nullable = false, length = 80)
    private String displayName;

    @Column(name = "notice", nullable = false, length = 400)
    private String notice;

    @Column(name = "support_email", nullable = false, length = 120)
    private String supportEmail = "";

    @Column(name = "open_days", nullable = false, length = 40)
    private String openDays = com.orderprocessing.storeservice.shop.ShopHours.EVERY_DAY;

    @Column(name = "return_days", nullable = false)
    private int returnDays = com.orderprocessing.storeservice.shop.ReturnDays.DEFAULT;

    @Column(name = "min_order_rials", nullable = false)
    private long minOrderRials;

    @Column(name = "max_units", nullable = false)
    private int maxUnits;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
