package com.wildnature.critters.client;

import com.wildnature.critters.entity.CritterPlan;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CritterRenderState extends LivingEntityRenderState {
    public CritterPlan plan = CritterPlan.BUTTERFLY;
    public String species = "";
    public boolean moving, flying, hasWings;
    public int frame;
}
