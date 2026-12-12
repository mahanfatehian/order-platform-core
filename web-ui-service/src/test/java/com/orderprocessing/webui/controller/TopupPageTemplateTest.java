package com.orderprocessing.webui.controller;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class TopupPageTemplateTest {
    @Test
    void theTopupPageAsksForRialsAndNotACard() throws Exception {
        String html = Files.readString(Path.of(
                "src/main/resources/templates/wallet/topup.html"));
        assertThat(html).contains("amountRials");
        assertThat(html).contains("Wallet not charged");
        assertThat(html.toLowerCase()).doesNotContain("name=\"card\"");
        assertThat(html.toLowerCase()).doesNotContain("name=\"pan\"");
        assertThat(html.toLowerCase()).doesNotContain("name=\"cvc\"");
    }
}
