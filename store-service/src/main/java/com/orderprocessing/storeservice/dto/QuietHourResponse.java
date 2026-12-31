package com.orderprocessing.storeservice.dto;

import java.time.Instant;

public record QuietHourResponse(Integer hour, Instant updatedAt) {
}
