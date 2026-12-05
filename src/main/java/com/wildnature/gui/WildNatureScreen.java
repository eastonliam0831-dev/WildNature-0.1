package com.wildnature.gui;

import com.wildnature.config.Presets;
import com.wildnature.config.WNConfig;
import com.wildnature.config.WNConfig.Opt;
import com.wildnature.config.WNConfig.SpeciesConfig;
import com.wildnature.config.WNConfig.TimeMode;
import com.wildnature.critters.Critters;
import com.wildnature.fx.Env;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/**
 * Config screen generated from the @Opt fields in WNConfig, so every control is bound to a real setting.
 * Left: category list. Right: paged options. Text is fitted or wrapped so nothing runs off screen.
 */
public final class WildNatureScreen extends Screen {
    private static final int ROW = 24;
    private final Screen parent;
    private String cat = "overview";
    private int page = 0, pages = 1, contentBottom = 40, areaX = 156, areaW = 300;
    private String status = "";

    public WildNatureScreen(Screen parent) {
        super(Component.literal("WildNature Ultimate"));
        this.parent = parent;
    }

    // ------------------------------------------------------------------ text fitting
    /** Trim with an ellipsis so a label never spills out of its button. */
    private static String fit(String s, int widgetWidth) {
        var font = Minecraft.getInstance().font;
        int max = widgetWidth - 10;
        if (font.width(s) <= max) return s;
        String t = s;
        while (t.length() > 1 && font.width(t + "...") > max) t = t.substring(0, t.length() - 1);
        return t + "...";
    }

    private static Component label(String name, String value, int w) {
        return Component.literal(fit(name + ": " + value, w));
    }

    private List<String> wrap(String text, int maxWidth) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (this.font.width(test) > maxWidth && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }

    // ------------------------------------------------------------------ widgets
    private static final class Slider extends AbstractSliderButton {
        private final String label;
        private final double min, max, step;
        private final boolean integer;
        private final int width;
        private final DoubleConsumer setter;

        Slider(int x, int y, int w, String label, double min, double max, double step, boolean integer,
               DoubleSupplier getter, DoubleConsumer setter) {
            super(x, y, w, 20, Component.empty(), (getter.getAsDouble() - min) / (max - min));
            this.label = label; this.min = min; this.max = max; this.step = step;
            this.integer = integer; this.setter = setter; this.width = w;
            updateMessage();
        }

        private double current() {
            double v = min + this.value * (max - min);
            v = Math.round(v / step) * step;
            return Math.max(min, Math.min(max, v));
        }

        @Override
        protected void updateMessage() {
            double v = current();
            String s = integer ? Integer.toString((int) Math.round(v)) : String.format("%.2f", v);
            setMessage(label(label, s, width));
        }

        @Override
        protected void applyValue() {
            setter.accept(current());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addOption(Field f, Opt o, int x, int y, int w) {
        WNConfig cfg = WNConfig.I;
        Class<?> t = f.getType();
        try {
            if (t == boolean.class) {
                addRenderableWidget(Button.builder(label(o.name(), f.getBoolean(cfg) ? "ON" : "OFF", w), b -> {
                    try {
                        f.setBoolean(WNConfig.I, !f.getBoolean(WNConfig.I));
                        b.setMessage(label(o.name(), f.getBoolean(WNConfig.I) ? "ON" : "OFF", w));
                    } catch (IllegalAccessException ignored) { }
                }).bounds(x, y, w, 20).build());
            } else if (t == int.class) {
                addRenderableWidget(new Slider(x, y, w, o.name(), o.min(), o.max(), 1, true,
                        () -> { try { return f.getInt(WNConfig.I); } catch (IllegalAccessException e) { return o.min(); } },
                        v -> { try { f.setInt(WNConfig.I, (int) Math.round(v)); } catch (IllegalAccessException ignored) { } }));
            } else if (t == double.class) {
                addRenderableWidget(new Slider(x, y, w, o.name(), o.min(), o.max(), o.step(), false,
                        () -> { try { return f.getDouble(WNConfig.I); } catch (IllegalAccessException e) { return o.min(); } },
                        v -> { try { f.setDouble(WNConfig.I, v); } catch (IllegalAccessException ignored) { } }));
            } else if (t.isEnum()) {
                Object[] values = t.getEnumConstants();
                addRenderableWidget(Button.builder(label(o.name(), String.valueOf(f.get(cfg)), w), b -> {
                    try {
                        Object cur = f.get(WNConfig.I);
                        Object next = values[(((Enum) cur).ordinal() + 1) % values.length];
                        f.set(WNConfig.I, next);
                        b.setMessage(label(o.name(), String.valueOf(next), w));
                    } catch (IllegalAccessException ignored) { }
                }).bounds(x, y, w, 20).build());
            }
        } catch (IllegalAccessException ignored) { }
    }

    // ------------------------------------------------------------------ layout
    @Override
    protected void init() {
        List<String> ids = new ArrayList<>(WNConfig.CATS.keySet());
        int top = 40;
        int bottomReserve = 44;
        int gap = Math.max(14, Math.min(22, (this.height - top - bottomReserve) / ids.size()));
        int catW = Math.min(132, Math.max(96, this.width / 5));
        int catX = 14;
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            String title = (id.equals(cat) ? "> " : "") + WNConfig.CATS.get(id);
            addRenderableWidget(Button.builder(Component.literal(fit(title, catW)), b -> {
                cat = id; page = 0; rebuildWidgets();
            }).bounds(catX, top + i * gap, catW, gap - 2).build());
        }

        areaX = catX + catW + 22;
        areaW = Math.max(120, this.width - areaX - 20);
        int rows = Math.max(1, (this.height - top - bottomReserve - 4) / ROW);

        int total;
        switch (cat) {
            case "critters" -> total = Critters.DEFS.size();
            case "presets" -> total = Presets.ALL.size() + 1;
            default -> total = WNConfig.optFields(cat).size() + (cat.equals("addon") ? 1 : 0);
        }
        pages = Math.max(1, (total + rows - 1) / rows);
        page = Math.min(page, pages - 1);
        int from = page * rows, to = Math.min(total, from + rows);

        int y = top;
        if (cat.equals("critters")) {
            int w = Math.min(areaW, 560);
            int wToggle = (int) (w * 0.36), wMax = (int) (w * 0.20), wSpeed = (int) (w * 0.24);
            int wTime = w - wToggle - wMax - wSpeed - 6;
            for (int i = from; i < to; i++) {
                Critters.Def d = Critters.DEFS.get(i);
                SpeciesConfig sc = Critters.cfg(d);
                int x = areaX;
                addRenderableWidget(Button.builder(label(d.name(), sc.enabled ? "ON" : "OFF", wToggle), b -> {
                    sc.enabled = !sc.enabled;
                    b.setMessage(label(d.name(), sc.enabled ? "ON" : "OFF", wToggle));
                }).bounds(x, y, wToggle, 20).build());
                x += wToggle + 2;
                addRenderableWidget(new Slider(x, y, wMax, "Max", 0, 20, 1, true, () -> sc.max, v -> sc.max = (int) Math.round(v)));
                x += wMax + 2;
                addRenderableWidget(new Slider(x, y, wSpeed, "Speed", 0.25, 3, 0.05, false, () -> sc.speed, v -> sc.speed = v));
                x += wSpeed + 2;
                addRenderableWidget(Button.builder(Component.literal(fit(timeLabel(sc.time), wTime)), b -> {
                    TimeMode[] v = TimeMode.values();
                    sc.time = v[(sc.time.ordinal() + 1) % v.length];
                    b.setMessage(Component.literal(fit(timeLabel(sc.time), wTime)));
                }).bounds(x, y, wTime, 20).build());
                y += ROW;
            }
        } else if (cat.equals("presets")) {
            int w = Math.min(areaW, 320);
            List<Map.Entry<String, Runnable>> entries = new ArrayList<>(Presets.ALL.entrySet());
            for (int i = from; i < to; i++) {
                if (i < entries.size()) {
                    String name = entries.get(i).getKey();
                    addRenderableWidget(Button.builder(Component.literal(fit("Apply: " + name, w)), b -> {
                        Presets.apply(name); rebuildWidgets();
                    }).bounds(areaX, y, w, 20).build());
                } else {
                    addRenderableWidget(Button.builder(Component.literal(fit("Reset EVERYTHING to defaults", w)), b -> {
                        WNConfig.resetAll();
                        Critters.DEFS.forEach(Critters::cfg);
                        rebuildWidgets();
                    }).bounds(areaX, y, w, 20).build());
                }
                y += ROW;
            }
        } else {
            List<Field> fields = WNConfig.optFields(cat);
            int w = Math.min(areaW, 360);
            for (int i = from; i < to; i++) {
                if (i < fields.size()) {
                    Field f = fields.get(i);
                    addOption(f, f.getAnnotation(Opt.class), areaX, y, w);
                } else {
                    addRenderableWidget(Button.builder(Component.literal(fit("Summon one of each critter near me", w)), b -> {
                        int n = Critters.summon();
                        status = n < 0 ? "Join a world first." : "Summoned " + n + " critters within a few blocks of you. Look low, near flowers, leaves and water.";
                    }).bounds(areaX, y, w, 20).build());
                }
                y += ROW;
            }
        }
        contentBottom = y;

        // footer: sized from the available width so it never spills past the right edge
        int by = this.height - 30;
        int doneW = 70, resetW = Math.min(150, Math.max(90, areaW - 56 - doneW - 100));
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { page = Math.max(0, page - 1); rebuildWidgets(); })
                .bounds(areaX, by, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { page = Math.min(pages - 1, page + 1); rebuildWidgets(); })
                .bounds(areaX + 24, by, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal(fit("Reset category", resetW)), b -> {
            WNConfig.resetCategory(cat);
            Critters.DEFS.forEach(Critters::cfg);
            rebuildWidgets();
        }).bounds(areaX + 52, by, resetW, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(this.width - 20 - doneW, by, doneW, 20).build());
    }

    private static String timeLabel(TimeMode m) {
        return switch (m) { case DAY -> "Day"; case NIGHT -> "Night"; case BOTH -> "Day+Night"; };
    }

    @Override
    public void onClose() {
        WNConfig.save();
        this.minecraft.gui.setScreen(parent);
    }

    // ------------------------------------------------------------------ painting
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long ms = System.currentTimeMillis();
        NatureTheme.tint(g, this.width, this.height);
        super.extractRenderState(g, mouseX, mouseY, delta);

        // Decorations are drawn after the widgets, but only in gutters, the header, and on widget top edges.
        NatureTheme.rails(g, this.width, this.height);
        NatureTheme.header(g, this.width);
        NatureTheme.grass(g, this.width, this.height, ms);
        for (var child : this.children()) {
            if (child instanceof AbstractWidget aw) NatureTheme.mossOn(g, aw);
        }
        NatureTheme.vines(g, this.width, this.height, ms);

        // Title and page name on the wood header
        g.text(this.font, "WildNature Ultimate", 16, 11, 0xFFC8F5A8, true);
        String pageName = WNConfig.CATS.get(cat);
        g.text(this.font, pageName, Math.min(areaX, this.width - this.font.width(pageName) - 12), 11, 0xFFFFF3C4, true);

        // Page indicator in the footer, only if there is room beside the buttons
        String pg = "Page " + (page + 1) + "/" + pages;
        int px = this.width - 20 - 70 - 8 - this.font.width(pg);
        if (px > areaX + 52 + 100) g.text(this.font, pg, px, this.height - 24, 0xFFCFE8C4, true);

        // Info text sits BELOW the widgets and is wrapped to the panel width
        int ty = contentBottom + 8;
        int limit = this.height - 40;
        if (cat.equals("overview")) {
            String[] lines = {
                    "Client-side only. Nothing here needs a server or other players to have the mod.",
                    "Cosy Critters detected: " + (Critters.cosyCrittersLoaded() ? "yes" : "no"),
                    "Active critters right now: " + Critters.activeCount(),
                    "Current season: " + (Env.level == null ? "(join a world)" : Env.season.name()),
                    "Every control in these pages is bound to a real setting. Changes save when you press Done.",
            };
            for (String s : lines) {
                for (String part : wrap(s, areaW)) {
                    if (ty > limit) return;
                    g.text(this.font, part, areaX, ty, 0xFFE2F5D4, true);
                    ty += 11;
                }
                ty += 3;
            }
        } else if (cat.equals("addon")) {
            for (String part : wrap(status.isEmpty() ? "Tip: critters are small glowing dots with wing flaps. Use the summon button to see them right now." : status, areaW)) {
                if (ty > limit) return;
                g.text(this.font, part, areaX, ty, 0xFFBFE6AE, true);
                ty += 11;
            }
        } else if (cat.equals("critters")) {
            for (String part : wrap("Per species: enable, max visible, speed, and when it appears.", areaW)) {
                if (ty > limit) return;
                g.text(this.font, part, areaX, ty, 0xFFBFE6AE, true);
                ty += 11;
            }
        }
    }
}
