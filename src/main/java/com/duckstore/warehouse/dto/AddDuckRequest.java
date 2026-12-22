package com.duckstore.warehouse.dto;

import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AddDuckRequest(

        @NotNull
        DuckColor color,

        @NotNull
        DuckSize size,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @NotNull
        @Positive
        Integer quantity

) {
}