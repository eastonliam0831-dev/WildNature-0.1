package com.wildnature.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;

/** Procedural moss, vines, bark and grass for the WildNature menu. Pure rectangles, no textures needed. */
final class NatureTheme {
    private static final int[] MOSS = {0xFF2F5F20, 0xFF3E7D2A, 0xFF4F9A34, 0xFF6DBE45};
    private static final int[] FLOWER = {0xFFF4C6E0, 0xFFFFF3B0, 0xFFE9A0D0};

    private static int hash(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }

    /** Deterministic pseudo-random int in [0, mod). */
    private static int rnd(int a, int b, int mod) {
        return Math.floorMod(hash(a, b), mod);
    }

    /** Soft green tint behind everything. */
    static void tint(GuiGraphicsExtractor g, int w, int h) {
        g.fill(0, 0, w, h, 0x90102A16);
    }

    /** Wooden plank header with a mossy lower edge. Covers y 0..32. */
    static void header(GuiGraphicsExtractor g, int w) {
        g.fill(0, 0, w, 30, 0xFF3A2616);
        for (int y = 10; y < 30; y += 10) g.fill(0, y, w, y + 1, 0xFF22150A);
        for (int row = 0; row < 3; row++) {
            int y0 = row * 10;
            for (int x = ((row * 37) % 64); x < w; x += 64) g.fill(x, y0, x + 1, y0 + 10, 0xFF22150A);
            for (int x = 0; x < w; x += 6) {
                if (rnd(x, row, 5) == 0) g.fill(x, y0 + 3 + rnd(x, row + 9, 4), x + 5, y0 + 4 + rnd(x, row + 9, 4), 0xFF4D3320);
            }
        }
        // moss fringe growing down over the planks
        for (int x = 0; x < w; x += 2) {
            int depth = 3 + rnd(x, 1, 6);
            g.fill(x, 26 - rnd(x, 7, 3), x + 2, 30 + depth - 3, MOSS[rnd(x, 2, MOSS.length)]);
        }
        g.fill(0, 30, w, 31, 0xFF2F5F20);
    }

    /** Bark posts down both sides. */
    static void rails(GuiGraphicsExtractor g, int w, int h) {
        for (int side = 0; side < 2; side++) {
            int x0 = side == 0 ? 0 : w - 6;
            g.fill(x0, 31, x0 + 6, h, 0xFF2E1E10);
            for (int y = 31; y < h; y += 5) {
                int v = rnd(x0, y, 4);
                g.fill(x0 + 1, y, x0 + 2, y + 3 + v, 0xFF4A3220);
                g.fill(x0 + 4, y + 2, x0 + 5, y + 5 + v, 0xFF1D1209);
            }
        }
    }

    /** Hanging vines. Anchors sit in the gutters so they never cover text. */
    static void vines(GuiGraphicsExtractor g, int w, int h, long ms) {
        // header vines (short, over the planks)
        for (int x = 14, i = 0; x < w - 14; x += 53 + rnd(x, 4, 17), i++) {
            vine(g, x, 4, 24 + rnd(i, 5, 14), i, ms);
        }
        // long vines down the gutters
        vine(g, 2, 31, (int) (h * 0.7), 101, ms);
        vine(g, 7, 31, (int) (h * 0.4), 102, ms);
        vine(g, w - 4, 31, (int) (h * 0.65), 103, ms);
        vine(g, w - 9, 31, (int) (h * 0.35), 104, ms);
        // vines on the column divider
        g.fill(144, 36, 146, h - 34, 0xFF2A4A1C);
        vine(g, 142, 31, (int) (h * 0.55), 105, ms);
        vine(g, 147, 31, (int) (h * 0.3), 106, ms);
    }

    private static void vine(GuiGraphicsExtractor g, int x0, int y0, int len, int seed, long ms) {
        for (int yy = 0; yy < len; yy += 3) {
            double grow = yy / (double) Math.max(1, len);
            int sway = (int) Math.round(Math.sin(ms / 900.0 + seed + yy / 20.0) * 1.5 * (grow + 0.3));
            int x = x0 + sway;
            g.fill(x, y0 + yy, x + 2, y0 + yy + 3, rnd(seed, yy, 3) == 0 ? 0xFF3E7D2A : 0xFF2F6B24);
            if (yy % 9 == 0 && yy > 0) {
                boolean right = rnd(seed, yy, 2) == 0;
                int lx = right ? x + 2 : x - 3;
                g.fill(lx, y0 + yy, lx + 3, y0 + yy + 2, MOSS[2 + rnd(seed, yy + 1, 2)]);
            }
            if (yy % 27 == 18 && rnd(seed, yy, 3) == 0) {
                int c = FLOWER[rnd(seed, yy + 3, FLOWER.length)];
                g.fill(x + 2, y0 + yy + 1, x + 4, y0 + yy + 3, c);
            }
        }
        int ex = x0 + (int) Math.round(Math.sin(ms / 900.0 + seed + len / 20.0) * 1.8);
        g.fill(ex - 1, y0 + len, ex + 3, y0 + len + 3, 0xFF6DBE45);
    }

    /** Swaying grass along the very bottom edge. */
    static void grass(GuiGraphicsExtractor g, int w, int h, long ms) {
        for (int x = 6; x < w - 6; x += 3) {
            int hgt = 2 + rnd(x, 3, 6);
            int sway = (int) Math.round(Math.sin(ms / 600.0 + x * 0.3) * 1.5);
            g.fill(x, h - hgt, x + 1, h, MOSS[rnd(x, 8, 3)]);
            g.fill(x + sway, h - hgt - 1, x + sway + 1, h - hgt, MOSS[3]);
        }
    }

    /** Moss on the top edge of a widget, with the odd dangling vine. */
    static void mossOn(GuiGraphicsExtractor g, AbstractWidget wd) {
        int x0 = wd.getX(), y0 = wd.getY(), w = wd.getWidth(), h = wd.getHeight();
        if (h < 14 || w < 24) return;
        for (int x = x0; x < x0 + w; x += 2) {
            if (rnd(x, y0, 100) < 38) {
                int d = 1 + rnd(x, y0 + 1, 3);
                g.fill(x, y0, x + 2, y0 + d, MOSS[rnd(x, y0 + 2, MOSS.length)]);
            }
        }
        if (rnd(x0, y0, 100) < 30) {
            int len = 6 + rnd(x0, y0 + 5, 8);
            g.fill(x0 + 3, y0, x0 + 5, y0 + len, 0xFF3E7D2A);
            g.fill(x0 + 5, y0 + len - 3, x0 + 8, y0 + len - 1, MOSS[3]);
        }
    }

    private NatureTheme() { }
}
