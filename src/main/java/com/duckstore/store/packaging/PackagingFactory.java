package com.duckstore.store.packaging;

import java.util.List;

import org.springframework.stereotype.Component;

import com.duckstore.store.enums.PackagingType;
import com.duckstore.store.enums.ProtectionMaterial;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.warehouse.enums.DuckSize;

@Component
public class PackagingFactory {

    // Simple Factory: create a complete packaging specification from order attributes.
    public Packaging create(DuckSize size, ShippingMode shippingMode) {
        PackagingType type = switch (size) {
            case XLarge, Large -> PackagingType.WOODEN_BOX;
            case Medium -> PackagingType.CARDBOARD_BOX;
            case Small, XSmall -> PackagingType.PLASTIC_CONTAINER;
        };

        List<ProtectionMaterial> materials = switch (shippingMode) {
            case AIR -> type == PackagingType.PLASTIC_CONTAINER
                    ? List.of(ProtectionMaterial.BUBBLE_WRAP)
                    : List.of(ProtectionMaterial.POLYSTYRENE);
            case LAND -> List.of(ProtectionMaterial.POLYSTYRENE);
            case SEA -> List.of(ProtectionMaterial.MOISTURE_BEADS, ProtectionMaterial.BUBBLE_WRAP);
        };

        return new Packaging(type, materials);
    }
}
