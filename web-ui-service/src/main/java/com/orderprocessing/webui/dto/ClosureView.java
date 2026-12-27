package com.orderprocessing.webui.dto;

import java.time.LocalDate;

public record ClosureView(LocalDate date, String reason) {
}
