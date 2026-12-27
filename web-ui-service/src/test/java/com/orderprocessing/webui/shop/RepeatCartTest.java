package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RepeatCartTest {
    @Test
    void onlyAcceptedLinesAreCopied() {
        UUID kept = UUID.randomUUID();
        UUID dropped = UUID.randomUUID();
        var quantities = RepeatCart.quantities(List.of(
                new BuyAgain.Pick(kept, 2, null),
                new BuyAgain.Pick(dropped, 0, "Lamp: no picture")));
        assertThat(quantities).containsOnlyKeys(kept);
        assertThat(RepeatCart.firstSkip(List.of(new BuyAgain.Pick(dropped, 0, "skipped")))).isEqualTo("skipped");
    }
}
