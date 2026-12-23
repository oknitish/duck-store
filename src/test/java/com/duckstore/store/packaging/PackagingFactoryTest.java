package com.duckstore.store.packaging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.duckstore.store.enums.PackagingType;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.warehouse.enums.DuckSize;

class PackagingFactoryTest {

    private final PackagingFactory factory = new PackagingFactory();

    @ParameterizedTest
    @CsvSource({
        "XLarge, AIR, WOODEN_BOX, POLYSTYRENE",
        "XLarge, LAND, WOODEN_BOX, POLYSTYRENE",
        "XLarge, SEA, WOODEN_BOX, MOISTURE_BEADS|BUBBLE_WRAP",
        "Large, AIR, WOODEN_BOX, POLYSTYRENE",
        "Large, LAND, WOODEN_BOX, POLYSTYRENE",
        "Large, SEA, WOODEN_BOX, MOISTURE_BEADS|BUBBLE_WRAP",
        "Medium, AIR, CARDBOARD_BOX, POLYSTYRENE",
        "Medium, LAND, CARDBOARD_BOX, POLYSTYRENE",
        "Medium, SEA, CARDBOARD_BOX, MOISTURE_BEADS|BUBBLE_WRAP",
        "Small, AIR, PLASTIC_CONTAINER, BUBBLE_WRAP",
        "Small, LAND, PLASTIC_CONTAINER, POLYSTYRENE",
        "Small, SEA, PLASTIC_CONTAINER, MOISTURE_BEADS|BUBBLE_WRAP",
        "XSmall, AIR, PLASTIC_CONTAINER, BUBBLE_WRAP",
        "XSmall, LAND, PLASTIC_CONTAINER, POLYSTYRENE",
        "XSmall, SEA, PLASTIC_CONTAINER, MOISTURE_BEADS|BUBBLE_WRAP"
    })
    void createsCorrectPackaging(DuckSize size, ShippingMode mode,
            PackagingType expectedType, String expectedMaterials) {
        Packaging result = factory.create(size, mode);

        assertEquals(expectedType, result.type());
        assertEquals(List.of(expectedMaterials.split("\\|")),
                result.protectionMaterials().stream().map(Enum::name).toList());
    }
}
