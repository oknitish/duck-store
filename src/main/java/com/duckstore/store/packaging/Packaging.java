package com.duckstore.store.packaging;

import java.util.List;

import com.duckstore.store.enums.PackagingType;
import com.duckstore.store.enums.ProtectionMaterial;

public record Packaging(PackagingType type, List<ProtectionMaterial> protectionMaterials) {

    public Packaging {
        protectionMaterials = List.copyOf(protectionMaterials);
    }
}
