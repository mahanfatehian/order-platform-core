package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShopWindowRequest;
import com.orderprocessing.storeservice.exception.RankingClaimException;
import com.orderprocessing.storeservice.model.ShopWindow;
import com.orderprocessing.storeservice.repository.ShopWindowRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopWindowServiceTest {
    @Mock ShopWindowRepository windows;
    @InjectMocks ShopWindowService service;

    @Test
    void aMissingRowReadsAsTheDefaultShop() {
        when(windows.findById(ShopWindow.SINGLETON_ID)).thenReturn(Optional.empty());
        assertThat(service.read().displayName()).isEqualTo("Shop");
        assertThat(service.read().notice()).isEmpty();
        assertThat(service.read().supportEmail()).isEmpty();
    }

    @Test
    void anAdministratorCanSetTheNotice() {
        when(windows.findById(ShopWindow.SINGLETON_ID)).thenReturn(Optional.empty());
        when(windows.save(org.mockito.ArgumentMatchers.any())).thenAnswer(call -> call.getArgument(0));
        assertThat(service.replace(new ShopWindowRequest("North lamps", "Open today", "shop@example.com")).displayName())
                .isEqualTo("North lamps");
        ArgumentCaptor<ShopWindow> saved = ArgumentCaptor.forClass(ShopWindow.class);
        verify(windows).save(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo(ShopWindow.SINGLETON_ID);
        assertThat(saved.getValue().getNotice()).isEqualTo("Open today");
    }

    @Test
    void aRankingClaimIsRefused() {
        assertThatThrownBy(() -> service.replace(new ShopWindowRequest("The #1 shop", "", "")))
                .isInstanceOf(RankingClaimException.class);
    }
}
