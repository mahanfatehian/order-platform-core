package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.InvoiceCopyPageView;
import com.orderprocessing.webui.dto.InvoiceCopyView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceCopyMapperTest {
    @Test
    void aCopyThatDoesNotAddUpIsLeftOffTheDesk() {
        InvoiceCopyView bad = new InvoiceCopyView(UUID.randomUUID(), 1000L, 0, 1L, 1000L);
        InvoiceCopyView good = new InvoiceCopyView(UUID.randomUUID(), 29L, 0, 0L, 29L);

        InvoiceCopyDesk desk = InvoiceCopyMapper.toDesk(new InvoiceCopyPageView(List.of(bad, good), false));

        assertThat(desk.lines()).hasSize(1);
        assertThat(desk.lines().getFirst().chargedMinor()).isEqualTo(29L);
    }

    @Test
    void aMissingPageIsAnEmptyDesk() {
        assertThat(InvoiceCopyMapper.toDesk(null).empty()).isTrue();
    }
}
