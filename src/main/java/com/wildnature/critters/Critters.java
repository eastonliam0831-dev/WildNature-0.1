package com.wildnature.critters;

import com.wildnature.config.WNConfig;
import com.wildnature.config.WNConfig.SpeciesConfig;
import com.wildnature.config.WNConfig.TimeMode;
import com.wildnature.critters.entity.CritterEntity;
import com.wildnature.critters.entity.CritterPlan;
import com.wildnature.critters.entity.CritterTypes;
import com.wildnature.fx.Budget;
import com.wildnature.fx.Env;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

/**
 * WildNature: Cosy Critters Expansion (v2).
 *
 * Small creatures simulated on the client and drawn with particles: a body dot, an optional accent dot, and a pair
 * of flapping wing dots oriented to the direction of travel. They are not entities, so nothing is registered,
 * nothing is sent to a server and Cosy Critters content is never touched.
 */
public final class Critters {
    public enum Style { FLY_FLOWER, FLY_WATER, FLY_FLOAT, CRAWL, HOP, SWIM, SKATE, GLOW_CAVE }

    /** color = body dot, accent = second dot behind the body (0 = none), wing = wing dots (0 = none). */
    public record Def(String id, String name, int color, int accent, int wing, float size, Style style,
                      TimeMode time, int max, double speed, boolean needsFlowers, boolean prefersLeaves,
                      boolean rainSensitive, boolean glow, boolean needsRain, Predicate<Holder<Biome>> habitat) { }

    public static final List<Def> DEFS = new ArrayList<>();

    private static Predicate<Holder<Biome>> any() { return b -> true; }
    private static Predicate<Holder<Biome>> flowery() {
        return b -> Env.meadow(b) || Env.forest(b) || b.is(net.minecraft.world.level.biome.Biomes.SAVANNA);
    }
    private static Predicate<Holder<Biome>> notFrozen() { return b -> !Env.snowy(b) && !Env.arid(b); }

    private static void add(String id, String name, int color, int accent, int wing, float size, Style style,
                            TimeMode time, int max, double speed, boolean flowers, boolean leaves, boolean rainSens,
                            boolean glow, boolean needsRain, Predicate<Holder<Biome>> hab) {
        DEFS.add(new Def(id, name, color, accent, wing, size, style, time, max, speed, flowers, leaves, rainSens, glow, needsRain, hab));
    }

    static {
        final TimeMode D = TimeMode.DAY, N = TimeMode.NIGHT, B = TimeMode.BOTH;
        // butterflies: dark body, coloured wings
        add("monarch", "Monarch Butterfly", 0x2A1A10, 0, 0xE8751A, 0.55f, Style.FLY_FLOWER, D, 8, 0.9, true, false, true, false, false, flowery());
        add("blue_butterfly", "Blue Butterfly", 0x1A2A40, 0, 0x3C8CFF, 0.5f, Style.FLY_FLOWER, D, 8, 0.9, true, false, true, false, false, flowery());
        add("yellow_butterfly", "Yellow Butterfly", 0x3A3010, 0, 0xF5E04A, 0.5f, Style.FLY_FLOWER, D, 8, 0.9, true, false, true, false, false, flowery());
        add("firefly", "Firefly", 0xC8FF5A, 0, 0, 0.5f, Style.FLY_FLOAT, N, 12, 0.35, false, false, false, true, false, b -> Env.forest(b) || Env.swamp(b) || Env.meadow(b));
        add("ladybug", "Ladybug", 0xD92B2B, 0x1A1A1A, 0, 0.3f, Style.CRAWL, D, 6, 0.25, false, true, true, false, false, notFrozen());
        add("honeybee", "Honeybee", 0xF2B825, 0x1A1A1A, 0xEAF6FF, 0.4f, Style.FLY_FLOWER, D, 6, 1.4, true, false, true, false, false, flowery());
        add("bumblebee", "Bumblebee", 0xC98A12, 0x1A1A1A, 0xE0EEFA, 0.5f, Style.FLY_FLOWER, D, 5, 1.1, true, false, true, false, false, flowery());
        add("dragonfly", "Dragonfly", 0x2FB5C9, 0x1D7F94, 0xDDF4FF, 0.4f, Style.FLY_WATER, D, 6, 1.5, false, false, true, false, false, notFrozen());
        add("damselfly", "Damselfly", 0x2C6FD6, 0x1B4C9A, 0xDDF4FF, 0.3f, Style.FLY_WATER, D, 6, 1.2, false, false, true, false, false, notFrozen());
        add("mantis", "Praying Mantis", 0x6DBE45, 0x4C8F2E, 0, 0.4f, Style.CRAWL, D, 4, 0.2, false, true, true, false, false, notFrozen());
        add("grasshopper", "Grasshopper", 0x8BC34A, 0x5E8C2A, 0xD8E8B0, 0.35f, Style.HOP, D, 6, 1.0, false, false, true, false, false, b -> Env.meadow(b) || Env.forest(b));
        add("cricket", "Cricket", 0x3B2F20, 0x241A10, 0, 0.3f, Style.HOP, N, 6, 0.9, false, false, true, false, false, notFrozen());
        add("caterpillar", "Caterpillar", 0x9ACD32, 0x6FA020, 0, 0.4f, Style.CRAWL, D, 5, 0.12, false, true, true, false, false, notFrozen());
        add("snail", "Snail", 0xA67C52, 0xD8C8A8, 0, 0.4f, Style.CRAWL, B, 4, 0.06, false, false, false, false, false, notFrozen());
        add("garden_spider", "Garden Spider", 0x4A3B2A, 0x2A1F14, 0, 0.3f, Style.CRAWL, B, 4, 0.2, false, true, false, false, false, notFrozen());
        add("ant", "Ant", 0x1A1A1A, 0x2E2E2E, 0, 0.2f, Style.CRAWL, D, 8, 0.3, false, false, true, false, false, notFrozen());
        add("beetle", "Beetle", 0x1E5D4B, 0x3FBF9A, 0, 0.35f, Style.CRAWL, B, 5, 0.15, false, false, false, false, false, notFrozen());
        add("glowworm", "Glowworm", 0x7FFFD4, 0, 0, 0.35f, Style.GLOW_CAVE, B, 10, 0.0, false, false, false, true, false, any());
        add("moth", "Moth", 0x8A7A62, 0, 0xC9B79C, 0.4f, Style.FLY_FLOAT, N, 6, 0.6, false, false, false, false, false, notFrozen());
        add("shrimp", "Freshwater Shrimp", 0xF08A7A, 0xD0605A, 0, 0.25f, Style.SWIM, B, 6, 0.1, false, false, false, false, false,
                b -> Env.swamp(b) || b.is(net.minecraft.tags.BiomeTags.IS_RIVER) || Env.forest(b) || Env.meadow(b));
        // v2 additions
        add("luna_moth", "Luna Moth", 0xF2F2E0, 0xE8E8D0, 0xB8F5C8, 0.6f, Style.FLY_FLOAT, N, 4, 0.5, false, false, true, false, false, b -> Env.forest(b) || Env.jungle(b) || Env.swamp(b));
        add("tree_frog", "Tree Frog", 0x3FBF4A, 0xF5F5C0, 0, 0.45f, Style.HOP, B, 4, 0.8, false, false, false, false, false, b -> Env.swamp(b) || Env.jungle(b) || Env.forest(b));
        add("water_strider", "Water Strider", 0x8EA3B5, 0x5C7185, 0, 0.3f, Style.SKATE, D, 6, 0.5, false, false, true, false, false, notFrozen());
        add("earthworm", "Earthworm", 0xD9908C, 0xB86F6B, 0, 0.3f, Style.CRAWL, B, 4, 0.05, false, false, false, false, true, notFrozen());
        add("cicada", "Cicada", 0x6B8E23, 0x4A6418, 0xCFE8C0, 0.4f, Style.CRAWL, D, 4, 0.1, false, true, true, false, false, b -> Env.forest(b) || Env.jungle(b) || Env.meadow(b));
        add("centipede", "Centipede", 0x8B3A1E, 0xC96A3A, 0, 0.3f, Style.CRAWL, N, 3, 0.25, false, false, false, false, false, notFrozen());
    }


    // ---- 3D model data: body plan and size for every species -------------------------------------------------
    private static final Map<String, CritterPlan> PLAN = new HashMap<>();
    private static final Map<String, Float> SCALE = new HashMap<>();
    private static void model(String id, CritterPlan plan, float scale) { PLAN.put(id, plan); SCALE.put(id, scale); }
    static {
        model("monarch", CritterPlan.BUTTERFLY, 0.55f);   model("blue_butterfly", CritterPlan.BUTTERFLY, 0.5f);
        model("yellow_butterfly", CritterPlan.BUTTERFLY, 0.5f); model("moth", CritterPlan.BUTTERFLY, 0.45f);
        model("luna_moth", CritterPlan.BUTTERFLY, 0.7f);
        model("honeybee", CritterPlan.BEE, 0.45f);        model("bumblebee", CritterPlan.BEE, 0.6f);
        model("dragonfly", CritterPlan.DRAGONFLY, 0.6f);  model("damselfly", CritterPlan.DRAGONFLY, 0.4f);
        model("firefly", CritterPlan.BEETLE, 0.45f);      model("ladybug", CritterPlan.BEETLE, 0.35f);
        model("ant", CritterPlan.BEETLE, 0.2f);           model("beetle", CritterPlan.BEETLE, 0.5f);
        model("cicada", CritterPlan.BEETLE, 0.7f);
        model("caterpillar", CritterPlan.CRAWLER, 0.45f); model("centipede", CritterPlan.CRAWLER, 0.7f);
        model("earthworm", CritterPlan.CRAWLER, 0.5f);    model("shrimp", CritterPlan.CRAWLER, 0.4f);
        model("mantis", CritterPlan.CRAWLER, 0.7f);       model("glowworm", CritterPlan.CRAWLER, 0.35f);
        model("garden_spider", CritterPlan.SPIDER, 0.5f); model("water_strider", CritterPlan.SPIDER, 0.45f);
        model("tree_frog", CritterPlan.HOPPER, 0.9f);     model("grasshopper", CritterPlan.HOPPER, 0.45f);
        model("cricket", CritterPlan.HOPPER, 0.35f);
        model("snail", CritterPlan.SNAIL, 0.5f);
    }

    private static boolean modelsFailed = false;
    private static int nextEntityId = 0x3F000000;   // far above any id a server will hand out
    private static ClientLevel lastLevel = null;

    /** True when critters are drawn as entities (3D models or 2D pictures) rather than particles. */
    private static boolean useModels() { return WNConfig.I.critterLook != WNConfig.CritterLook.PARTICLES && !modelsFailed; }

    private static CritterPlan wantPlan(Def d) {
        if (WNConfig.I.critterLook == WNConfig.CritterLook.SPRITES_2D) return CritterPlan.SPRITE;
        return PLAN.getOrDefault(d.id(), CritterPlan.BEETLE);
    }

    /** Creates and adds the client-only entity for a critter. Falls back to particles if anything goes wrong. */
    private static void attachEntity(C k, WNConfig c) {
        if (!useModels()) return;
        try {
            CritterPlan plan = wantPlan(k.d);
            CritterEntity e = new CritterEntity(CritterTypes.type(plan), Env.level);
            e.setId(nextEntityId++);
            e.speciesId = k.d.id();
            e.plan = plan;
            e.hasWings = k.d.wing() != 0;
            k.scale = Mth.clamp(SCALE.getOrDefault(k.d.id(), 0.5f) * (float) c.critterSize, 0.0625f, 16f);
            AttributeInstance sc = e.getAttribute(Attributes.SCALE);
            if (sc != null) sc.setBaseValue(k.scale);
            e.setPos(k.x, k.y, k.z);
            e.xo = k.x; e.yo = k.y; e.zo = k.z;
            Env.level.addEntity(e);
            k.ent = e;
            sync(k);
        } catch (Throwable t) {
            modelsFailed = true;
            System.err.println("[WildNature] 3D critter models unavailable, using particles instead: " + t);
        }
    }

    private static void discard(C k) {
        if (k.ent != null && Env.level != null && Env.level == lastLevel) {
            try { Env.level.removeEntity(k.ent.getId(), Entity.RemovalReason.DISCARDED); } catch (Throwable ignored) { }
        }
        k.ent = null;
    }

    /** Copies simulation state onto the entity so it is drawn in the right place, facing the right way. */
    private static void sync(C k) {
        CritterEntity e = k.ent;
        if (e == null) return;
        // apply the size slider live to critters that already exist
        float want = Mth.clamp(SCALE.getOrDefault(k.d.id(), 0.5f) * (float) WNConfig.I.critterSize, 0.0625f, 16f);
        if (Math.abs(want - k.scale) > 0.001f) {
            k.scale = want;
            AttributeInstance sa = e.getAttribute(Attributes.SCALE);
            if (sa != null) sa.setBaseValue(want);
        }
        boolean flier = k.d.style() == Style.FLY_FLOWER || k.d.style() == Style.FLY_WATER || k.d.style() == Style.FLY_FLOAT;
        boolean sprite = e.plan == CritterPlan.SPRITE;
        // a sprite's picture is 1 block tall at scale 1, centred half a block above its feet
        double drop = sprite ? (flier ? 0.5 * k.scale : 0.0) : (flier ? 0.14 * k.scale : 0.0);
        e.setPos(k.x, k.y - drop, k.z);
        float yaw = sprite
                ? (float) Math.toDegrees(Math.atan2(-(Env.px - k.x), Env.pz - k.z))   // 2D pictures face the player
                : (float) Math.toDegrees(Math.atan2(-k.hx, k.hz));
        e.setYRot(yaw);
        e.setYBodyRot(yaw);
        e.setYHeadRot(yaw);
        e.moving = k.d.style() != Style.GLOW_CAVE && k.state != REST;
        e.airborne = flier ? k.state != REST : (k.d.style() == Style.HOP && k.state == AIR);
    }

    /** True if a Cosy Critters mod is installed (id is checked loosely, since the id is not guaranteed). */
    public static boolean cosyCrittersLoaded() {
        return FabricLoader.getInstance().getAllMods().stream().anyMatch(m -> {
            String id = m.getMetadata().getId().toLowerCase();
            return id.contains("cosy") && id.contains("critter");
        });
    }
    private static final boolean COSY = cosyCrittersLoaded();

    public static SpeciesConfig cfg(Def d) {
        SpeciesConfig s = new SpeciesConfig();
        s.max = d.max();
        s.time = d.time();
        return WNConfig.species(d.id(), s);
    }

    // ================================================================== simulation
    private static final class C {
        Def d; double x, y, z, tx, ty, tz, vx, vy, vz, phase, ax, ay, az, hx = 1, hz = 0;
        int state, timer, life;
        boolean landing, force;
        CritterEntity ent;
        float scale = 0.5f;
    }
    private static final int MOVE = 0, REST = 1, AIR = 2;
    private static final List<C> LIST = new ArrayList<>();
    /** Particles are tiny at their natural size; this makes critters easy to spot. */
    private static final double SIZE_BOOST = 2.4;

    public static void clear() {
        for (C k : LIST) discard(k);
        LIST.clear();
    }
    public static int activeCount() { return LIST.size(); }

    private static boolean rainOk(Def d) {
        boolean wet = Env.raining || Env.thundering;
        if (d.needsRain()) return wet;
        return !(d.rainSensitive() && wet);
    }

    private static boolean timeOk(TimeMode m) {
        return m == TimeMode.BOTH || (m == TimeMode.DAY && Env.day) || (m == TimeMode.NIGHT && Env.night);
    }

    public static void tick() {
        WNConfig c = WNConfig.I;
        if (Env.level != lastLevel) {          // joined another world: old entities are already gone with it
            LIST.clear();
            lastLevel = Env.level;
        }
        if (!c.enabled || !c.crittersEnabled || !Env.overworld) { clear(); return; }
        // models are updated every tick for smooth motion; particle mode keeps the performance interval
        int dt = useModels() ? 1 : Math.max(1, c.updateInterval);
        if (Env.tick % dt != 0) return;

        double global = c.critterSpeed * dt;
        Iterator<C> it = LIST.iterator();
        int[] counts = new int[DEFS.size()];
        while (it.hasNext()) {
            C k = it.next();
            SpeciesConfig sc = cfg(k.d);
            double dx = k.x - Env.px, dz = k.z - Env.pz;
            int drain = 1;
            if (!k.force) {
                if (!timeOk(sc.time)) drain *= 20;
                if (!rainOk(k.d)) drain *= 15;
            }
            k.life -= dt * drain;
            if (!sc.enabled || k.life <= 0 || dx * dx + dz * dz > Math.pow(c.critterRadius + 8, 2)) {
                discard(k);
                it.remove();
                continue;
            }
            // live updates: switching 3D/2D or changing the size applies to critters that already exist
            if (useModels()) {
                if (k.ent == null || k.ent.plan != wantPlan(k.d)) { discard(k); attachEntity(k, c); }
            } else if (k.ent != null) {
                discard(k);
            }
            if (k.ent != null) {
                float want = Mth.clamp(SCALE.getOrDefault(k.d.id(), 0.5f) * (float) c.critterSize, 0.0625f, 16f);
                if (Math.abs(want - k.scale) > 0.005f) {
                    k.scale = want;
                    AttributeInstance sa = k.ent.getAttribute(Attributes.SCALE);
                    if (sa != null) sa.setBaseValue(want);
                }
            }
            double ox = k.x, oz = k.z;
            behave(k, sc.speed * k.d.speed() * global, dt, c);
            double mx = k.x - ox, mz = k.z - oz, len = Math.sqrt(mx * mx + mz * mz);
            if (len > 1e-4) { k.hx = mx / len; k.hz = mz / len; }
            sync(k);
            counts[DEFS.indexOf(k.d)]++;
        }

        // spawn: several quick attempts while the population is thin so critters appear soon after you arrive
        int attempts = (Env.tick % 4 != 0) ? 0 : (LIST.size() < 8 ? 3 : 1);
        for (int a = 0; a < attempts; a++) {
            if (Env.rng.nextDouble() >= c.critterSpawnRate / 100.0 * 0.8) continue;
            Def d = DEFS.get(Env.rng.nextInt(DEFS.size()));
            SpeciesConfig sc = cfg(d);
            if (!sc.enabled || !timeOk(sc.time) || !rainOk(d)) continue;
            double overlap = (COSY && c.reduceWithCosyCritters) ? c.cosyOverlapPercent / 100.0 : 1.0;
            int cap = (int) Math.round(sc.max * overlap);
            if (counts[DEFS.indexOf(d)] >= cap) continue;
            trySpawn(d, c);
        }
    }

    private static void trySpawn(Def d, WNConfig c) {
        RandomSource r = Env.rng;
        int min = Math.max(1, c.critterMinRadius);
        int max = Math.max(min + 1, c.critterRadius);
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = r.nextDouble() * Math.PI * 2;
            double u = r.nextDouble();
            double dist = min + (max - min) * u * u;   // biased toward the player
            int x = (int) Math.floor(Env.px + Math.cos(ang) * dist);
            int z = (int) Math.floor(Env.pz + Math.sin(ang) * dist);
            if (spawnAt(d, x, z, false, c)) return;
        }
    }

    /** Debug/finding aid: puts one of every enabled species within a few blocks of the player. Returns how many. */
    public static int summon() {
        if (Env.level == null || Env.player == null || Env.rng == null) return -1;
        WNConfig c = WNConfig.I;
        int n = 0;
        for (Def d : DEFS) {
            if (!cfg(d).enabled) continue;
            for (int a = 0; a < 10; a++) {
                double ang = Env.rng.nextDouble() * Math.PI * 2, dist = 3 + Env.rng.nextDouble() * 4;
                int x = (int) Math.floor(Env.px + Math.cos(ang) * dist);
                int z = (int) Math.floor(Env.pz + Math.sin(ang) * dist);
                if (spawnAt(d, x, z, true, c)) { n++; break; }
            }
        }
        return n;
    }

    private static boolean spawnAt(Def d, int x, int z, boolean force, WNConfig c) {
        RandomSource r = Env.rng;
        if (!Env.level.hasChunkAt(new BlockPos(x, 64, z))) return false;
        int top = Env.topY(x, z), gy = Env.groundY(x, z);
        Holder<Biome> b = Env.biomeAt(x, gy, z);
        if (!force && !c.relaxedHabitat && !d.habitat().test(b)) return false;

        C k = new C();
        k.d = d; k.force = force; k.phase = r.nextDouble() * 6.28;
        k.life = force ? 3000 : 600 + r.nextInt(1800);
        boolean strict = !force && !c.relaxedHabitat;
        switch (d.style()) {
            case FLY_FLOWER -> {
                double[] f = findFlower(x, gy, z, 8);
                if (f == null && d.needsFlowers() && strict) return false;
                if (f != null) { x = (int) Math.floor(f[0]); z = (int) Math.floor(f[2]); gy = Env.groundY(x, z); }
                k.x = x + 0.5; k.y = gy + 1.0 + r.nextDouble() * 1.5; k.z = z + 0.5;
            }
            case FLY_WATER, SKATE -> {
                boolean found = false;
                for (int i = 0; i < 12 && !found; i++) {
                    int wx = x + r.nextInt(17) - 8, wz = z + r.nextInt(17) - 8;
                    int wy = Env.topY(wx, wz) - 1;
                    if (Env.level.getFluidState(Env.P.set(wx, wy, wz)).is(FluidTags.WATER)) {
                        k.x = wx + 0.5; k.z = wz + 0.5;
                        k.y = d.style() == Style.SKATE ? wy + 0.92 : wy + 1.2;
                        found = true;
                    }
                }
                if (!found) return false;
            }
            case FLY_FLOAT -> { k.x = x + 0.5; k.y = gy + 0.8 + r.nextDouble() * 2.5; k.z = z + 0.5; }
            case CRAWL -> {
                double[] p = d.prefersLeaves() ? findLeafTop(x, gy, z) : null;
                if (p != null) { k.x = p[0]; k.y = p[1]; k.z = p[2]; }
                else {
                    if (Env.level.getFluidState(Env.P.set(x, gy - 1, z)).is(FluidTags.WATER)) return false;
                    k.x = x + 0.5; k.y = gy + 0.05; k.z = z + 0.5;
                }
            }
            case HOP -> {
                if (Env.level.getFluidState(Env.P.set(x, gy - 1, z)).is(FluidTags.WATER)) return false;
                k.x = x + 0.5; k.y = gy + 0.05; k.z = z + 0.5;
            }
            case SWIM -> {
                int wy = top - 1;
                if (!Env.level.getFluidState(Env.P.set(x, wy, z)).is(FluidTags.WATER)) return false;
                int floor = Env.level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                if (wy - floor > 4) return false;   // freshwater shrimp live in shallows
                k.x = x + 0.5; k.y = floor + 0.15; k.z = z + 0.5;
            }
            case GLOW_CAVE -> {
                if (force) { k.x = x + 0.5; k.y = Env.py + 1.6; k.z = z + 0.5; }
                else {
                    int y = (int) Math.floor(Env.py) + r.nextInt(17) - 8;
                    BlockPos p = new BlockPos(x, y, z);
                    if (!Env.level.getBlockState(p).isAir()) return false;
                    if (!Env.level.getBlockState(p.above()).isSolid()) return false;
                    if (Env.level.getMaxLocalRawBrightness(p) > 3) return false;
                    k.x = x + 0.5; k.y = y + 0.85; k.z = z + 0.5;
                }
            }
        }
        k.ax = k.x; k.ay = k.y; k.az = k.z; k.tx = k.x; k.ty = k.y; k.tz = k.z;
        LIST.add(k);
        attachEntity(k, c);
        return true;
    }

    private static double[] findFlower(int cx, int cy, int cz, int range) {
        RandomSource r = Env.rng;
        for (int i = 0; i < 10; i++) {
            int x = cx + r.nextInt(range * 2 + 1) - range, z = cz + r.nextInt(range * 2 + 1) - range;
            int y = cy + r.nextInt(5) - 2;
            if (Env.level.getBlockState(Env.P.set(x, y, z)).is(BlockTags.FLOWERS)) {
                return new double[]{x + 0.5, y + 0.9, z + 0.5};
            }
        }
        return null;
    }

    private static double[] findLeafTop(int cx, int cy, int cz) {
        RandomSource r = Env.rng;
        for (int i = 0; i < 12; i++) {
            int x = cx + r.nextInt(9) - 4, z = cz + r.nextInt(9) - 4, y = cy + r.nextInt(7) - 1;
            if (Env.level.getBlockState(Env.P.set(x, y, z)).is(BlockTags.LEAVES)
                    && Env.level.getBlockState(Env.P.set(x, y + 1, z)).isAir()) {
                return new double[]{x + 0.2 + r.nextDouble() * 0.6, y + 1.05, z + 0.2 + r.nextDouble() * 0.6};
            }
        }
        return null;
    }

    private static boolean moveToward(C k, double speed) {
        double dx = k.tx - k.x, dy = k.ty - k.y, dz = k.tz - k.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 0.25) return true;
        double s = Math.min(dist, speed * 0.1);
        k.x += dx / dist * s; k.y += dy / dist * s; k.z += dz / dist * s;
        return false;
    }

    // ------------------------------------------------------------------ drawing
    private static DustParticleOptions dust(int rgb, double size) {
        return new DustParticleOptions(rgb, (float) Math.max(0.1, Math.min(4.0, size)));
    }

    /** Body dot, accent dot behind it, and a wing pair across the direction of travel. flap in 0..1. */
    private static void emit(C k, double flap, WNConfig c) {
        Def d = k.d;
        if (k.ent != null) {
            // the model is the creature; only light-emitting species add a glow particle
            if (d.glow()) {
                if (d.style() == Style.FLY_FLOAT) Budget.emit(ParticleTypes.FIREFLY, k.x, k.y, k.z, 0, 0, 0);
                else Budget.emit(dust(d.color(), 0.6), k.x, k.y, k.z, 0, 0, 0);
            }
            return;
        }
        double base = Math.max(0.15, d.size() * SIZE_BOOST * c.critterSize);
        if (d.glow() && d.style() == Style.FLY_FLOAT) {
            Budget.emit(ParticleTypes.FIREFLY, k.x, k.y, k.z, 0, 0, 0);
            Budget.emit(dust(0xCCFF66, base * 0.9), k.x, k.y, k.z, 0, 0, 0);
            return;
        }
        Budget.emit(dust(d.color(), base), k.x, k.y, k.z, 0, 0, 0);
        if (d.accent() != 0) {
            Budget.emit(dust(d.accent(), base * 0.75), k.x - k.hx * 0.12 * base, k.y, k.z - k.hz * 0.12 * base, 0, 0, 0);
        }
        if (d.wing() != 0) {
            double w = base * (0.55 + 0.45 * flap);
            double off = (0.07 + 0.09 * flap) * Math.max(1.0, base);
            double px = -k.hz * off, pz = k.hx * off;
            Budget.emit(dust(d.wing(), w), k.x + px, k.y + 0.03, k.z + pz, 0, 0, 0);
            Budget.emit(dust(d.wing(), w), k.x - px, k.y + 0.03, k.z - pz, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ behaviours
    private static void behave(C k, double speed, int dt, WNConfig c) {
        RandomSource r = Env.rng;
        k.phase += 0.35 * dt;
        double flapFast = 0.35 + 0.65 * Math.abs(Math.sin(k.phase * 3));
        switch (k.d.style()) {
            case FLY_FLOWER -> {
                if (k.state == REST) {
                    k.timer -= dt;
                    if (k.timer % 5 < dt) emit(k, 0.2, c);
                    if (k.timer <= 0) k.state = MOVE;
                    return;
                }
                if (moveToward(k, speed) || r.nextInt(120) == 0) {
                    if (k.landing) { k.state = REST; k.timer = 40 + r.nextInt(100); k.landing = false; return; }
                    double[] f = r.nextDouble() < 0.35 ? findFlower((int) k.x, (int) k.y - 1, (int) k.z, 6) : null;
                    if (f != null) { k.tx = f[0]; k.ty = f[1]; k.tz = f[2]; k.landing = true; }
                    else {
                        k.tx = k.ax + r.nextInt(13) - 6; k.tz = k.az + r.nextInt(13) - 6;
                        k.ty = Env.groundY((int) Math.floor(k.tx), (int) Math.floor(k.tz)) + 1 + r.nextDouble() * 2.5;
                    }
                }
                k.x += Math.cos(k.phase * 3) * 0.02 * dt;
                k.y += Math.sin(k.phase * 2) * 0.03 * dt;
                emit(k, flapFast, c);
            }
            case FLY_WATER -> {
                if (k.state == REST) {
                    k.timer -= dt;
                    if (k.timer % 6 < dt) emit(k, 0.3, c);
                    if (k.timer <= 0) k.state = MOVE;
                    return;
                }
                if (moveToward(k, speed) || r.nextInt(80) == 0) {
                    if (k.landing) { k.state = REST; k.timer = 30 + r.nextInt(80); k.landing = false; return; }
                    if (r.nextDouble() < 0.2) {
                        int lx = (int) Math.floor(k.ax) + r.nextInt(11) - 5, lz = (int) Math.floor(k.az) + r.nextInt(11) - 5;
                        k.tx = lx + 0.5; k.tz = lz + 0.5; k.ty = Env.groundY(lx, lz) + 0.15; k.landing = true;
                    } else {
                        k.tx = k.ax + r.nextInt(13) - 6; k.tz = k.az + r.nextInt(13) - 6;
                        k.ty = k.ay - 0.4 + r.nextDouble() * 1.2;
                    }
                }
                k.x += (r.nextDouble() - 0.5) * 0.05 * dt;
                k.z += (r.nextDouble() - 0.5) * 0.05 * dt;
                emit(k, flapFast, c);
            }
            case FLY_FLOAT -> {
                if (moveToward(k, speed) || r.nextInt(100) == 0) {
                    k.tx = k.ax + r.nextInt(13) - 6; k.tz = k.az + r.nextInt(13) - 6;
                    k.ty = Env.groundY((int) Math.floor(k.tx), (int) Math.floor(k.tz)) + 0.8 + r.nextDouble() * 2.5;
                }
                k.y += Math.sin(k.phase) * 0.01 * dt;
                boolean on = !k.d.glow() || Math.sin(k.phase * 0.6) > 0.2;
                if (on && Env.tick % (k.d.glow() ? 6 : 1) < dt) emit(k, flapFast, c);
            }
            case CRAWL -> {
                if (k.state == REST) {
                    k.timer -= dt;
                    if (k.timer % 8 < dt) emit(k, 0.1, c);
                    if (k.timer <= 0) k.state = MOVE;
                    return;
                }
                if (moveToward(k, speed)) {
                    if (r.nextDouble() < 0.4) { k.state = REST; k.timer = 40 + r.nextInt(120); return; }
                    double[] p = k.d.prefersLeaves() ? findLeafTop((int) Math.floor(k.x), (int) Math.floor(k.y) - 1, (int) Math.floor(k.z)) : null;
                    if (p != null) { k.tx = p[0]; k.ty = p[1]; k.tz = p[2]; }
                    else {
                        k.tx = k.x + r.nextInt(7) - 3; k.tz = k.z + r.nextInt(7) - 3;
                        k.ty = Env.groundY((int) Math.floor(k.tx), (int) Math.floor(k.tz)) + 0.05;
                    }
                }
                if (Env.tick % 3 < dt) emit(k, 0.1, c);
            }
            case HOP -> {
                if (k.state == AIR) {
                    k.x += k.vx * dt; k.z += k.vz * dt; k.y += k.vy * dt; k.vy -= 0.08 * dt;
                    int g = Env.groundY((int) Math.floor(k.x), (int) Math.floor(k.z));
                    if (k.y <= g + 0.05) { k.y = g + 0.05; k.state = MOVE; k.timer = 15 + r.nextInt(50); }
                    emit(k, 1.0, c);
                } else {
                    k.timer -= dt;
                    if (k.timer % 10 < dt) emit(k, 0.1, c);
                    if (k.timer <= 0) {
                        double a = r.nextDouble() * Math.PI * 2, sp = (0.1 + r.nextDouble() * 0.12) * Math.max(0.3, speed / dt);
                        k.vx = Math.cos(a) * sp; k.vz = Math.sin(a) * sp; k.vy = 0.3;
                        k.hx = Math.cos(a); k.hz = Math.sin(a);
                        k.state = AIR;
                    }
                }
            }
            case SWIM -> {
                if (moveToward(k, speed) || r.nextInt(60) == 0) {
                    double nx = k.x + r.nextInt(5) - 2, nz = k.z + r.nextInt(5) - 2;
                    int bx = (int) Math.floor(nx), bz = (int) Math.floor(nz);
                    int fl = Env.level.getHeight(Heightmap.Types.OCEAN_FLOOR, bx, bz);
                    if (Env.level.getFluidState(Env.P.set(bx, fl, bz)).is(FluidTags.WATER)) {
                        k.tx = nx; k.tz = nz; k.ty = fl + 0.15;
                    }
                }
                if (Env.tick % 2 < dt && Env.level.getFluidState(Env.P.set((int) Math.floor(k.x), (int) Math.floor(k.y), (int) Math.floor(k.z))).is(FluidTags.WATER)) {
                    emit(k, 0.1, c);
                }
            }
            case SKATE -> {
                // water strider: glides on the surface and darts to a new spot every so often
                if (moveToward(k, speed) || r.nextInt(50) == 0) {
                    for (int i = 0; i < 6; i++) {
                        double nx = k.x + r.nextInt(7) - 3, nz = k.z + r.nextInt(7) - 3;
                        int bx = (int) Math.floor(nx), bz = (int) Math.floor(nz);
                        int wy = Env.topY(bx, bz) - 1;
                        if (Env.level.getFluidState(Env.P.set(bx, wy, bz)).is(FluidTags.WATER)) {
                            k.tx = nx; k.tz = nz; k.ty = wy + 0.92;
                            break;
                        }
                    }
                }
                emit(k, 0.1, c);
            }
            case GLOW_CAVE -> {
                if (Env.tick % 4 < dt) {
                    double pulse = 0.6 + 0.4 * Math.sin(k.phase * 0.5);
                    emit(k, pulse, c);
                }
            }
        }
    }
}
