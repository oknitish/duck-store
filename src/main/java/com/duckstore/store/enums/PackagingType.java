package com.duckstore.store.enums;

import java.math.BigDecimal;

import lombok.Getter;

@Getter
public enum PackagingType {

    WOODEN_BOX("Wooden Box", new BigDecimal("0.05")),
    CARDBOARD_BOX("Cardboard Box", new BigDecimal("-0.01")),
    PLASTIC_CONTAINER("Plastic Container", new BigDecimal("0.10"));

    private final String label;
    private final BigDecimal adjustmentRate;

    PackagingType(String label, BigDecimal adjustmentRate) {
        this.label = label;
        this.adjustmentRate = adjustmentRate;
    }
}