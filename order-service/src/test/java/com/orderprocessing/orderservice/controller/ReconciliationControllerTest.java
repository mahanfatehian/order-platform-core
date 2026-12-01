package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.ReconciliationReport;
import com.orderprocessing.orderservice.dto.ReconciliationRow;
import com.orderprocessing.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReconciliationControllerTest {
    @Mock OrderService orders;

    @Test
    void inspectIsAdminAndDoesNotRunTheMutator() throws Exception {
        ReconciliationController controller = new ReconciliationController(orders, Duration.ofMinutes(10), 50);
        ReconciliationRow row = new ReconciliationRow(UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", "CAPTURE_OWED");
        when(orders.inspectOpenWalletHolds(any(), eq(50))).thenReturn(List.of(row));

        ReconciliationReport report = controller.inspect();

        assertThat(report.rows()).containsExactly(row);
        verify(orders, never()).reconcileOpenWalletHolds(any(), anyInt());
        Method inspect = ReconciliationController.class.getMethod("inspect");
        assertThat(inspect.getAnnotation(GetMapping.class)).isNotNull();
        assertThat(inspect.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
        assertThat(inspect.getAnnotation(PostMapping.class)).isNull();
    }

    @Test
    void runCallsReconcileOpenWalletHoldsOnceAndAddsNoCaptureKey() throws Exception {
        ReconciliationController controller = new ReconciliationController(orders, Duration.ofMinutes(10), 50);
        when(orders.reconcileOpenWalletHolds(any(Instant.class), eq(50))).thenReturn(3);

        assertThat(controller.run()).containsEntry("acted", 3);

        verify(orders).reconcileOpenWalletHolds(any(Instant.class), eq(50));
        verify(orders, never()).inspectOpenWalletHolds(any(), anyInt());
        Method run = ReconciliationController.class.getMethod("run");
        assertThat(run.getAnnotation(PostMapping.class).value()).containsExactly("/run");
        assertThat(run.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
        assertThat(OrderService.class.getMethod("reconcileOpenWalletHolds", Instant.class, int.class)).isNotNull();
    }
}
