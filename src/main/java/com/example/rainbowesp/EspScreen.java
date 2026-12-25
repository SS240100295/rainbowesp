package com.example.rainbowesp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class EspScreen extends Screen {
    private static final int W = 280, H = 204;
    private int left, top;

    public EspScreen() {
        super(Component.literal("Rainbow ESP"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        Config c = Config.get();
        int a = left + 10, b = left + 145, y = top + 36;

        addRenderableWidget(new Toggle(a, y, 260, "ESP", () -> c.enabled, v -> c.enabled = v));
        y += 24;
        addRenderableWidget(new Toggle(a, y, 125, "Hostile mobs", () -> c.hostiles, v -> c.hostiles = v));
        addRenderableWidget(new Toggle(b, y, 125, "Animals & others", () -> c.passives, v -> c.passives = v));
        y += 22;
        addRenderableWidget(new Toggle(a, y, 125, "Villagers", () -> c.villagers, v -> c.villagers = v));
        addRenderableWidget(new Toggle(b, y, 125, "Dropped items", () -> c.items, v -> c.items = v));
        y += 22;
        addRenderableWidget(new Toggle(a, y, 125, "Radar", () -> c.radar, v -> c.radar = v));
        addRenderableWidget(new Toggle(b, y, 125, "Nearest list", () -> c.list, v -> c.list = v));
        y += 22;
        addRenderableWidget(new Toggle(a, y, 260, "Rainbow gradient", () -> c.rainbow, v -> c.rainbow = v));
        y += 24;
        addRenderableWidget(new Slider(a, y, 125, "Speed", () -> c.speed, v -> c.speed = v));
        addRenderableWidget(new Slider(b, y, 125, "Saturation", () -> c.saturation, v -> c.saturation = v));
        y += 22;
        addRenderableWidget(new Slider(a, y, 260, "Color (rainbow off)", () -> c.hue, v -> c.hue = v));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x70000000);
        // animated rainbow border
        for (int i = 0; i < W + 4; i += 4) {
            int w = Math.min(4, W + 4 - i);
            g.fill(left - 2 + i, top - 2, left - 2 + i + w, top, Colors.get(i / 600f));
            g.fill(left - 2 + i, top + H, left - 2 + i + w, top + H + 2, Colors.get(0.5f - i / 600f));
        }
        g.fillGradient(left - 2, top, left, top + H, Colors.get(0), Colors.get(0.5f));
        g.fillGradient(left + W, top, left + W + 2, top + H, Colors.get(W / 600f), Colors.get(0.5f - W / 600f));
        g.fillGradient(left, top, left + W, top + H, 0xF0181826, 0xF00C0C14);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);

        String title = "R A I N B O W   E S P";
        int x = width / 2 - font.width(title) / 2;
        for (int i = 0; i < title.length(); i++) {
            String ch = title.substring(i, i + 1);
            g.drawString(font, ch, x, top + 10, Colors.get(i * 0.03f), true);
            x += font.width(ch);
        }

        boolean allowed = RainbowEsp.isPrivateSingleplayer(Minecraft.getInstance());
        g.drawCenteredString(font, allowed ? "Single-player mode" : "Locked: private single-player only",
                width / 2, top + 22, allowed ? 0xFF9090A8 : 0xFFFF6060);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (RainbowEsp.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class Toggle extends AbstractWidget {
        private final BooleanSupplier getter;
        private final Consumer<Boolean> setter;

        Toggle(int x, int y, int w, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
            super(x, y, w, 20, Component.literal(label));
            this.getter = getter;
            this.setter = setter;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            boolean on = getter.getAsBoolean();
            g.fill(getX(), getY(), getX() + width, getY() + height, isHoveredOrFocused() ? 0xFF2C2C42 : 0xFF202030);
            g.drawString(font, getMessage(), getX() + 7, getY() + 6, 0xFFE8E8F0, false);
            int sx = getX() + width - 28, sy = getY() + 5;
            g.fill(sx, sy, sx + 22, sy + 10, on ? Colors.get((getX() + getY()) / 900f) : 0xFF454558);
            int knob = on ? sx + 13 : sx + 1;
            g.fill(knob, sy + 1, knob + 8, sy + 9, 0xFFFFFFFF);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            setter.accept(!getter.getAsBoolean());
            Config.save();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    private class Slider extends AbstractWidget {
        private final Supplier<Float> getter;
        private final Consumer<Float> setter;

        Slider(int x, int y, int w, String label, Supplier<Float> getter, Consumer<Float> setter) {
            super(x, y, w, 20, Component.literal(label));
            this.getter = getter;
            this.setter = setter;
        }

        private void set(double mouseX) {
            float v = (float) ((mouseX - getX() - 4) / (width - 8));
            setter.accept(Math.max(0f, Math.min(1f, v)));
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            g.fill(getX(), getY(), getX() + width, getY() + height, 0xFF202030);
            int filled = (int) ((width - 8) * getter.get());
            for (int i = 0; i < filled; i += 2) {
                g.fill(getX() + 4 + i, getY() + 15, getX() + 4 + Math.min(i + 2, filled), getY() + 18,
                        Colors.get(i / 400f));
            }
            g.fill(getX() + 3 + filled, getY() + 13, getX() + 6 + filled, getY() + 20, 0xFFFFFFFF);
            g.drawString(font, getMessage().getString() + ": " + Math.round(getter.get() * 100) + "%",
                    getX() + 7, getY() + 4, 0xFFE8E8F0, false);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            set(event.x());
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double dx, double dy) {
            set(event.x());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }
}
