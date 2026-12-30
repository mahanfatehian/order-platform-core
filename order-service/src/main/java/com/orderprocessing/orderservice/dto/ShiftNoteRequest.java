package com.orderprocessing.orderservice.dto;

import java.time.LocalDate;

public record ShiftNoteRequest(LocalDate date, String note) {
}
