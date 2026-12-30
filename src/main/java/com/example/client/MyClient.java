package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MyClient implements ClientModInitializer {
    public static boolean players, mobs, tracers, health, distance, trigger, flight;
    public static int color = 0x2ECC71;
    // module settings (color -1 means use the main color)
    public static int playerColor = -1, mobColor = -1, charge = 100, range = 128, thickness = 1;
    public static boolean hitPlayers = true, hitMobs = true, fromBottom, healthNumber;
    public static double speed = 0.6, vertical = 0.6;

    public static int colorFor(Entity e) {
        int own = e instanceof Player ? playerColor : mobColor;
        return own < 0 ? color : own;
    }

    public static boolean target(Entity e) {
        return e instanceof LivingEntity && (e instanceof Player ? players : mobs)
            && e != Minecraft.getInstance().player;
    }

    private static void fly(Minecraft mc) {
        double yaw = Math.toRadians(mc.player.getYRot());
        int ahead = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        int side = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        int rise = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double x = -Math.sin(yaw) * ahead + Math.cos(yaw) * side;
        double z = Math.cos(yaw) * ahead + Math.sin(yaw) * side;
        double len = Math.max(1, Math.hypot(x, z));
        mc.player.setDeltaMovement(x / len * speed, rise * vertical, z / len * speed);
    }

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.myclient.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) {
                if (mc.player != null) mc.gui.setScreen(new ClickGui());
            }
            if (mc.player == null || mc.gameMode == null || mc.gui.screen() != null) return;
            if (trigger && mc.hitResult instanceof EntityHitResult hit
                    && hit.getEntity() instanceof LivingEntity victim && victim.isAlive()
                    && (victim instanceof Player ? hitPlayers : hitMobs)
                    && mc.player.getAttackStrengthScale(0) >= charge / 100f) {
                mc.gameMode.attack(mc.player, victim);
                mc.player.swing(InteractionHand.MAIN_HAND, mc.player.getMainHandItem().getAttackAnimation(), false);
                mc.player.connection.send(net.minecraft.network.protocol.game.ServerboundPunchPacket.INSTANCE);
            }
            if (flight) fly(mc);
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("myclient", "esp"), Hud::draw);
    }
}
