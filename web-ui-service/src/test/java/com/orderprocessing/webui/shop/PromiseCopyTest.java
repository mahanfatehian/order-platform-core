package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PromiseCopyTest {
    @Test
    void aClosedFridayNamesSaturday() {
        List<String> lines = PromiseCopy.lines("SAT", 0, true, LocalDate.parse("2026-12-18"));
        assertThat(lines.get(0)).contains("Saturday");
        assertThat(lines).anyMatch(line -> line.contains("does not take a return"));
    }

    @Test
    void anOpenShelfSaysItIsOpen() {
        assertThat(PromiseCopy.lines("FRI", 30, true, LocalDate.parse("2026-12-18")).get(0))
                .isEqualTo("Open today.");
    }
}
