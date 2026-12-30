package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.time.LocalDate;

public record ShiftNoteResponse(LocalDate date, String note, Instant createdAt) {
}
