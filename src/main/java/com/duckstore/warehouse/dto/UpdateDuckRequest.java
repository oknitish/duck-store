package com.duckstore.warehouse.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record UpdateDuckRequest(
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @NotNull @PositiveOrZero Integer quantity) {
}