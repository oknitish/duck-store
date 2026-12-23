package com.duckstore.store.dto;

import java.math.BigDecimal;
import java.util.List;

import com.duckstore.store.enums.ShippingMode;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;

public record OrderPricingResponse(
        DuckColor color,
        DuckSize size,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal basePrice,
        BigDecimal bulkDiscount,
        String packagingType,
        BigDecimal packagingAdjustment,
        List<String> protectionMaterials,
        String country,
        BigDecimal countryCharge,
        ShippingMode shippingMode,
        BigDecimal shippingCharge,
        BigDecimal shippingDiscount,
        BigDecimal totalPrice,
        String currency) {
}