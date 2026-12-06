package com.wildnature.critters.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * A purely client-side critter. It is never sent by a server and never saved. WildNature's simulation moves it
 * every tick; this class only carries the data the renderer needs.
 */
public class CritterEntity extends PathfinderMob {
    public String speciesId = "";
    public CritterPlan plan = CritterPlan.BUTTERFLY;
    public boolean moving, airborne, hasWings;

    public CritterEntity(EntityType<? extends CritterEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setNoAi(true);
        this.setSilent(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.1)
                .add(Attributes.SCALE, 1.0);
    }

    @Override
    public boolean isPickable() {
        return false;   // the crosshair passes straight through critters
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void registerGoals() {
        // no goals: the client-side simulation drives movement
    }
}
