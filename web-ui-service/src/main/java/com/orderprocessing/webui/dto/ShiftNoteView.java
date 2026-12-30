package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.time.LocalDate;

public record ShiftNoteView(LocalDate date, String note, Instant createdAt) {
}
