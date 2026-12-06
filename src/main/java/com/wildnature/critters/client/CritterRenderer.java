package com.wildnature.critters.client;

import com.wildnature.critters.entity.CritterEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public class CritterRenderer extends MobRenderer<CritterEntity, CritterRenderState, CritterModel> {
    private static final Map<String, Identifier> TEXTURES = new HashMap<>();

    public CritterRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer) {
        super(context, new CritterModel(context.bakeLayer(layer)), 0.1f);
    }

    @Override
    public CritterRenderState createRenderState() {
        return new CritterRenderState();
    }

    @Override
    public void extractRenderState(CritterEntity entity, CritterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.plan = entity.plan;
        state.species = entity.speciesId;
        state.moving = entity.moving;
        state.flying = entity.airborne;
        state.hasWings = entity.hasWings;
    }

    @Override
    public Identifier getTextureLocation(CritterRenderState state) {
        return TEXTURES.computeIfAbsent(state.species,
                id -> Identifier.fromNamespaceAndPath("wildnature", "textures/entity/critter/" + id + ".png"));
    }
}
