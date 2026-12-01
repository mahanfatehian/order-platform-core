package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxRateDeskTest {
    @Mock TaxRateRepository rates;
    @Mock TaxRateChangeRepository changes;
    @InjectMocks TaxRateService service;

    @Test
    void aMissingRowReadsAsZeroForIran() {
        when(rates.findById(TaxTable.COUNTRY)).thenReturn(Optional.empty());
        TaxRateController controller = new TaxRateController(service);

        Map<String, Object> body = controller.current();

        assertThat(service.current().rateBps()).isZero();
        assertThat(body).containsEntry("country", "IR").containsEntry("rateBps", 0);
    }

    @Test
    void aRateOfOneHundredAndOnePercentIsRejected() {
        TaxRateController controller = new TaxRateController(service);

        assertThatThrownBy(() -> controller.setIran(new TaxRateController.SetTaxRateRequest(10_001), null))
                .isInstanceOf(IllegalArgumentException.class);
        verify(rates, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void aCustomerOrWarehouseRoleCannotSetTheRate() throws Exception {
        Method set = TaxRateController.class.getMethod("setIran", TaxRateController.SetTaxRateRequest.class,
                org.springframework.security.oauth2.jwt.Jwt.class);
        Method read = TaxRateController.class.getMethod("current");

        PreAuthorize setRule = set.getAnnotation(PreAuthorize.class);
        PreAuthorize readRule = read.getAnnotation(PreAuthorize.class);
        assertThat(setRule.value()).isEqualTo("hasRole('ADMIN')");
        assertThat(readRule.value()).isEqualTo("hasRole('ADMIN')");
        assertThat(setRule.value()).doesNotContain("WAREHOUSE").doesNotContain("USER");
        assertThat(set.getAnnotation(PostMapping.class)).isNotNull();
        assertThat(read.getAnnotation(GetMapping.class)).isNotNull();
    }
}
