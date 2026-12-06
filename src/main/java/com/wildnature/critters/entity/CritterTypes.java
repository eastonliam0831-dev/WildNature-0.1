package com.wildnature.critters.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** One entity type per body plan. Registered at startup so the renderer can be attached. */
public final class CritterTypes {
    private static final Map<CritterPlan, EntityType<CritterEntity>> TYPES = new EnumMap<>(CritterPlan.class);

    public static EntityType<CritterEntity> type(CritterPlan plan) {
        return TYPES.get(plan);
    }

    public static void init() {
        for (CritterPlan p : CritterPlan.values()) {
            ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath("wildnature", "critter_" + p.name().toLowerCase(Locale.ROOT)));
            EntityType<CritterEntity> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                    EntityType.Builder.<CritterEntity>of(CritterEntity::new, MobCategory.MISC)
                            .sized(0.4f, 0.4f)
                            .build(key));
            FabricDefaultAttributeRegistry.register(type, CritterEntity.attributes());
            TYPES.put(p, type);
        }
    }

    private CritterTypes() { }
}
