package com.wildnature.critters.entity;

import net.fabricmc.api.ModInitializer;

/** Main entrypoint: registers the critter entity types before the registries freeze. */
public final class CritterMain implements ModInitializer {
    @Override
    public void onInitialize() {
        CritterTypes.init();
    }
}
