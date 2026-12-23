package com.duckstore.store.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProtectionMaterial {

    POLYSTYRENE("Polystyrene"),
    BUBBLE_WRAP("Bubble Wrap"),
    MOISTURE_BEADS("Moisture Beads");

    private final String label;
}