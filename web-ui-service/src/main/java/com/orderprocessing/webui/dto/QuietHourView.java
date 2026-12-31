package com.orderprocessing.webui.dto;

import java.time.Instant;

public record QuietHourView(Integer hour, Instant updatedAt) {
}
