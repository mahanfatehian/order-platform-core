package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.ProductView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PictureGapDeskTest {
    @Test
    void anActiveProductWithoutAPictureIsListedAndAPicturedProductIsNot() {
        ProductView missing = product("Bare", null, true);
        ProductView pictured = product("Done", UUID.randomUUID(), true);

        PictureGapDesk desk = PictureGapDesk.from(List.of(pictured, missing));

        assertThat(desk.lines()).extracting(PictureGapLine::name).containsExactly("Bare");
    }

    private static ProductView product(String name, UUID pictureId, boolean active) {
        return new ProductView(UUID.randomUUID(), name, "desc", "SKU", BigDecimal.ONE, "Cat", active, 1,
                Instant.now(), Instant.now(), UUID.randomUUID(), pictureId);
    }
}
