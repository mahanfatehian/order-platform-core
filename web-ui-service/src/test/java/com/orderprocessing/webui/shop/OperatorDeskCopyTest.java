package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class OperatorDeskCopyTest {
    @Test
    void theDesksSayWhatTheyDoNotDo() throws Exception {
        Path root = root();
        String tax = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/tax/index.html"));
        String slip = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/warehouse/slip.html"));
        String journal = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/inventory/receipts.html"));
        String wallet = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/wallet/index.html"));
        String sheet = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/delivery/sheet.html"));
        String warehouse = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/warehouse/index.html"));
        String delivery = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/delivery/index.html"));
        String inventory = Files.readString(root.resolve("web-ui-service/src/main/resources/templates/admin/inventory/list.html"));

        assertThat(tax).contains("does not name a tax authority");
        assertThat(tax).contains("does not change orders already placed");
        assertThat(slip).contains("does not ship");
        assertThat(slip).contains("does not name a carrier price");
        assertThat(journal).contains("does not receive stock");
        assertThat(journal).contains("does not change reserved quantity");
        assertThat(journal).doesNotContain("<form");
        assertThat(wallet).contains("Unavailable, not spent");
        assertThat(wallet).contains("no top-up");
        assertThat(wallet).doesNotContain("Top up");
        assertThat(sheet).contains("does not ship or deliver");
        assertThat(sheet).contains("does not add a rate");
        assertThat(sheet).doesNotContain("method=\"post\"");
        assertThat(warehouse).contains("/slip");
        assertThat(delivery).contains("/sheet");
        assertThat(inventory).contains("/admin/inventory/receipts");
    }

    private static Path root() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.isDirectory(dir.resolve("web-ui-service"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("repo root not found");
    }
}
