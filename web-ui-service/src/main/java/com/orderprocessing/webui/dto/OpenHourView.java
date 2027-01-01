package com.orderprocessing.webui.dto;

import java.time.Instant;

public record OpenHourView(Integer hour, Instant updatedAt) {
}
