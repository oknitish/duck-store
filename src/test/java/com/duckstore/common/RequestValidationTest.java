package com.duckstore.common;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.UpdateDuckRequest;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class RequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    @Test
    void requiresAllFields() {
        assertEquals(Set.of("color", "size", "price", "quantity"),
                invalidFields(new AddDuckRequest(null, null, null, null)));
        assertEquals(Set.of("price", "quantity"), invalidFields(new UpdateDuckRequest(null, null)));
        assertEquals(Set.of("color", "size", "quantity", "country", "shippingMode"),
                invalidFields(new OrderPricingRequest(null, null, null, null, null)));
    }

    @ParameterizedTest
    @CsvSource({"0.00", "-1.00", "1.001", "10000000000.00"})
    void rejectsInvalidPrice(String price) {
        BigDecimal value = new BigDecimal(price);
        assertTrue(invalidFields(new AddDuckRequest(DuckColor.Red, DuckSize.Large, value, 1)).contains("price"));
        assertTrue(invalidFields(new UpdateDuckRequest(value, 1)).contains("price"));
    }

    @Test
    void addingAndQuotingRequirePositiveQuantityButEditingAllowsZero() {
        BigDecimal price = new BigDecimal("0.01");
        assertTrue(invalidFields(new AddDuckRequest(DuckColor.Red, DuckSize.Large, price, 0)).contains("quantity"));
        assertTrue(invalidFields(new AddDuckRequest(DuckColor.Red, DuckSize.Large, price, -1)).contains("quantity"));
        assertTrue(invalidFields(new UpdateDuckRequest(price, -1)).contains("quantity"));
        assertTrue(invalidFields(new UpdateDuckRequest(price, 0)).isEmpty());
        assertTrue(invalidFields(new AddDuckRequest(DuckColor.Red, DuckSize.Large, price, 1)).isEmpty());

        assertTrue(invalidFields(new OrderPricingRequest(DuckColor.Red, DuckSize.Large, 0,
                "India", ShippingMode.AIR)).contains("quantity"));
        assertTrue(invalidFields(new OrderPricingRequest(DuckColor.Red, DuckSize.Large, -1,
                "India", ShippingMode.AIR)).contains("quantity"));
    }

    @Test
    void requiresNonBlankCountryWithinLengthLimit() {
        assertTrue(invalidFields(new OrderPricingRequest(DuckColor.Red, DuckSize.Large, 1,
                "   ", ShippingMode.AIR)).contains("country"));
        assertTrue(invalidFields(new OrderPricingRequest(DuckColor.Red, DuckSize.Large, 1,
                "A".repeat(101), ShippingMode.AIR)).contains("country"));
        assertTrue(invalidFields(new OrderPricingRequest(DuckColor.Red, DuckSize.Large, 1,
                "India", ShippingMode.AIR)).isEmpty());
    }

    private Set<String> invalidFields(Object request) {
        return validator.validate(request).stream().map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
