package com.orderprocessing.orderservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "checkout_sheet_lines")
public class CheckoutSheetLineRecord {
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;
    @Column(name = "sheet_id", nullable = false)
    private UUID sheetId;
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(nullable = false)
    private int quantity;
    @Column(name = "line_rials", nullable = false)
    private long lineRials;
    @Column(nullable = false)
    private String problems;
}
