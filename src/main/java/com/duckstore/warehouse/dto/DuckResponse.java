package com.duckstore.warehouse.dto;

import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;

import java.math.BigDecimal;

public record DuckResponse(
        Integer id,
        DuckColor color,
        DuckSize size,
        BigDecimal price,
        int quantity
) {
}