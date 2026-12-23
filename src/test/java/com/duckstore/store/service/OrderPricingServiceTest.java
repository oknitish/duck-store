package com.duckstore.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.store.packaging.PackagingFactory;
import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;
import com.duckstore.warehouse.repository.DuckRepository;

class OrderPricingServiceTest {

    private final DuckRepository repository = mock(DuckRepository.class);
    private final OrderPricingService service =
            new OrderPricingService(repository, new PricingCalculator(), new PackagingFactory());
    private final OrderPricingRequest request =
            new OrderPricingRequest(DuckColor.Red, DuckSize.XLarge, 150, "India", ShippingMode.AIR);

    @Test
    void usesWarehousePriceAndDoesNotWriteInventory() {
        Duck duck = mock(Duck.class);
        when(duck.getId()).thenReturn(8);
        when(duck.getPrice()).thenReturn(new BigDecimal("120.00"));
        when(repository.findFirstByColorAndSizeAndDeletedFalseAndQuantityGreaterThanEqualOrderByPriceAscIdAsc(
                DuckColor.Red, DuckSize.XLarge, 150)).thenReturn(Optional.of(duck));

        var response = service.calculateOrderPrice(request);

        assertEquals(new BigDecimal("120.00"), response.unitPrice());
        assertEquals(new BigDecimal("23220.00"), response.totalPrice());
        verify(repository).findFirstByColorAndSizeAndDeletedFalseAndQuantityGreaterThanEqualOrderByPriceAscIdAsc(
                DuckColor.Red, DuckSize.XLarge, 150);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void rejectsInsufficientStock() {
        unavailableQuote();
        when(repository.existsByColorAndSizeAndDeletedFalse(DuckColor.Red, DuckSize.XLarge)).thenReturn(true);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.calculateOrderPrice(request));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals("Insufficient warehouse stock", error.getReason());
    }

    @Test
    void returnsNotFoundForUnavailableVariant() {
        unavailableQuote();
        when(repository.existsByColorAndSizeAndDeletedFalse(DuckColor.Red, DuckSize.XLarge)).thenReturn(false);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.calculateOrderPrice(request));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        assertEquals("Requested duck is not available", error.getReason());
    }

    private void unavailableQuote() {
        when(repository.findFirstByColorAndSizeAndDeletedFalseAndQuantityGreaterThanEqualOrderByPriceAscIdAsc(
                DuckColor.Red, DuckSize.XLarge, 150)).thenReturn(Optional.empty());
    }
}
