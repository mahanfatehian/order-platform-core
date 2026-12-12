package com.orderprocessing.gateway.iran;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class IranGatewayBoundaryTest {
    @Test
    void theIranAdapterDoesNotSeeTheLedger() throws Exception {
        Path source = Path.of("src/main/java/com/orderprocessing/gateway/iran/IranSandboxGateway.java");
        String text = Files.readString(source);
        assertThat(text).doesNotContain("LedgerEntryRepository");
        assertThat(text).doesNotContain("WalletRepository");
        assertThat(text).doesNotContain("WalletLedger");
        assertThat(text).doesNotContain("card");
    }
}
