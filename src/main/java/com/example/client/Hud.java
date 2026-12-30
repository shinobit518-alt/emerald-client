package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class Hud {
    public static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if ((!MyClient.players && !MyClient.mobs) || mc.player == null || mc.level == null) return;

        float a = g.partialTicks();
        Vec3 eye = mc.player.getEyePosition(a);
        double yaw = Math.toRadians(mc.player.getViewYRot(a));
        double pitch = Math.toRadians(mc.player.getViewXRot(a));
        Vec3 fwd = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = right.cross(fwd);
        int w = g.guiWidth(), h = g.guiHeight();
        double focal = h / 2.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);

        for (Entity e : mc.level.entitiesForRendering()) {
            if (!MyClient.target(e)) continue;
            LivingEntity living = (LivingEntity) e;
            Vec3 feet = e.getPosition(a);
            int argb = 0xFF000000 | MyClient.colorFor(e);

            if (MyClient.tracers) {
                Vec3 d = feet.add(0, e.getBbHeight() / 2, 0).subtract(eye);
                double z = d.dot(fwd);
                double k = focal / Math.max(Math.abs(z), 0.1);
                double dx = d.dot(right) * k, dy = -d.dot(up) * k;
                if (z < 0.1) { // behind you: point off screen
                    double s = 10000 / Math.max(Math.hypot(dx, dy), 0.001);
                    dx *= s;
                    dy *= s;
                }
                for (int t = 0; t < MyClient.thickness; t++)
                    line(g, w / 2f + t, MyClient.fromBottom ? h : h / 2f, (float) (w / 2.0 + dx), (float) (h / 2.0 + dy), argb);
            }

            Vec3 head = feet.add(0, e.getBbHeight() + 0.4, 0).subtract(eye);
            double z = head.dot(fwd);
            if (z < 0.1) continue;
            int x = (int) (w / 2.0 + head.dot(right) / z * focal);
            int y = (int) (h / 2.0 - head.dot(up) / z * focal);

            if (MyClient.health && MyClient.healthNumber) {
                g.centeredText(mc.font, (int) Math.ceil(living.getHealth()) + " hp", x, y - 1, 0xFFFFFFFF);
            } else if (MyClient.health) {
                float part = Math.max(0, Math.min(1, living.getHealth() / living.getMaxHealth()));
                int bar = part > 0.5f ? 0xFF2ECC71 : part > 0.25f ? 0xFFF1C40F : 0xFFE74C3C;
                g.fill(x - 16, y - 1, x + 16, y + 3, 0xC0000000);
                g.fill(x - 15, y, x - 15 + (int) (30 * part), y + 2, bar);
            }
            if (MyClient.distance && mc.player.distanceTo(e) <= MyClient.range) {
                g.centeredText(mc.font, (int) mc.player.distanceTo(e) + "m", x, y - 11, argb);
            }
        }
    }

    private static void line(GuiGraphicsExtractor g, float x1, float y1, float x2, float y2, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x1, y1);
        g.pose().rotate((float) Math.atan2(y2 - y1, x2 - x1));
        g.fill(0, 0, (int) Math.hypot(x2 - x1, y2 - y1), 1, color);
        g.pose().popMatrix();
    }
}
