package com.example.rainbowesp;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
    private Hud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!RainbowEsp.active || mc.player == null || mc.level == null || mc.options.hideGui) return;

        List<Entity> found = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (RainbowEsp.isTarget(e)) found.add(e);
        }
        found.sort(Comparator.comparingDouble(e -> mc.player.distanceToSqr(e)));

        Config c = Config.get();
        String title = "ESP  " + found.size() + " found";
        rainbowBar(g, 6, 6, 130);
        g.fill(6, 8, 136, 22, 0xB0101018);
        g.drawString(mc.font, title, 11, 11, Colors.get(0), true);

        if (c.list) {
            int y = 22;
            for (int i = 0; i < Math.min(6, found.size()); i++) {
                Entity e = found.get(i);
                String line = e.getType().getDescription().getString() + "  "
                        + (int) mc.player.distanceTo(e) + "m";
                g.fill(6, y, 136, y + 11, 0x90101018);
                g.drawString(mc.font, line, 11, y + 2, Colors.get(i * 0.08f), true);
                y += 11;
            }
        }

        if (c.radar) radar(g, mc, found);
    }

    /** Top of the radar is the direction you are facing. */
    private static void radar(GuiGraphics g, Minecraft mc, List<Entity> found) {
        int size = 90, x = g.guiWidth() - size - 6, y = 6;
        int cx = x + size / 2, cy = y + size / 2;
        rainbowBar(g, x, y, size);
        g.fill(x, y + 2, x + size, y + size, 0xA0101018);
        g.fill(cx, y + 2, cx + 1, y + size, 0x30FFFFFF);
        g.fill(x, cy, x + size, cy + 1, 0x30FFFFFF);

        double yaw = Math.toRadians(mc.player.getYRot());
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double blocksPerPixel = 1.5;
        int limit = size / 2 - 4;

        for (Entity e : found) {
            double dx = e.getX() - mc.player.getX();
            double dz = e.getZ() - mc.player.getZ();
            double right = -dx * cos - dz * sin;
            double forward = -dx * sin + dz * cos;
            int px = cx + (int) Math.max(-limit, Math.min(limit, right / blocksPerPixel));
            int py = cy - (int) Math.max(-limit, Math.min(limit, forward / blocksPerPixel));
            g.fill(px - 1, py - 1, px + 2, py + 2, Colors.get((float) (mc.player.distanceTo(e) / 200.0)));
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
    }

    public static void rainbowBar(GuiGraphics g, int x, int y, int width) {
        for (int i = 0; i < width; i += 2) {
            g.fill(x + i, y, x + Math.min(i + 2, width), y + 2, Colors.get(i / (float) width * 0.6f));
        }
    }
}
