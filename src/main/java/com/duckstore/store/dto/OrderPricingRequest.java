package com.duckstore.store.dto;

import com.duckstore.store.enums.ShippingMode;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OrderPricingRequest(
        @NotNull DuckColor color,
        @NotNull DuckSize size,
        @NotNull @Positive Integer quantity,
        @NotBlank @Size(max = 100) String country,
        @NotNull ShippingMode shippingMode) {
}