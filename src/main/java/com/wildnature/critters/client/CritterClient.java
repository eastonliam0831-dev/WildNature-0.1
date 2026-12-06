package com.wildnature.critters.client;

import com.wildnature.critters.entity.CritterPlan;
import com.wildnature.critters.entity.CritterTypes;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;

import java.util.Locale;

/** Registers a model layer and a renderer for every body plan. Call from the client initializer. */
public final class CritterClient {
    public static void init() {
        for (CritterPlan plan : CritterPlan.values()) {
            ModelLayerLocation layer = new ModelLayerLocation(
                    Identifier.fromNamespaceAndPath("wildnature", "critter_" + plan.name().toLowerCase(Locale.ROOT)), "main");
            ModelLayerRegistry.registerModelLayer(layer, () -> CritterModel.layer(plan));
            EntityRenderers.register(CritterTypes.type(plan), context -> new CritterRenderer(context, layer));
        }
    }

    private CritterClient() { }
}
