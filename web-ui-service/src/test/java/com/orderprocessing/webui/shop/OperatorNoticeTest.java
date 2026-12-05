package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OperatorNoticeTest {
    @Test
    void aNoticeKeepsTheTitleAndDoesNotClaimALaunch() {
        OperatorNotice notice = new OperatorNotice(" Invoice copies ", "A copy does not issue an invoice.");

        assertThat(notice.title()).isEqualTo("Invoice copies");
        assertThat(notice.body()).contains("does not issue");
    }

    @Test
    void aLaunchClaimIsRejected() {
        assertThatThrownBy(() -> new OperatorNotice("Shop", "The shop is now live."))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("launch");
    }
}
