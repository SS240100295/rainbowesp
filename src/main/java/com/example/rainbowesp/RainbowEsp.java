package com.example.rainbowesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.lwjgl.glfw.GLFW;

public class RainbowEsp implements ClientModInitializer {
    public static KeyMapping menuKey;
    private static KeyMapping toggleKey;

    /** Updated every tick. Also read by the integrated server thread, hence volatile. */
    public static volatile boolean active = false;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("rainbowesp", "main"));

        // GLFW_KEY_MENU is the "Apps" key, usually next to the right Ctrl.
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.rainbowesp.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_MENU, category));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.rainbowesp.toggle", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new EspScreen());
            }
            while (toggleKey.consumeClick()) {
                Config.get().enabled = !Config.get().enabled;
                Config.save();
            }
            active = Config.get().enabled && isPrivateSingleplayer(client);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("rainbowesp", "hud"), Hud::render);
    }

    /** True only in your own world that is NOT opened to LAN. */
    public static boolean isPrivateSingleplayer(Minecraft client) {
        return client.level != null
                && client.player != null
                && client.hasSingleplayerServer()
                && client.getSingleplayerServer() != null
                && !client.getSingleplayerServer().isPublished();
    }

    public static boolean isTarget(Entity entity) {
        Config c = Config.get();
        if (entity instanceof ItemEntity) return c.items;
        if (!(entity instanceof Mob)) return false;
        if (entity instanceof Enemy) return c.hostiles;
        if (entity.getType() == EntityType.VILLAGER || entity.getType() == EntityType.WANDERING_TRADER) {
            return c.villagers;
        }
        return c.passives;
    }

    public static boolean shouldHighlight(Entity entity) {
        return active && isTarget(entity);
    }
}
