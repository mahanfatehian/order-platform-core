package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.model.ShopClosure;
import com.orderprocessing.storeservice.repository.ShopClosureRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopClosureServiceTest {
    private final ShopClosureRepository repository = mock(ShopClosureRepository.class);
    private final ShopClosureService service = new ShopClosureService(repository);

    @Test
    void theSameDateIsStoredOnceAndKeepsTheFirstReason() {
        LocalDate friday = LocalDate.parse("2026-12-18");
        when(repository.findById(friday)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

        ShopClosure first = service.add(friday, "  Public holiday ");
        assertThat(first.getReason()).isEqualTo("Public holiday");
        assertThat(first.getCreatedAt()).isNotNull();

        when(repository.findById(friday)).thenReturn(Optional.of(first));
        ShopClosure second = service.add(friday, "Another reason");

        assertThat(second).isSameAs(first);
        assertThat(second.getReason()).isEqualTo("Public holiday");
        verify(repository, times(1)).save(any());
    }

    @Test
    void removingAMissingDateIsANoOp() {
        LocalDate friday = LocalDate.parse("2026-12-18");
        when(repository.findById(friday)).thenReturn(Optional.empty());

        service.remove(friday);

        verify(repository, never()).delete(any());
    }

    @Test
    void theListReadsOnlyAndKeepsStoredOrder() {
        ShopClosure friday = closure(LocalDate.parse("2026-12-18"), "Holiday");
        when(repository.findAllByOrderByClosedOnAsc()).thenReturn(List.of(friday));

        assertThat(service.list()).containsExactly(friday);
        assertThat(service.dates()).containsExactly(friday.getClosedOn());
        verify(repository, never()).save(any());
    }

    private static ShopClosure closure(LocalDate date, String reason) {
        ShopClosure closure = new ShopClosure();
        closure.setClosedOn(date);
        closure.setReason(reason);
        return closure;
    }
}
