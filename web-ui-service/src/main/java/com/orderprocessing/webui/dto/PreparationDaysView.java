package com.orderprocessing.webui.dto;

import java.util.UUID;

public record PreparationDaysView(UUID productId, int days, boolean shown) {
}
