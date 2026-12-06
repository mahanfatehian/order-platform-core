package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.ProductView;
import com.orderprocessing.webui.shop.PictureGapDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PictureGapPageTest {
    @Test
    void thePageListsAnActiveProductWithoutAPicture() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        ProductView bare = new ProductView(UUID.randomUUID(), "Bare", "d", "SKU", BigDecimal.ONE, "Cat", true, 1,
                Instant.now(), Instant.now(), UUID.randomUUID(), null);
        when(client.adminProducts(0, 50, "")).thenReturn(new PageResponse<>(List.of(bare), 0, 50, 1, 1, true, true));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new PictureGapController(client).desk(model)).isEqualTo("admin/catalog/gaps");
        assertThat(((PictureGapDesk) model.getAttribute("desk")).lines()).hasSize(1);
    }
}
