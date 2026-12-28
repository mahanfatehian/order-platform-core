package com.orderprocessing.webui.dto;

import java.util.UUID;

public record CareLineView(UUID productId, String line) {
    public CareLineView {
        line = line == null ? "" : line;
    }
}
