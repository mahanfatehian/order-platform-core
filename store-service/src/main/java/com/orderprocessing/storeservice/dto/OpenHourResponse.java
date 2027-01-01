package com.orderprocessing.storeservice.dto;

import java.time.Instant;

public record OpenHourResponse(Integer hour, Instant updatedAt) {
}
