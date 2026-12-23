package com.duckstore.store.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.dto.OrderPricingResponse;
import com.duckstore.store.enums.ProtectionMaterial;
import com.duckstore.store.packaging.Packaging;
import com.duckstore.store.pricing.ShippingPricingStrategy;
import com.duckstore.store.pricing.ShippingPricingStrategy.ShippingCost;

@Component
public class PricingCalculator {

    private static final int BULK_DISCOUNT_THRESHOLD = 100;
    private static final BigDecimal BULK_DISCOUNT_RATE = new BigDecimal("0.20");

    public OrderPricingResponse calculate(OrderPricingRequest request, BigDecimal unitPrice, Packaging packaging) {
        int quantity = request.quantity();
        String country = request.country().strip();

        BigDecimal basePrice = round(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        BigDecimal bulkDiscount = calculateBulkDiscount(basePrice, quantity);
        BigDecimal packagingAdjustment = round(basePrice.multiply(packaging.type().getAdjustmentRate()));
        BigDecimal countryCharge = round(basePrice.multiply(getCountryRate(country)));
        ShippingCost shipping = ShippingPricingStrategy.forMode(request.shippingMode()).calculate(quantity);

        BigDecimal totalPrice = round(basePrice.subtract(bulkDiscount).add(packagingAdjustment).add(countryCharge)
                .add(shipping.charge()).subtract(shipping.discount()));

        List<String> protectionMaterials = packaging.protectionMaterials().stream()
                .map(ProtectionMaterial::getLabel).toList();

        return new OrderPricingResponse(request.color(), request.size(), quantity, round(unitPrice), basePrice,
                bulkDiscount, packaging.type().getLabel(), packagingAdjustment, protectionMaterials, country,
                countryCharge, request.shippingMode(), shipping.charge(), shipping.discount(), totalPrice, "USD");
    }

    private BigDecimal calculateBulkDiscount(BigDecimal basePrice, int quantity) {
        return quantity > BULK_DISCOUNT_THRESHOLD ? round(basePrice.multiply(BULK_DISCOUNT_RATE))
                : round(BigDecimal.ZERO);
    }

    private BigDecimal getCountryRate(String country) {
        return switch (country.toUpperCase(Locale.ROOT)) {
            case "USA" -> new BigDecimal("0.18");
            case "BOLIVIA" -> new BigDecimal("0.13");
            case "INDIA" -> new BigDecimal("0.19");
            default -> new BigDecimal("0.15");
        };
    }

    private BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
