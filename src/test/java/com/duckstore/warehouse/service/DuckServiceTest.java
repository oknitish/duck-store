package com.duckstore.warehouse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.UpdateDuckRequest;
import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;
import com.duckstore.warehouse.repository.DuckRepository;

class DuckServiceTest {

    private final DuckRepository repository = mock(DuckRepository.class);
    private final DuckService service = new DuckService(repository);
    private final BigDecimal price = new BigDecimal("100.00");

    @Test
    void delegatesAdditionToAtomicUpsertAndReturnsPersistedQuantity() {
        Duck duck = mock(Duck.class);
        when(duck.getId()).thenReturn(13);
        when(duck.getColor()).thenReturn(DuckColor.Yellow);
        when(duck.getSize()).thenReturn(DuckSize.XLarge);
        when(duck.getPrice()).thenReturn(price);
        when(duck.getQuantity()).thenReturn(300);
        when(repository.findByColorAndSizeAndPriceAndDeletedFalse(
                DuckColor.Yellow, DuckSize.XLarge, price)).thenReturn(Optional.of(duck));

        var result = service.addDuck(new AddDuckRequest(DuckColor.Yellow, DuckSize.XLarge, price, 200));

        assertEquals(13, result.id());
        assertEquals(300, result.quantity());
        verify(repository).addOrMergeDuck("Yellow", "XLarge", price, 200);
        verify(repository).findByColorAndSizeAndPriceAndDeletedFalse(DuckColor.Yellow, DuckSize.XLarge, price);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void reportsAdditionConstraintConflict() {
        doThrow(new DataIntegrityViolationException("quantity overflow"))
                .when(repository).addOrMergeDuck("Yellow", "XLarge", price, 200);

        var error = assertThrows(ResponseStatusException.class,
                () -> service.addDuck(new AddDuckRequest(DuckColor.Yellow, DuckSize.XLarge, price, 200)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void delegatesAscendingAndDescendingSorting() {
        when(repository.findAllByDeletedFalseOrderByQuantityAsc()).thenReturn(List.of());
        when(repository.findAllByDeletedFalseOrderByQuantityDesc()).thenReturn(List.of());

        assertTrue(service.getAllDucks("ASC").isEmpty());
        assertTrue(service.getAllDucks("desc").isEmpty());
        verify(repository).findAllByDeletedFalseOrderByQuantityAsc();
        verify(repository).findAllByDeletedFalseOrderByQuantityDesc();
    }

    @Test
    void rejectsInvalidSortDirectionWithoutQueryingDatabase() {
        var error = assertThrows(ResponseStatusException.class, () -> service.getAllDucks("invalid"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void editSetsAbsoluteQuantityAndUsesRowLock() {
        Duck duck = mock(Duck.class);
        when(repository.findActiveForUpdate(8)).thenReturn(Optional.of(duck));

        service.updateDuck(8, new UpdateDuckRequest(price, 200));

        verify(repository).findActiveForUpdate(8);
        verify(duck).updateInventory(price, 200);
        verify(repository).flush();
    }

    @Test
    void reportsDuplicateEditConflict() {
        Duck duck = mock(Duck.class);
        when(repository.findActiveForUpdate(8)).thenReturn(Optional.of(duck));
        doThrow(new DataIntegrityViolationException("duplicate key")).when(repository).flush();

        var error = assertThrows(ResponseStatusException.class,
                () -> service.updateDuck(8, new UpdateDuckRequest(price, 200)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void deleteMarksRecordRatherThanRemovingIt() {
        Duck duck = mock(Duck.class);
        when(repository.findActiveForUpdate(8)).thenReturn(Optional.of(duck));

        service.deleteDuck(8);

        verify(duck).markDeleted();
        verify(repository).findActiveForUpdate(8);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void updateAndDeleteReturnNotFoundForMissingOrDeletedId() {
        when(repository.findActiveForUpdate(8)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.updateDuck(8, new UpdateDuckRequest(price, 200))).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.deleteDuck(8)).getStatusCode());
    }
}
