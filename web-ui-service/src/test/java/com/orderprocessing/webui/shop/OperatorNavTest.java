package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OperatorNavTest {
    @Test
    void adminLinksAreUniqueAndDoNotClaimALaunch() {
        List<OperatorLink> links = OperatorNav.admin();

        assertThat(links).hasSize(24);
        assertThat(new HashSet<>(links.stream().map(OperatorLink::path).toList())).hasSize(24);
        assertThat(links).allMatch(link -> !link.rule().toLowerCase().contains("now live"));
        assertThat(links).extracting(OperatorLink::path).contains("/admin/readiness", "/admin/low-stock", "/admin/closures", "/admin/price-journal", "/admin/questions", "/admin/checkout-sheets", "/admin/restock-watches", "/admin/shelf-places", "/admin/care-lines", "/admin/reorder-points", "/admin/damage-reports", "/admin/weights", "/admin/warranties", "/admin/gift-notes", "/admin/shelf-labels", "/admin/quiet-hour", "/admin/preparation-days", "/admin/open-hour");
    }

    @Test
    void aCustomerLinkDoesNotMoveMoney() {
        assertThat(OperatorNav.customer()).extracting(OperatorLink::path).containsExactly("/account/invoices", "/account/questions", "/account/saved", "/account/restock", "/account/damage", "/account/gifts", "/account/pickup", "/account/door");
    }

    @Test
    void aPaidPathIsRejected() {
        assertThatThrownBy(() -> new OperatorLink("/admin/paid", "Paid", "This sets paid."))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
