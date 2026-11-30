package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.TaxRateView;
import com.orderprocessing.webui.form.TaxRateForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxDeskControllerTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks TaxDeskController controller;

    @Test
    void thePageShowsTheCurrentIntegerBasisPoints() {
        when(client.taxRate()).thenReturn(new TaxRateView("IR", 0));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.desk(model)).isEqualTo("admin/tax/index");

        assertThat(model.get("country")).isEqualTo("IR");
        assertThat(model.get("rateBps")).isEqualTo(0);
    }

    @Test
    void oneHundredAndOnePercentIsNotSent() {
        TaxRateForm form = new TaxRateForm();
        form.setRateBps(10_001);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        assertThat(controller.update(form, new BeanPropertyBindingResult(form, "form"), redirect))
                .isEqualTo("redirect:/admin/tax");

        verify(client, never()).setTaxRate(org.mockito.ArgumentMatchers.anyInt());
        assertThat(redirect.getFlashAttributes().get("error")).isEqualTo(TaxDeskController.OUT_OF_RANGE);
    }

    @Test
    void savingOneThousandDoesNotTouchAnOrder() {
        TaxRateForm form = new TaxRateForm();
        form.setRateBps(1_000);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        assertThat(controller.update(form, new BeanPropertyBindingResult(form, "form"), redirect))
                .isEqualTo("redirect:/admin/tax");

        verify(client).setTaxRate(1_000);
        verify(client, never()).packOrder(org.mockito.ArgumentMatchers.any());
        verify(client, never()).shipOrder(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        assertThat(TaxDeskController.class.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
        assertThat(TaxDeskController.class.getAnnotation(PreAuthorize.class).value())
                .doesNotContain("WAREHOUSE")
                .doesNotContain("USER");
    }
}
