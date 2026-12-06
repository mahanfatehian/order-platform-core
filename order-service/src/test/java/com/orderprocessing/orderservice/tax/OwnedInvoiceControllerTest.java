package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OwnedInvoiceControllerTest {
    @Test
    void theCustomerReadsOnlyTheirCopies() {
        UUID userId = UUID.randomUUID();
        InvoiceCopyService copies = mock(InvoiceCopyService.class);
        InvoiceCopyPage page = new InvoiceCopyPage(List.of(), false);
        when(copies.owned(userId)).thenReturn(page);
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").claim("userId", userId.toString()).build();

        assertThat(new OwnedInvoiceController(copies).mine(jwt)).isSameAs(page);
        verify(copies).owned(userId);
    }
}
