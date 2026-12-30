package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MyClient implements ClientModInitializer {
    public static boolean esp, mobs = true, tracers, health, distance;
    public static int color = 0x2ECC71;

    public static boolean target(Entity e) {
        return esp && e instanceof LivingEntity && (mobs || e instanceof Player)
            && e != Minecraft.getInstance().player;
    }

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.myclient.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) {
                if (mc.player != null) mc.gui.setScreen(new ClickGui());
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("myclient", "esp"), Hud::draw);
    }
}
