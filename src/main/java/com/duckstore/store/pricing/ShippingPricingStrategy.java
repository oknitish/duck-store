package com.duckstore.store.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.duckstore.store.enums.ShippingMode;

// Enum-backed Strategy: each shipping mode owns its charge and discount algorithm.
public enum ShippingPricingStrategy {

    AIR {
        @Override
        public ShippingCost calculate(int quantity) {
            BigDecimal charge = new BigDecimal("30.00").multiply(BigDecimal.valueOf(quantity));
            BigDecimal discount = quantity > 1000
                    ? charge.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP)
                    : ZERO;
            return new ShippingCost(charge, discount);
        }
    },
    LAND {
        @Override
        public ShippingCost calculate(int quantity) {
            return new ShippingCost(new BigDecimal("10.00").multiply(BigDecimal.valueOf(quantity)), ZERO);
        }
    },
    SEA {
        @Override
        public ShippingCost calculate(int quantity) {
            return new ShippingCost(new BigDecimal("400.00"), ZERO);
        }
    };

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    public abstract ShippingCost calculate(int quantity);

    public static ShippingPricingStrategy forMode(ShippingMode mode) {
        return switch (mode) {
            case AIR -> AIR;
            case LAND -> LAND;
            case SEA -> SEA;
        };
    }

    public record ShippingCost(BigDecimal charge, BigDecimal discount) {
    }
}
