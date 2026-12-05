package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeskLabelTest {
    @Test
    void eachDeskNamesWhatItShowsAndWhatItDoesNotDo() {
        assertThat(DeskLabel.invoices().page()).isEqualTo("Invoice copies");
        assertThat(DeskLabel.rejections().empty()).contains("No carrier rejection");
        assertThat(DeskLabel.kinds().page()).isEqualTo("Mail kinds");
    }
}
