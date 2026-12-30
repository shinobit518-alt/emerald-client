package com.example.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public class ClickGui extends Screen {
    private static final int W = 170, H = 62;
    private static final int PANEL = 0xF00B120E, HEADER = 0xFF0F3D26, ROW = 0xFF121C16;
    private static final int GREEN = 0xFF2ECC71, STEEL = 0xFF8A9A92, WHITE = 0xFFE8F5EC;

    private boolean wasHovered;
    private float glow; // 0 to 1, eases toward hover state

    public ClickGui() {
        super(Component.literal("Client"));
    }

    @Override
    protected void init() {
        play(SoundEvents.NOTE_BLOCK_CHIME, 0.8f);
    }

    private void play(Holder<SoundEvent> sound, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 0.25f));
    }

    private boolean overRow(double mx, double my) {
        int x = (width - W) / 2, y = (height - H) / 2;
        return mx >= x + 6 && mx < x + W - 6 && my >= y + 28 && my < y + 52;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        int mx = g.mouseX(), my = g.mouseY();
        float delta = g.partialTicks();
        int x = (width - W) / 2, y = (height - H) / 2;

        boolean hovered = overRow(mx, my);
        if (hovered && !wasHovered) play(SoundEvents.NOTE_BLOCK_HAT, 1.8f);
        wasHovered = hovered;
        glow += ((hovered ? 1f : 0f) - glow) * Math.min(1f, delta * 0.5f);

        g.fill(x - 1, y - 1, x + W + 1, y + H + 1, GREEN);
        g.fill(x, y, x + W, y + H, PANEL);
        g.fill(x, y, x + W, y + 20, HEADER);
        g.centeredText(font, "E M E R A L D", width / 2, y + 6, WHITE);

        g.fill(x + 6, y + 28, x + W - 6, y + 52, ROW);
        int alpha = (int) (glow * 60);
        g.fill(x + 6, y + 28, x + W - 6, y + 52, (alpha << 24) | 0x2ECC71);
        g.fill(x + 6, y + 28, x + 8, y + 52, MyClient.esp ? GREEN : STEEL);
        g.text(font, "Player ESP", x + 14, y + 36, MyClient.esp ? WHITE : STEEL);
        g.text(font, MyClient.esp ? "ON" : "OFF", x + W - 30, y + 36, MyClient.esp ? GREEN : STEEL);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && overRow(event.x(), event.y())) {
            MyClient.esp = !MyClient.esp;
            play(SoundEvents.NOTE_BLOCK_BIT, MyClient.esp ? 1.6f : 0.7f);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
